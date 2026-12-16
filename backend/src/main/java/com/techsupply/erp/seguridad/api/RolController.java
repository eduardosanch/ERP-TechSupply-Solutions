package com.techsupply.erp.seguridad.api;

import com.techsupply.erp.seguridad.api.dto.PermisoResponse;
import com.techsupply.erp.seguridad.api.dto.RolResponse;
import com.techsupply.erp.seguridad.api.dto.UpdateRolPermisosRequest;
import com.techsupply.erp.seguridad.service.RolService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Roles y Permisos (M1)", description = "Catálogo de roles, permisos RBAC y asignación")
public class RolController {

    private final RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    @GetMapping("/roles")
    @Operation(summary = "Listar roles con sus permisos asignados")
    public List<RolResponse> listarRoles() {
        return rolService.listarRoles();
    }

    @GetMapping("/permisos")
    @Operation(summary = "Listar catálogo completo de permisos")
    public List<PermisoResponse> listarPermisos() {
        return rolService.listarPermisos();
    }

    @PutMapping("/roles/{id}/permisos")
    @Operation(summary = "Actualizar permisos asignados a un rol")
    public RolResponse actualizarPermisos(@PathVariable UUID id,
                                          @Valid @RequestBody UpdateRolPermisosRequest req,
                                          HttpServletRequest httpReq) {
        String forwarded = httpReq.getHeader("X-Forwarded-For");
        String ip = (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : httpReq.getRemoteAddr();
        return rolService.actualizarPermisos(id, req, ip);
    }
}
