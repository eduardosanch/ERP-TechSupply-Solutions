package com.techsupply.erp.rrhh.repository;

import com.techsupply.erp.rrhh.domain.Nomina;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface NominaRepository extends JpaRepository<Nomina, UUID>, JpaSpecificationExecutor<Nomina> {
    boolean existsByPeriodoInicioAndPeriodoFin(LocalDate periodoInicio, LocalDate periodoFin);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT n FROM Nomina n WHERE n.id = :id")
    Optional<Nomina> findByIdForUpdate(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT n FROM Nomina n WHERE n.periodoInicio<=:fin AND n.periodoFin>=:inicio AND n.estado<>'CANCELADA'")
    java.util.List<Nomina> findOverlappingForUpdate(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);
}
