package com.techsupply.erp.seguridad.repository;

import com.techsupply.erp.seguridad.domain.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    @EntityGraph(attributePaths = {"roles", "roles.permisos"})
    Optional<Usuario> findWithRolesAndPermisosByUsername(String username);

    @EntityGraph(attributePaths = {"roles", "roles.permisos"})
    Optional<Usuario> findWithRolesAndPermisosById(UUID id);

    @EntityGraph(attributePaths = {"roles"})
    List<Usuario> findAllByOrderByCreadoEnDesc();

    @Query("SELECT count(DISTINCT u.id) FROM Usuario u JOIN u.roles r WHERE u.activo = true AND r.nombre = 'ADMIN'")
    long countActiveAdmins();

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
