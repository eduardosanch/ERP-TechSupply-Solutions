package com.techsupply.erp.contabilidad.repository;

import com.techsupply.erp.contabilidad.domain.PeriodoContable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PeriodoContableRepository extends JpaRepository<PeriodoContable, UUID>, JpaSpecificationExecutor<PeriodoContable> {
    Optional<PeriodoContable> findByAnioAndMes(Integer anio, Integer mes);
    Optional<PeriodoContable> findFirstByEstadoOrderByAnioDescMesDesc(String estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PeriodoContable p WHERE p.id = :id")
    Optional<PeriodoContable> findByIdForUpdate(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PeriodoContable p WHERE p.anio = :anio AND p.mes = :mes")
    Optional<PeriodoContable> findByAnioAndMesForUpdate(@Param("anio") Integer anio, @Param("mes") Integer mes);
}
