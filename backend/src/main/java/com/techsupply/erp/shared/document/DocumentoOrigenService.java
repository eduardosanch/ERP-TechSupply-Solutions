package com.techsupply.erp.shared.document;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DocumentoOrigenService {

    private final DocumentoOrigenRepository repo;

    public DocumentoOrigenService(DocumentoOrigenRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public UUID registrarOEncontrar(String tipoDocumento, UUID documentoId, String folioExterno) {
        return repo.findByTipoDocumentoAndDocumentoId(tipoDocumento, documentoId)
                .map(DocumentoOrigen::getId)
                .orElseGet(() -> {
                    repo.insertIfAbsent(tipoDocumento, documentoId, folioExterno);
                    return repo.findByTipoDocumentoAndDocumentoId(tipoDocumento, documentoId)
                            .orElseThrow()
                            .getId();
                });
    }
}
