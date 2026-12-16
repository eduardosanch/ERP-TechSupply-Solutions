package com.techsupply.erp.maestra.repository;

import com.techsupply.erp.maestra.domain.Sede;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface SedeRepository extends JpaRepository<Sede, UUID>, JpaSpecificationExecutor<Sede> {
    List<Sede> findAllByOrderByNombreAsc();
    boolean existsByNombre(String nombre);
    boolean existsByNombreAndIdNot(String nombre, UUID id);
}
