import java.nio.file.*;
import java.sql.*;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.postgresql.util.PGobject;

/** Copia verificada a una base PostgreSQL vacía; nunca modifica el archivo H2. */
public class H2ToPostgres {
    static String quote(String s) { return "\""+s.replace("\"","\"\"")+"\""; }
    static long count(Connection c,String table) throws SQLException {
        try(var st=c.createStatement();var rs=st.executeQuery("SELECT count(*) FROM "+quote(table))){rs.next();return rs.getLong(1);}
    }
    public static void main(String[] args) throws Exception {
        if(args.length!=2)throw new IllegalArgumentException("Uso: H2ToPostgres <archivo.mv.db> <carpeta-migraciones>");
        Path source=Path.of(args[0]).toRealPath();
        String url=System.getenv().getOrDefault("DB_URL","jdbc:postgresql://127.0.0.1:5433/nexus");
        String user=System.getenv().getOrDefault("DB_USER","nexus");
        String pass=System.getenv().getOrDefault("DB_PASSWORD","nexus_local_demo");
        if(!url.startsWith("jdbc:postgresql:"))throw new IllegalArgumentException("El destino debe ser PostgreSQL");
        Flyway.configure().dataSource(url,user,pass).locations("filesystem:"+Path.of(args[1]).toAbsolutePath()).load().migrate();
        String h2="jdbc:h2:file:"+source.toString().replaceFirst("\\.mv\\.db$", "")+";IFEXISTS=TRUE;ACCESS_MODE_DATA=r;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;TRACE_LEVEL_FILE=0";
        try(Connection from=DriverManager.getConnection(h2,"sa","");Connection to=DriverManager.getConnection(url,user,pass)) {
            from.setReadOnly(true);from.setAutoCommit(false);to.setAutoCommit(false);
            try {
                Map<String,List<Map<String,Object>>> rows=new LinkedHashMap<>();
                Map<String,List<String>> columns=new LinkedHashMap<>();
                Map<String,Set<String>> parents=new LinkedHashMap<>();
                Map<String,Set<String>> jsonColumns=new HashMap<>();
                Map<String,List<String>> selfColumns=new HashMap<>();
                String schema=to.getSchema();
                try(var tables=from.getMetaData().getTables(null,"public","%",new String[]{"TABLE"})){while(tables.next()){
                    String table=tables.getString("TABLE_NAME");
                    try(var known=to.getMetaData().getTables(null,schema,table,new String[]{"TABLE"})){if(!known.next())throw new IllegalStateException("Tabla no soportada en destino: "+table);}
                    if(!table.equals("nexus_bloqueo_proceso") && count(to,table)!=0)throw new IllegalStateException("El destino contiene datos: "+table+". Use una base vacía.");
                    Set<String> targetColumns=new HashSet<>(),jsons=new HashSet<>();
                    try(var cs=to.getMetaData().getColumns(null,schema,table,"%")){while(cs.next()){targetColumns.add(cs.getString("COLUMN_NAME"));if("jsonb".equals(cs.getString("TYPE_NAME")))jsons.add(cs.getString("COLUMN_NAME"));}}
                    jsonColumns.put(table,jsons);List<String> names=new ArrayList<>();List<Map<String,Object>> data=new ArrayList<>();
                    try(var st=from.createStatement();var rs=st.executeQuery("SELECT * FROM "+quote(table))){
                        var md=rs.getMetaData();for(int i=1;i<=md.getColumnCount();i++){String name=md.getColumnName(i);if(!targetColumns.contains(name))throw new IllegalStateException("Columna no soportada: "+table+"."+name);names.add(name);}
                        while(rs.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=names.size();i++){String name=names.get(i-1);row.put(name,jsons.contains(name)?rs.getString(i):rs.getObject(i));}data.add(row);}
                    }
                    Set<String> deps=new LinkedHashSet<>();List<String> self=new ArrayList<>();
                    try(var ks=to.getMetaData().getImportedKeys(null,schema,table)){while(ks.next()){String parent=ks.getString("PKTABLE_NAME");if(parent.equals(table))self.add(ks.getString("FKCOLUMN_NAME"));else deps.add(parent);}}
                    rows.put(table,data);columns.put(table,names);parents.put(table,deps);selfColumns.put(table,self);
                }}
                Set<String> pending=new LinkedHashSet<>(rows.keySet()),done=new HashSet<>();long total=0;
                while(!pending.isEmpty()){
                    boolean progress=false;
                    for(String table:new ArrayList<>(pending)){
                        if(parents.get(table).stream().anyMatch(p->rows.containsKey(p)&&!done.contains(p)))continue;
                        List<Map<String,Object>> ordered=orderSelf(rows.get(table),selfColumns.get(table));
                        List<String> cols=columns.get(table);
                        String sql="INSERT INTO "+quote(table)+" ("+String.join(",",cols.stream().map(H2ToPostgres::quote).toList())+") VALUES ("+String.join(",",Collections.nCopies(cols.size(),"?"))+")";
                        try(var insert=to.prepareStatement(sql)){
                            for(var row:ordered){
                                if(table.equals("nexus_bloqueo_proceso")&&"NOMINA".equals(row.get("clave"))&&count(to,table)==1)continue;
                                for(int i=0;i<cols.size();i++){
                                    String col=cols.get(i);Object value=row.get(col);
                                    if(value!=null&&jsonColumns.get(table).contains(col)){PGobject json=new PGobject();json.setType("jsonb");json.setValue(value.toString());value=json;}
                                    insert.setObject(i+1,value);
                                }
                                insert.executeUpdate();
                            }
                        }
                        long expected=rows.get(table).size();if(count(to,table)!=expected)throw new IllegalStateException("Conteo diferente: "+table);
                        System.out.println(table+": "+expected+" filas verificadas");total+=expected;pending.remove(table);done.add(table);progress=true;
                    }
                    if(!progress)throw new IllegalStateException("Dependencias cíclicas no resueltas: "+pending);
                }
                to.commit();from.rollback();System.out.println("Migración confirmada: "+total+" filas; archivo H2 conservado.");
            }catch(Exception ex){to.rollback();from.rollback();throw ex;}
        }
    }
    static List<Map<String,Object>> orderSelf(List<Map<String,Object>> input,List<String> refs){
        if(refs.isEmpty())return input;
        List<Map<String,Object>> pending=new ArrayList<>(input),ordered=new ArrayList<>();Set<Object> inserted=new HashSet<>();
        while(!pending.isEmpty()){
            int before=pending.size();
            for(var it=pending.iterator();it.hasNext();){var row=it.next();if(refs.stream().allMatch(k->row.get(k)==null||inserted.contains(row.get(k)))){ordered.add(row);inserted.add(row.get("id"));it.remove();}}
            if(before==pending.size())throw new IllegalStateException("Jerarquía inválida o cíclica");
        }
        return ordered;
    }
}
