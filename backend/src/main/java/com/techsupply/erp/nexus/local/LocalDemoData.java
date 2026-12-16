package com.techsupply.erp.nexus.local;

import com.techsupply.erp.maestra.domain.*;
import com.techsupply.erp.seguridad.domain.*;
import com.techsupply.erp.inventario.domain.StockAlmacen;
import com.techsupply.erp.contabilidad.domain.*;
import com.techsupply.erp.rrhh.domain.*;
import com.techsupply.erp.shared.document.DocumentoOrigen;
import jakarta.persistence.EntityManager;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Datos de demostración opcionales. Desactivar app.demo.enabled en producción. */
@Component
@ConditionalOnProperty(name="app.demo.enabled", havingValue="true", matchIfMissing=false)
public class LocalDemoData implements ApplicationRunner {
    private final EntityManager em;
    private final PasswordEncoder encoder;
    public LocalDemoData(EntityManager em, PasswordEncoder encoder) { this.em=em; this.encoder=encoder; }
    private <T> T persist(T entity) { em.persist(entity); return entity; }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        if(em.find(com.techsupply.erp.shared.concurrency.BloqueoProceso.class,"NOMINA")==null)persist(new com.techsupply.erp.shared.concurrency.BloqueoProceso("NOMINA"));
        if (em.createQuery("select count(u) from Usuario u",Long.class).getSingleResult()>0) {
            if(em.createQuery("select count(c) from CuentaContable c where c.codigo='5201'",Long.class).getSingleResult()==0){CuentaContable cuenta=new CuentaContable();cuenta.setCodigo("5201");cuenta.setNombre("Gastos de nómina");cuenta.setTipo("EGRESO");cuenta.setNaturaleza("DEUDORA");cuenta.setNivel(1);persist(cuenta);}
            return;
        }
        Sede sede=new Sede(); sede.setNombre("Nexus · Centro logístico"); sede.setTipo("ALMACEN"); sede.setDireccion("Parque tecnológico, Ciudad de México"); persist(sede);
        for(String[] datos:new String[][]{{"Administración central","ADMINISTRATIVA"},{"Oficina comercial","COMERCIAL"}}){Sede s=new Sede();s.setNombre(datos[0]);s.setTipo(datos[1]);s.setDireccion("Ciudad de México");persist(s);}
        Almacen almacen=new Almacen();almacen.setSedeId(sede.getId());almacen.setCodigo("NX-01");almacen.setNombre("Almacén Nexus");almacen.setDireccion(sede.getDireccion());persist(almacen);
        Departamento operaciones=new Departamento();operaciones.setSedeId(sede.getId());operaciones.setNombre("Operaciones");persist(operaciones);
        Departamento comercial=new Departamento();comercial.setSedeId(sede.getId());comercial.setNombre("Comercial");persist(comercial);
        RutaEntrega ruta=new RutaEntrega();ruta.setAlmacenId(almacen.getId());ruta.setNombre("Ruta metropolitana");ruta.setZona("Centro");ruta.setTiempoEstimadoHrs(4);persist(ruta);
        List<CategoriaProducto> categorias=new ArrayList<>();
        for(String nombre:List.of("Redes","Cómputo","Periféricos")){CategoriaProducto c=new CategoriaProducto();c.setNombre(nombre);c.setNivel(1);persist(c);categorias.add(c);}
        Proveedor proveedor=new Proveedor();proveedor.setRfc("CNO010101AB1");proveedor.setRazonSocial("Circuitos del Norte");proveedor.setEmail("ventas@circuitos.test");proveedor.setContacto("Sofía Reyes");persist(proveedor);
        Proveedor segundo=new Proveedor();segundo.setRfc("DTI010101AB2");segundo.setRazonSocial("Distribución TI");segundo.setEmail("contacto@ti.test");persist(segundo);
        Cliente cliente=new Cliente();cliente.setRfc("ISO010101AB1");cliente.setRazonSocial("Integra Soluciones");cliente.setEmail("compras@integra.test");cliente.setDireccionEntrega("Av. Tecnología 120");cliente.setLimiteCredito(new BigDecimal("200000"));cliente.setDiasCredito(30);persist(cliente);
        Cliente vector=new Cliente();vector.setRfc("GVE010101AB2");vector.setRazonSocial("Grupo Vector");vector.setEmail("ti@vector.test");vector.setDireccionEntrega("Parque empresarial 50");vector.setLimiteCredito(new BigDecimal("150000"));vector.setDiasCredito(30);persist(vector);
        Object[][] productos={{"NET-001","Switch administrable 24 puertos",0,"3450","2200",12,32},{"NET-002","Router empresarial Wi-Fi 6",0,"2890","1750",8,6},{"CMP-001","SSD NVMe 1 TB",1,"1499","900",20,48},{"CMP-002","Memoria DDR5 32 GB",1,"1890","1150",15,27},{"PER-001","Monitor IPS 27 pulgadas",2,"4290","2800",10,8},{"PER-002","Teclado mecánico",2,"890","450",12,54}};
        BigDecimal valorApertura=BigDecimal.ZERO;
        for(Object[] d:productos){Producto p=new Producto();p.setSku((String)d[0]);p.setNombre((String)d[1]);p.setCategoriaId(categorias.get((int)d[2]).getId());p.setProveedorId(proveedor.getId());p.setPrecioVenta(new BigDecimal((String)d[3]));p.setPrecioCompraBase(new BigDecimal((String)d[4]));p.setStockMinimo((int)d[5]);p.setCodigoBarras("NX-"+d[0]);persist(p);StockAlmacen s=new StockAlmacen();s.setProductoId(p.getId());s.setAlmacenId(almacen.getId());s.setCantidadFisica((int)d[6]);persist(s);valorApertura=valorApertura.add(p.getPrecioCompraBase().multiply(BigDecimal.valueOf((int)d[6])));}
        Map<String,CuentaContable> cuentas=new LinkedHashMap<>();
        String[][] catalogo={{"1101","Bancos","ACTIVO","DEUDORA"},{"1102","Clientes","ACTIVO","DEUDORA"},{"1104","Inventario","ACTIVO","DEUDORA"},{"2101","Proveedores","PASIVO","ACREEDORA"},{"2102","IVA trasladado","PASIVO","ACREEDORA"},{"2103","Nómina por pagar","PASIVO","ACREEDORA"},{"2104","Retenciones por pagar","PASIVO","ACREEDORA"},{"3101","Capital inicial","CAPITAL","ACREEDORA"},{"4101","Ventas","INGRESO","ACREEDORA"},{"5101","Costo de ventas","EGRESO","DEUDORA"},{"5201","Sueldos y salarios","EGRESO","DEUDORA"},{"5103","Ajustes de inventario","EGRESO","DEUDORA"}};
        for(String[] d:catalogo){CuentaContable c=new CuentaContable();c.setCodigo(d[0]);c.setNombre(d[1]);c.setTipo(d[2]);c.setNaturaleza(d[3]);c.setNivel(1);persist(c);cuentas.put(d[0],c);}
        PeriodoContable actual=null;
        for(int mes=1;mes<=12;mes++){PeriodoContable p=new PeriodoContable();p.setAnio(Year.now().getValue());p.setMes(mes);persist(p);if(mes==LocalDate.now().getMonthValue())actual=p;for(Departamento d:List.of(operaciones,comercial)){PresupuestoDepartamento b=new PresupuestoDepartamento();b.setDepartamentoId(d.getId());b.setAnio(p.getAnio());b.setMes(mes);b.setMontoAsignado(new BigDecimal("500000"));persist(b);}}
        List<Empleado> empleados=new ArrayList<>();int numero=0;
        for(String[] d:new String[][]{{"Ana Torres","24000"},{"Diego Méndez","22000"},{"Lucía Ramos","18500"}}){Empleado e=new Empleado();e.setNumeroEmpleado("NX-"+(++numero));e.setNombreCompleto(d[0]);e.setSedeId(sede.getId());e.setDepartamentoId(operaciones.getId());e.setFechaIngreso(LocalDate.now().minusYears(2));persist(e);empleados.add(e);HistorialLaboral h=new HistorialLaboral();h.setEmpleadoId(e.getId());h.setDepartamentoId(operaciones.getId());h.setPuesto("Especialista");h.setTipoContrato("INDEFINIDO");h.setSalarioBase(new BigDecimal(d[1]));h.setFechaInicioVigencia(e.getFechaIngreso());persist(h);}
        Set<Permiso> permisos=new HashSet<>();
        for(String codigo:LocalPermissions.CODES){String[] c=codigo.split(":");Permiso p=new Permiso();p.setModulo(c[0]);p.setRecurso(c[1]);p.setAccion(c[2]);persist(p);permisos.add(p);}
        String hash=encoder.encode("Nexus2026!");Usuario admin=null;
        for(String[] d:new String[][]{{"admin","ADMIN"},{"compras","COMPRAS"},{"almacen","ALMACEN"},{"ventas","VENTAS"},{"contador","CONTABILIDAD"},{"rrhh","RRHH"},{"direccion","DIRECCION"},{"cliente","CLIENTE"}}){Rol rol=new Rol();rol.setNombre(d[1]);rol.setDescripcion("Rol de demostración Nexus");Set<Permiso> granted=new HashSet<>();for(Permiso p:permisos)if(LocalPermissions.allows(d[1],p.getCodigo()))granted.add(p);rol.setPermisos(granted);persist(rol);Usuario u=new Usuario();u.setUsername(d[0]);u.setEmail(d[0]+"@nexus.local");u.setPasswordHash(hash);u.setSedeId(sede.getId());u.setRoles(new HashSet<>(Set.of(rol)));if(d[1].equals("CLIENTE"))u.setClienteId(cliente.getId());if(d[1].equals("RRHH"))u.setEmpleadoId(empleados.getFirst().getId());persist(u);if(d[1].equals("ADMIN"))admin=u;}
        // Apertura consistente: el inventario inicial tiene contraparte contable.
        AsientoContable asiento=new AsientoContable();asiento.setNumeroPoliza("NX-APERTURA");asiento.setPeriodoId(actual.getId());asiento.setUsuarioId(admin.getId());asiento.setConcepto("Apertura local Nexus");DocumentoOrigen origen=new DocumentoOrigen();origen.setTipoDocumento("APERTURA_LOCAL");origen.setDocumentoId(java.util.UUID.randomUUID());origen.setFolioExterno("NX-APERTURA");persist(origen);asiento.setDocumentoOrigenId(origen.getId());persist(asiento);
        DetalleAsiento debe=new DetalleAsiento();debe.setAsientoId(asiento.getId());debe.setCuentaId(cuentas.get("1104").getId());debe.setDebe(valorApertura);debe.setHaber(BigDecimal.ZERO);persist(debe);
        DetalleAsiento haber=new DetalleAsiento();haber.setAsientoId(asiento.getId());haber.setCuentaId(cuentas.get("3101").getId());haber.setDebe(BigDecimal.ZERO);haber.setHaber(valorApertura);persist(haber);
    }
}
