package com.techsupply.erp.seguridad.api;

import com.techsupply.erp.seguridad.api.dto.BitacoraResponse;
import com.techsupply.erp.seguridad.service.BitacoraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bitacora")
@Tag(name = "Bitácora de Auditoría (C-04)", description = "Consulta inmutable de eventos y cambios")
public class BitacoraController {

    private final BitacoraService bitacoraService;

    public BitacoraController(BitacoraService bitacoraService) {
        this.bitacoraService = bitacoraService;
    }

    @GetMapping
    @Operation(summary = "Consultar bitácora paginada (opcional filtro por acción)")
    public Page<BitacoraResponse> listar(
            @RequestParam(required = false) String accion,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return bitacoraService.listar(accion, page, size);
    }
}
