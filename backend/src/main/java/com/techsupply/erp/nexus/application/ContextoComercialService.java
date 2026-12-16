package com.techsupply.erp.nexus.application;
import com.techsupply.erp.maestra.repository.*;
import com.techsupply.erp.shared.security.AuthPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
/** Proyección de lectura para el flujo de ventas y el portal B2B. */
@Service
public class ContextoComercialService {
 private final ProductoRepository productos;private final ClienteRepository clientes;private final AlmacenRepository almacenes;private final AuthPort auth;
 public ContextoComercialService(ProductoRepository productos,ClienteRepository clientes,AlmacenRepository almacenes,AuthPort auth){this.productos=productos;this.clientes=clientes;this.almacenes=almacenes;this.auth=auth;}
 @Transactional(readOnly=true)
 public Map<String,Object> consultar(){
  auth.requirePermission("VENTAS:ORDEN:READ");var user=auth.getCurrentUser();
  var clients=clientes.findAll().stream().filter(c->c.isActivo()&&(user.clienteId()==null||user.clienteId().equals(c.getId()))).map(c->Map.of("id",c.getId(),"nombre",c.getRazonSocial(),"limiteCredito",c.getLimiteCredito(),"saldo",c.getSaldoActual(),"comprometido",c.getCreditoComprometido())).toList();
  var products=productos.findAll().stream().filter(p->p.isActivo()).map(p->Map.of("id",p.getId(),"nombre",p.getNombre(),"sku",p.getSku(),"precio",p.getPrecioVenta())).toList();
  var stores=almacenes.findAll().stream().filter(a->a.isActivo()&&(user.clienteId()!=null||auth.hasGlobalSedeAccess()||a.getSedeId().equals(user.sedeId()))).map(a->Map.of("id",a.getId(),"nombre",a.getNombre())).toList();
  return Map.of("clientes",clients,"productos",products,"almacenes",stores);
 }
}
