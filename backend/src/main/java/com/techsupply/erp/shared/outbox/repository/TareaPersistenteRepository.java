package com.techsupply.erp.shared.outbox.repository;

import com.techsupply.erp.shared.outbox.domain.TareaPersistente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TareaPersistenteRepository extends JpaRepository<TareaPersistente, UUID> {
    Optional<TareaPersistente> findByClaveEvento(String claveEvento);

    @Query(value = """
            SELECT * FROM tarea_persistente
            WHERE (estado = 'PENDIENTE' OR (estado = 'EN_PROCESO' AND lease_hasta < NOW()))
              AND proxima_ejecucion <= NOW()
              AND intentos < max_intentos
            ORDER BY creado_en ASC
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<TareaPersistente> lockPendientesParaProcesar(@Param("limit") int limit);
}
