package com.techsupply.erp.nexus;

import com.fasterxml.jackson.databind.*;
import com.techsupply.erp.maestra.repository.*;
import com.techsupply.erp.inventario.repository.StockAlmacenRepository;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.ventas.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("postgres")
@AutoConfigureMockMvc
class NexusFlowIntegrationTest extends com.techsupply.erp.PostgresTestSupport {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json; @Autowired ProductoRepository productos; @Autowired ClienteRepository clientes; @Autowired AlmacenRepository almacenes; @Autowired StockAlmacenRepository stock; @Autowired OrdenVentaRepository ordenes; @Autowired FacturaRepository facturas; @Autowired RemisionRepository remisiones; @Autowired CuentaContableRepository cuentas;
 String token; UUID producto,cliente,almacen;
 @BeforeEach void init() throws Exception {
  token=login("admin");producto=productos.findAll().stream().filter(p->p.getSku().equals("NET-001")).findFirst().orElseThrow().getId();cliente=clientes.findAll().getFirst().getId();almacen=almacenes.findAll().getFirst().getId();
 }
 String login(String username) throws Exception {return json.readTree(mvc.perform(post("/api/v1/auth/login").contentType("application/json").content(json.writeValueAsString(Map.of("username",username,"password","Nexus2026!")))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("accessToken").asText();}
 JsonNode create(String key,int cantidad) throws Exception {
  return json.readTree(mvc.perform(post("/api/v1/ventas/ordenes").header("Authorization","Bearer "+token).contentType("application/json").content(json.writeValueAsString(Map.of("clienteId",cliente,"almacenId",almacen,"canal","OFICINA_COMERCIAL","condicionPago","CREDITO","descuentoTotal",0,"idempotencyKey",key,"detalles",List.of(Map.of("productoId",producto,"cantidad",cantidad)))))).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
 }
 JsonNode dispatch(UUID orden,int expected) throws Exception {
  return json.readTree(mvc.perform(post("/api/v1/nexus/despachos").header("Authorization","Bearer "+token).contentType("application/json").content(json.writeValueAsString(Map.of("ordenVentaId",orden,"transportista","Nexus local")))).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString());
 }
 @Test void authenticacionYContextoLocal() throws Exception {
  mvc.perform(get("/api/v1/nexus/contexto-comercial")).andExpect(status().isUnauthorized());
  mvc.perform(get("/api/v1/nexus/contexto-comercial").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.productos.length()").value(6));
 }
 @Test void despachoFacturaReintentoNoDuplica() throws Exception {
  UUID id=UUID.fromString(create(UUID.randomUUID().toString(),1).get("id").asText());
  int fisico=stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow().getCantidadFisica();
  JsonNode first=dispatch(id,200);assertFalse(first.get("recuperado").asBoolean());
  assertTrue(facturas.findByOrdenVentaId(id).isPresent());assertTrue(remisiones.findByOrdenVentaId(id).isPresent());
  assertEquals(fisico-1,stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow().getCantidadFisica());
  JsonNode replay=dispatch(id,200);assertTrue(replay.get("recuperado").asBoolean());
  assertEquals(first.get("factura").get("id"),replay.get("factura").get("id"));
  assertEquals(fisico-1,stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow().getCantidadFisica());
 }
 @Test void falloContableRevierteDespachoCompleto() throws Exception {
  UUID id=UUID.fromString(create(UUID.randomUUID().toString(),1).get("id").asText());
  int fisico=stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow().getCantidadFisica();
  var cuenta=cuentas.findByCodigo("4101").orElseThrow();cuenta.setActivo(false);cuentas.saveAndFlush(cuenta);
  try{dispatch(id,422);}finally{cuenta.setActivo(true);cuentas.saveAndFlush(cuenta);}
  assertEquals("CONFIRMADA",ordenes.findById(id).orElseThrow().getEstado());
  assertTrue(facturas.findByOrdenVentaId(id).isEmpty());assertTrue(remisiones.findByOrdenVentaId(id).isEmpty());
  assertEquals(fisico,stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow().getCantidadFisica());
 }
 @Test void claveOrdenIdempotenteYConflicto() throws Exception {
  String key=UUID.randomUUID().toString();JsonNode first=create(key,1);assertEquals(first.get("id"),create(key,1).get("id"));
 }
 @Test void clienteSoloVeSuContextoYNoDespacha() throws Exception {
  String customerToken=login("cliente");
  mvc.perform(get("/api/v1/nexus/contexto-comercial").header("Authorization","Bearer "+customerToken)).andExpect(status().isOk()).andExpect(jsonPath("$.clientes.length()").value(1));
  UUID id=UUID.fromString(create(UUID.randomUUID().toString(),1).get("id").asText());
  mvc.perform(post("/api/v1/nexus/despachos").header("Authorization","Bearer "+customerToken).contentType("application/json").content(json.writeValueAsString(Map.of("ordenVentaId",id,"transportista","Local")))).andExpect(status().isForbidden());
 }
 @Test void inventarioInicialYCuentasDisponibles() {
  assertEquals(6,productos.count());assertTrue(cuentas.findByCodigo("1104").isPresent());assertNotNull(almacenes.findAll().getFirst().getSedeId());
 }

 JsonNode postJson(String path,Object body,int expected) throws Exception {
  return json.readTree(mvc.perform(post("/api/v1"+path).header("Authorization","Bearer "+token).contentType("application/json").content(json.writeValueAsString(body))).andExpect(status().is(expected)).andReturn().getResponse().getContentAsString());
 }
 @Test void consultasDeTodosLosModulosYReportesSinErrores() throws Exception {
  for(String path:List.of("/productos","/proveedores","/clientes","/sedes","/departamentos","/almacenes","/rutas","/inventario/stock","/inventario/alertas","/compras/requisiciones","/compras/ordenes","/rrhh/empleados","/rrhh/nominas","/contabilidad/asientos","/contabilidad/cuentas","/reportes/dashboard","/reportes/operativo","/reportes/rentabilidad","/reportes/libro-mayor","/reportes/balance-general","/reportes/estado-resultados","/reportes/conciliacion-bancaria","/reportes/fiscal")){
   mvc.perform(get("/api/v1"+path).header("Authorization","Bearer "+token)).andExpect(status().isOk());
  }
 }
 @Test void exportacionesPdfYCsvValidas() throws Exception {
  byte[] pdf=mvc.perform(get("/api/v1/reportes/pdf/balance-general").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(content().contentType("application/pdf")).andReturn().getResponse().getContentAsByteArray();
  assertTrue(new String(pdf,0,4,java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF"));
  mvc.perform(get("/api/v1/reportes/csv/estado-resultados").header("Authorization","Bearer "+token)).andExpect(status().isOk());
 }
 @Test void compraRecepcionIdempotenteYCxp() throws Exception {
  var dep=json.readTree(mvc.perform(get("/api/v1/departamentos").header("Authorization","Bearer "+token)).andReturn().getResponse().getContentAsString()).get("content").get(0).get("id").asText();
  String supplier=productos.findById(producto).orElseThrow().getProveedorId().toString();
  JsonNode req=postJson("/compras/requisiciones",Map.of("departamentoId",dep,"almacenId",almacen,"origen","MANUAL","justificacion","Prueba Nexus","detalles",List.of(Map.of("productoId",producto,"cantidadSolicitada",2))),201);
  postJson("/compras/requisiciones/"+req.get("id").asText()+"/aprobar",Map.of(),200);
  JsonNode oc=postJson("/compras/ordenes",Map.of("requisicionId",req.get("id").asText(),"proveedorId",supplier,"fechaEntregaEsperada",java.time.LocalDate.now().plusDays(3).toString(),"detalles",List.of(Map.of("productoId",producto,"cantidad",2,"precioUnitario",2200))),201);
  var body=Map.of("ordenCompraId",oc.get("id").asText(),"almacenId",almacen,"idempotencyKey",UUID.randomUUID().toString(),"detalles",List.of(Map.of("detalleOrdenCompraId",oc.get("detalles").get(0).get("id").asText(),"cantidadAceptada",2,"cantidadRechazada",0,"precioVerificado",2200)));
  int before=stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow().getCantidadFisica();
  JsonNode first=postJson("/compras/recepciones",body,201);assertEquals(first.get("id"),postJson("/compras/recepciones",body,201).get("id"));
  assertEquals(before+2,stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow().getCantidadFisica());
 }
 @Test void nominaCalculadaConfirmadaYPagadaEnDatosLocales() throws Exception {
  var today=java.time.LocalDate.now();
  JsonNode nom=postJson("/rrhh/nominas/borrador",Map.of("periodoInicio",today.withDayOfMonth(1).toString(),"periodoFin",today.withDayOfMonth(today.lengthOfMonth()).toString()),201);
  String id=nom.get("id").asText();postJson("/rrhh/nominas/"+id+"/confirmar",Map.of(),200);
  var body=Map.of("referencia","NX-TEST","idempotencyKey",UUID.randomUUID().toString());
  JsonNode pago=postJson("/rrhh/nominas/"+id+"/pagar",body,201);assertEquals(pago.get("id"),postJson("/rrhh/nominas/"+id+"/pagar",body,201).get("id"));
 }

 @Test void contratoOpenApiIncluyeNuevaFrontera() throws Exception {
  String contract=mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
  JsonNode spec=json.readTree(contract);assertTrue(spec.get("paths").has("/api/v1/nexus/despachos"));
  java.nio.file.Files.writeString(java.nio.file.Path.of("target/openapi.json"),json.writerWithDefaultPrettyPrinter().writeValueAsString(spec));
 }

 @Autowired org.springframework.jdbc.core.JdbcTemplate jdbc;
 @Test void postgresImponeIntegridadYConservaJsonb() {
  assertEquals("PostgreSQL",jdbc.execute((org.springframework.jdbc.core.ConnectionCallback<String>) c->c.getMetaData().getDatabaseProductName()));
  assertEquals("jsonb",jdbc.queryForObject("SELECT data_type FROM information_schema.columns WHERE table_schema=current_schema() AND table_name='bitacora_auditoria' AND column_name='valor_nuevo'",String.class));
  assertThrows(org.springframework.dao.DataIntegrityViolationException.class,()->jdbc.update("INSERT INTO stock_almacen(id,producto_id,almacen_id,cantidad_fisica,cantidad_reservada,ultima_actualizacion) VALUES(?,?,?,1,0,now())",UUID.randomUUID(),UUID.randomUUID(),almacen));
 }
 @Test void ventasConcurrentesNoSobrevendenEnPostgres() throws Exception {
  var before=stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow();
  int available=before.getCantidadFisica()-before.getCantidadReservada();
  assertTrue(available>0);
  var pool=java.util.concurrent.Executors.newFixedThreadPool(2);
  try {
   java.util.concurrent.Callable<org.springframework.test.web.servlet.MvcResult> operation=()->mvc.perform(post("/api/v1/ventas/ordenes").header("Authorization","Bearer "+token).contentType("application/json").content(json.writeValueAsString(Map.of("clienteId",cliente,"almacenId",almacen,"canal","OFICINA_COMERCIAL","condicionPago","CREDITO","descuentoTotal",0,"idempotencyKey",UUID.randomUUID().toString(),"detalles",List.of(Map.of("productoId",producto,"cantidad",available)))))).andReturn();
   var results=pool.invokeAll(List.of(operation,operation));
   var responses=List.of(results.get(0).get(),results.get(1).get());
   assertEquals(List.of(201,422),responses.stream().map(r->r.getResponse().getStatus()).sorted().toList());
   assertEquals(before.getCantidadFisica(),stock.findByProductoIdAndAlmacenId(producto,almacen).orElseThrow().getCantidadReservada());
   String winner=json.readTree(responses.stream().filter(r->r.getResponse().getStatus()==201).findFirst().orElseThrow().getResponse().getContentAsString()).get("id").asText();
   postJson("/ventas/ordenes/"+winner+"/cancelar",Map.of(),200);
  } finally { pool.shutdownNow(); }
 }
}
