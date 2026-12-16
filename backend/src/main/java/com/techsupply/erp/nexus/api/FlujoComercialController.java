package com.techsupply.erp.nexus.api;
import com.techsupply.erp.nexus.application.*;
import com.techsupply.erp.ventas.api.dto.RemisionRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
@RestController
@RequestMapping("/api/v1/nexus")
public class FlujoComercialController {
 private final DespachoCompletoUseCase flujo;
 private final ContextoComercialService contexto;
 public FlujoComercialController(DespachoCompletoUseCase flujo,ContextoComercialService contexto){this.flujo=flujo;this.contexto=contexto;}
 @GetMapping("/contexto-comercial")
 public java.util.Map<String,Object> contexto(){return contexto.consultar();}
 @PostMapping("/despachos")
 @Operation(summary="Despachar y facturar de forma atómica",description="Un reintento sobre una orden ya procesada devuelve sus documentos, sin descontar stock ni contabilizar de nuevo.")
 public DespachoCompletoResult despachar(@Valid @RequestBody RemisionRequest request,HttpServletRequest http){return flujo.despachar(request,http.getRemoteAddr());}
}
