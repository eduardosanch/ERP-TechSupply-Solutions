package com.techsupply.erp.shared.document;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DocumentoOrigenRepository extends JpaRepository<DocumentoOrigen, UUID> {
    Optional<DocumentoOrigen> findByTipoDocumentoAndDocumentoId(String tipoDocumento, UUID documentoId);

    @Modifying
    @Query(value = """
            INSERT INTO documento_origen (id, tipo_documento, documento_id, folio_externo, fecha_evento)
            VALUES (gen_random_uuid(), :tipo, :docId, :folio, NOW())
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    void insertIfAbsent(@Param("tipo") String tipo, @Param("docId") UUID docId, @Param("folio") String folio);
}
