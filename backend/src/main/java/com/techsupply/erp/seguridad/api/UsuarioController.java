package com.techsupply.erp.seguridad.api;

import com.techsupply.erp.seguridad.api.dto.CreateUsuarioRequest;
import com.techsupply.erp.seguridad.api.dto.UpdateUsuarioRequest;
import com.techsupply.erp.seguridad.api.dto.UsuarioResponse;
import com.techsupply.erp.seguridad.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios (M1)", description = "Gestión de usuarios y asignación de roles")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuarios del sistema")
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear nuevo usuario")
    public UsuarioResponse crear(@Valid @RequestBody CreateUsuarioRequest req, HttpServletRequest httpReq) {
        return usuarioService.crear(req, resolveIp(httpReq));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario y roles")
    public UsuarioResponse actualizar(@PathVariable UUID id,
                                      @Valid @RequestBody UpdateUsuarioRequest req,
                                      HttpServletRequest httpReq) {
        return usuarioService.actualizar(id, req, resolveIp(httpReq));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactivar usuario (baja lógica)")
    public void desactivar(@PathVariable UUID id, HttpServletRequest httpReq) {
        usuarioService.desactivar(id, resolveIp(httpReq));
    }

    private String resolveIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        return (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : req.getRemoteAddr();
    }
}
