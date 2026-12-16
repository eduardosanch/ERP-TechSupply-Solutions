package com.techsupply.erp.seguridad.repository;

import com.techsupply.erp.seguridad.domain.Rol;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RolRepository extends JpaRepository<Rol, UUID> {

    Optional<Rol> findByNombre(String nombre);

    @EntityGraph(attributePaths = {"permisos"})
    List<Rol> findAllByOrderByNombreAsc();

    @EntityGraph(attributePaths = {"permisos"})
    Optional<Rol> findWithPermisosById(UUID id);
}
