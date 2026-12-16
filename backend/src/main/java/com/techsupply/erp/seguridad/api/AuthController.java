package com.techsupply.erp.seguridad.api;

import com.techsupply.erp.seguridad.api.dto.LoginRequest;
import com.techsupply.erp.seguridad.api.dto.LoginResponse;
import com.techsupply.erp.seguridad.api.dto.UserInfoResponse;
import com.techsupply.erp.seguridad.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación (M1)", description = "Inicio de sesión JWT y perfil del usuario autenticado")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión con username y contraseña")
    public LoginResponse login(@Valid @RequestBody LoginRequest req, HttpServletRequest httpReq) {
        String forwarded = httpReq.getHeader("X-Forwarded-For");
        String ip = (forwarded != null && !forwarded.isBlank())
                ? forwarded.split(",")[0].trim()
                : httpReq.getRemoteAddr();
        return authService.login(req, ip);
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener perfil, roles y permisos del usuario autenticado")
    public UserInfoResponse me() {
        return authService.me();
    }
}
