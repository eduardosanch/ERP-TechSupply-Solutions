package com.techsupply.erp.rrhh.repository;

import com.techsupply.erp.rrhh.domain.RegistroAsistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroAsistenciaRepository extends JpaRepository<RegistroAsistencia, UUID>, JpaSpecificationExecutor<RegistroAsistencia> {
    Optional<RegistroAsistencia> findByEmpleadoIdAndFecha(UUID empleadoId, LocalDate fecha);
    List<RegistroAsistencia> findByEmpleadoIdAndFechaBetween(UUID empleadoId, LocalDate inicio, LocalDate fin);
}
