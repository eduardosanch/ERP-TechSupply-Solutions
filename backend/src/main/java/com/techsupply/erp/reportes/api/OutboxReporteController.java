package com.techsupply.erp.reportes.api;

import com.techsupply.erp.shared.outbox.domain.TareaPersistente;
import com.techsupply.erp.shared.outbox.service.OutboxService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reportes/outbox")
public class OutboxReporteController {

    private final OutboxService outboxService;

    public OutboxReporteController(OutboxService outboxService) {
        this.outboxService = outboxService;
    }

    public record EncolarOutboxRequest(String claveEvento, String tipoTarea, String payloadJson) {
    }

    @PostMapping("/encolar")
    @PreAuthorize("hasAuthority('REPORTES:EXPORTAR:CREATE')")
    public ResponseEntity<TareaPersistente> encolar(@RequestBody EncolarOutboxRequest req) {
        String payload = (req.payloadJson() == null || req.payloadJson().isBlank()) ? "{}" : req.payloadJson();
        return ResponseEntity.ok(outboxService.encolarSiNoExiste(req.claveEvento(), req.tipoTarea(), payload));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('REPORTES:FINANCIERO:READ')")
    public ResponseEntity<List<TareaPersistente>> listar() {
        return ResponseEntity.ok(outboxService.listarRecientes());
    }
}
