package com.techsupply.erp.rrhh.repository;

import com.techsupply.erp.rrhh.domain.SolicitudVacaciones;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SolicitudVacacionesRepository extends JpaRepository<SolicitudVacaciones, UUID>, JpaSpecificationExecutor<SolicitudVacaciones> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SolicitudVacaciones s WHERE s.id = :id")
    Optional<SolicitudVacaciones> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT (COUNT(s) > 0) FROM SolicitudVacaciones s WHERE s.empleadoId=:empleado AND (:excluir IS NULL OR s.id<>:excluir) AND s.estado IN ('PENDIENTE','APROBADA') AND s.fechaInicio<=:fin AND s.fechaFin>=:inicio")
    boolean existsSuperpuesta(@Param("empleado") UUID empleado, @Param("excluir") UUID excluir, @Param("inicio") java.time.LocalDate inicio, @Param("fin") java.time.LocalDate fin);
    @Query("SELECT (COUNT(s) > 0) FROM SolicitudVacaciones s WHERE s.empleadoId=:empleado AND s.id<>:excluir AND s.estado='APROBADA' AND s.fechaInicio<=:fin AND s.fechaFin>=:inicio")
    boolean existsAprobadaSuperpuesta(@Param("empleado") UUID empleado, @Param("excluir") UUID excluir, @Param("inicio") java.time.LocalDate inicio, @Param("fin") java.time.LocalDate fin);
}
