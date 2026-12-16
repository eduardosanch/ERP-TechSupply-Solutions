package com.techsupply.erp.contabilidad.repository;

import com.techsupply.erp.contabilidad.domain.PresupuestoDepartamento;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PresupuestoDepartamentoRepository extends JpaRepository<PresupuestoDepartamento, UUID>, JpaSpecificationExecutor<PresupuestoDepartamento> {
    Optional<PresupuestoDepartamento> findByDepartamentoIdAndAnioAndMes(UUID departamentoId, Integer anio, Integer mes);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PresupuestoDepartamento p WHERE p.id = :id")
    Optional<PresupuestoDepartamento> findByIdForUpdate(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PresupuestoDepartamento p WHERE p.departamentoId = :departamentoId AND p.anio = :anio AND p.mes = :mes")
    Optional<PresupuestoDepartamento> findByDepartamentoIdAndAnioAndMesForUpdate(
            @Param("departamentoId") UUID departamentoId,
            @Param("anio") Integer anio,
            @Param("mes") Integer mes
    );
}
