package com.techsupply.erp.maestra.repository;

import com.techsupply.erp.maestra.domain.Departamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.UUID;

public interface DepartamentoRepository extends JpaRepository<Departamento, UUID>, JpaSpecificationExecutor<Departamento> {
    List<Departamento> findAllByOrderByNombreAsc();
    List<Departamento> findBySedeId(UUID sedeId);
    boolean existsBySedeIdAndNombre(UUID sedeId, String nombre);
    boolean existsBySedeIdAndNombreAndIdNot(UUID sedeId, String nombre, UUID id);
}
