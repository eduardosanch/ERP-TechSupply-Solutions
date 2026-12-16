package com.techsupply.erp.shared.outbox.service;

import com.techsupply.erp.shared.outbox.domain.DocumentoGenerado;
import com.techsupply.erp.shared.outbox.domain.TareaPersistente;
import com.techsupply.erp.shared.outbox.repository.DocumentoGeneradoRepository;
import com.techsupply.erp.shared.outbox.repository.TareaPersistenteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class OutboxService {

    private final TareaPersistenteRepository tareaRepo;
    private final DocumentoGeneradoRepository docRepo;

    public OutboxService(TareaPersistenteRepository tareaRepo, DocumentoGeneradoRepository docRepo) {
        this.tareaRepo = tareaRepo;
        this.docRepo = docRepo;
    }

    @Transactional
    public TareaPersistente encolarSiNoExiste(String claveEvento, String tipoTarea, String payloadJson) {
        return tareaRepo.findByClaveEvento(claveEvento).orElseGet(() -> {
            TareaPersistente t = new TareaPersistente();
            t.setClaveEvento(claveEvento);
            t.setTipoTarea(tipoTarea);
            t.setPayload(payloadJson);
            t.setEstado("PENDIENTE");
            return tareaRepo.save(t);
        });
    }

    @Transactional
    public List<TareaPersistente> reclamarPendientes(int batchSize) {
        List<TareaPersistente> tareas = tareaRepo.lockPendientesParaProcesar(batchSize);
        Instant now = Instant.now();
        Instant lease = now.plusSeconds(60);
        for (TareaPersistente t : tareas) {
            t.setEstado("EN_PROCESO");
            t.setLeaseToken(UUID.randomUUID());
            t.setLeaseHasta(lease);
            t.setIntentos(t.getIntentos() + 1);
            t.setActualizadoEn(now);
            tareaRepo.save(t);
        }
        return tareas;
    }

    @Transactional
    public void marcarCompletada(UUID tareaId,
                                 UUID leaseToken,
                                 UUID documentoOrigenId,
                                 String claveAlmacenamiento,
                                 String formato) {
        TareaPersistente t = tareaRepo.findById(tareaId)
                .orElseThrow(() -> new IllegalStateException("Tarea outbox no encontrada: " + tareaId));
        if (!"EN_PROCESO".equals(t.getEstado()) || !Objects.equals(t.getLeaseToken(), leaseToken)) {
            throw new IllegalStateException("Lease token inválido o expirado para tarea outbox: " + tareaId);
        }
        t.setEstado("COMPLETADA");
        t.setLeaseToken(null);
        t.setLeaseHasta(null);
        t.setUltimoError(null);
        t.setActualizadoEn(Instant.now());
        tareaRepo.save(t);

        if (claveAlmacenamiento != null && docRepo.findByTareaId(tareaId).isEmpty()) {
            DocumentoGenerado doc = new DocumentoGenerado();
            doc.setTareaId(tareaId);
            doc.setDocumentoOrigenId(documentoOrigenId);
            doc.setClaveAlmacenamiento(claveAlmacenamiento);
            doc.setFormato(formato != null ? formato : "PDF");
            docRepo.save(doc);
        }
    }

    @Transactional
    public void marcarFallo(UUID tareaId, UUID leaseToken, String error) {
        TareaPersistente t = tareaRepo.findById(tareaId)
                .orElseThrow(() -> new IllegalStateException("Tarea outbox no encontrada: " + tareaId));
        if (!"EN_PROCESO".equals(t.getEstado()) || !Objects.equals(t.getLeaseToken(), leaseToken)) {
            return;
        }
        Instant now = Instant.now();
        boolean agotado = t.getIntentos() >= t.getMaxIntentos();
        t.setEstado(agotado ? "FALLIDA" : "PENDIENTE");
        t.setLeaseToken(null);
        t.setLeaseHasta(null);
        t.setUltimoError(error);
        t.setProximaEjecucion(now.plusSeconds(30));
        t.setActualizadoEn(now);
        tareaRepo.save(t);
    }

    @Transactional(readOnly = true)
    public List<TareaPersistente> listarRecientes() {
        return tareaRepo.findAll();
    }
}
