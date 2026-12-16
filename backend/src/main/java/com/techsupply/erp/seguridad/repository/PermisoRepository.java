package com.techsupply.erp.seguridad.repository;

import com.techsupply.erp.seguridad.domain.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface PermisoRepository extends JpaRepository<Permiso, UUID> {
    List<Permiso> findAllByOrderByModuloAscRecursoAscAccionAsc();
}
