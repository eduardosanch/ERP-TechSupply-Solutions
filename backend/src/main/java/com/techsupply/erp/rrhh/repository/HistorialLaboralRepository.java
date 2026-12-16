package com.techsupply.erp.rrhh.repository;

import com.techsupply.erp.rrhh.domain.HistorialLaboral;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HistorialLaboralRepository extends JpaRepository<HistorialLaboral, UUID> {
    Optional<HistorialLaboral> findByEmpleadoIdAndFechaFinVigenciaIsNull(UUID empleadoId);
    List<HistorialLaboral> findByEmpleadoIdOrderByFechaInicioVigenciaDesc(UUID empleadoId);

    @org.springframework.data.jpa.repository.Query("SELECT h FROM HistorialLaboral h WHERE h.empleadoId=:empleado AND h.fechaInicioVigencia<=:fin AND (h.fechaFinVigencia IS NULL OR h.fechaFinVigencia>=:inicio) ORDER BY h.fechaInicioVigencia")
    List<HistorialLaboral> findVigentesEnPeriodo(@org.springframework.data.repository.query.Param("empleado") UUID empleado, @org.springframework.data.repository.query.Param("inicio") java.time.LocalDate inicio, @org.springframework.data.repository.query.Param("fin") java.time.LocalDate fin);
}
