package com.techsupply.erp.nexus.application;

import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.ventas.api.dto.*;
import com.techsupply.erp.ventas.domain.*;
import com.techsupply.erp.ventas.repository.*;
import com.techsupply.erp.ventas.service.DespachoFacturacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.ZoneOffset;

/**
 * Fachada de aplicación de Nexus: una orden se entrega y factura en un único commit.
 * El lock de la orden hace que un reintento recupere los documentos existentes.
 */
@Service
public class FlujoComercialService implements DespachoCompletoUseCase {
 private final OrdenVentaRepository ordenes;
 private final RemisionRepository remisiones;
 private final FacturaRepository facturas;
 private final DespachoFacturacionService despacho;
 private final AuthPort auth;
 private final com.techsupply.erp.maestra.repository.AlmacenRepository almacenes;
 public FlujoComercialService(OrdenVentaRepository ordenes,RemisionRepository remisiones,FacturaRepository facturas,DespachoFacturacionService despacho,AuthPort auth,com.techsupply.erp.maestra.repository.AlmacenRepository almacenes){this.almacenes=almacenes;this.ordenes=ordenes;this.remisiones=remisiones;this.facturas=facturas;this.despacho=despacho;this.auth=auth;}
 @Override @Transactional
 public DespachoCompletoResult despachar(RemisionRequest request,String ip){
  auth.requirePermission("VENTAS:REMISION:CREATE");auth.requirePermission("VENTAS:FACTURA:CREATE");
  OrdenVenta orden=ordenes.findByIdForUpdate(request.ordenVentaId()).orElseThrow(()->new ResourceNotFoundException("Orden no encontrada"));
  // La verificación de alcance se ejecuta también cuando se recupera un resultado.
  var almacen=almacenes.findById(orden.getAlmacenId()).orElseThrow(()->new ResourceNotFoundException("Almacén no encontrado"));
  auth.requireSedeAccess(almacen.getSedeId());
  var rem=remisiones.findByOrdenVentaId(orden.getId());var fac=facturas.findByOrdenVentaId(orden.getId());
  if(rem.isPresent() && fac.isPresent()){
   Remision r=rem.get();Factura f=fac.get();
   return new DespachoCompletoResult(new RemisionResponse(r.getId(),r.getFolio(),r.getOrdenVentaId(),r.getRutaEntregaId(),r.getFechaDespacho().atOffset(ZoneOffset.UTC)),new FacturaResponse(f.getId(),f.getFolioInterno(),f.getOrdenVentaId(),f.getClienteId(),f.getFechaEmision().atOffset(ZoneOffset.UTC),f.getSubtotal(),f.getIva(),f.getTotal(),f.getEstadoPago()),true);
  }
  if(rem.isPresent() || fac.isPresent())throw new BusinessException("La orden tiene documentos parciales previos; revise su trazabilidad antes de continuar");
  RemisionResponse remision=despacho.crearRemision(request,ip);
  FacturaResponse factura=despacho.emitirFactura(new FacturaRequest(orden.getId()),ip);
  return new DespachoCompletoResult(remision,factura,false);
 }
}
