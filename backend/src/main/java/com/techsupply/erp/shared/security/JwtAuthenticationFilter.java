package com.techsupply.erp.shared.security;

import com.techsupply.erp.seguridad.domain.Permiso;
import com.techsupply.erp.seguridad.domain.Rol;
import com.techsupply.erp.seguridad.domain.Usuario;
import com.techsupply.erp.seguridad.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtProvider jwtProvider;
    private final UsuarioRepository usuarioRepository;

    public JwtAuthenticationFilter(JwtProvider jwtProvider, UsuarioRepository usuarioRepository) {
        this.jwtProvider = jwtProvider;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            UUID userId = jwtProvider.parseUserId(token);
            if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                usuarioRepository.findWithRolesAndPermisosById(userId)
                        .filter(Usuario::isActivo)
                        .ifPresent(this::setSecurityContext);
            }
        }
        filterChain.doFilter(request, response);
    }

    private void setSecurityContext(Usuario u) {
        Set<String> roles = u.getRoles().stream()
                .filter(Rol::isActivo)
                .map(Rol::getNombre)
                .collect(Collectors.toSet());

        Set<String> permisos = u.getRoles().stream()
                .filter(Rol::isActivo)
                .flatMap(r -> r.getPermisos().stream())
                .map(Permiso::getCodigo)
                .collect(Collectors.toSet());

        AuthenticatedUser principal = new AuthenticatedUser(
                u.getId(), u.getUsername(), u.getEmail(),
                u.getEmpleadoId(), u.getClienteId(), u.getSedeId(),
                roles, permisos
        );

        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        roles.forEach(r -> authorities.add(new SimpleGrantedAuthority("ROLE_" + r)));
        permisos.forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));

        var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }
}
