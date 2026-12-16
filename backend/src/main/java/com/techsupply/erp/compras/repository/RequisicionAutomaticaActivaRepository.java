package com.techsupply.erp.compras.repository;

import com.techsupply.erp.compras.domain.RequisicionAutomaticaActiva;
import com.techsupply.erp.compras.domain.RequisicionAutomaticaActivaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface RequisicionAutomaticaActivaRepository extends JpaRepository<RequisicionAutomaticaActiva, RequisicionAutomaticaActivaId> {

    @Modifying
    @Query(value = """
            INSERT INTO requisicion_automatica_activa (producto_id, almacen_id, requisicion_id)
            VALUES (:productoId, :almacenId, :requisicionId)
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("productoId") UUID productoId,
                       @Param("almacenId") UUID almacenId,
                       @Param("requisicionId") UUID requisicionId);

    void deleteByRequisicionId(UUID requisicionId);
}
