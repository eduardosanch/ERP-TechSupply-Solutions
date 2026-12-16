package com.techsupply.erp.shared.outbox.service;

import com.techsupply.erp.shared.outbox.domain.DocumentoGenerado;
import com.techsupply.erp.shared.outbox.domain.TareaPersistente;
import com.techsupply.erp.shared.outbox.repository.DocumentoGeneradoRepository;
import com.techsupply.erp.shared.outbox.repository.TareaPersistenteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxServiceTest {

    @Mock
    private TareaPersistenteRepository tareaRepo;

    @Mock
    private DocumentoGeneradoRepository docRepo;

    @InjectMocks
    private OutboxService service;

    @Test
    void encolarSiNoExisteRetornaExistenteCuandoClaveYaExiste() {
        UUID id = UUID.randomUUID();
        TareaPersistente existente = new TareaPersistente();
        ReflectionTestUtils.setField(existente, "id", id);
        existente.setClaveEvento("PDF_BAL_2026_12");
        when(tareaRepo.findByClaveEvento("PDF_BAL_2026_12")).thenReturn(Optional.of(existente));

        TareaPersistente res = service.encolarSiNoExiste("PDF_BAL_2026_12", "PDF_BALANCE", "{}");

        assertEquals(id, res.getId());
        verify(tareaRepo, never()).save(any());
    }

    @Test
    void reclamarPendientesAsignaLeaseTokenEIncrementaIntentos() {
        TareaPersistente t = new TareaPersistente();
        t.setEstado("PENDIENTE");
        t.setIntentos(0);
        t.setMaxIntentos(5);

        when(tareaRepo.lockPendientesParaProcesar(10)).thenReturn(List.of(t));
        when(tareaRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        List<TareaPersistente> reclamadas = service.reclamarPendientes(10);

        assertEquals(1, reclamadas.size());
        assertEquals("EN_PROCESO", t.getEstado());
        assertEquals(1, t.getIntentos());
        assertNotNull(t.getLeaseToken());
        assertNotNull(t.getLeaseHasta());
    }

    @Test
    void marcarCompletadaGuardaDocumentoCuandoLeaseEsValido() {
        UUID tareaId = UUID.randomUUID();
        UUID lease = UUID.randomUUID();
        UUID origenId = UUID.randomUUID();

        TareaPersistente t = new TareaPersistente();
        t.setEstado("EN_PROCESO");
        t.setLeaseToken(lease);

        when(tareaRepo.findById(tareaId)).thenReturn(Optional.of(t));
        when(docRepo.findByTareaId(tareaId)).thenReturn(Optional.empty());
        when(tareaRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.marcarCompletada(tareaId, lease, origenId, "reportes/balance-2026-12.pdf", "PDF");

        assertEquals("COMPLETADA", t.getEstado());
        assertNull(t.getLeaseToken());
        assertNull(t.getLeaseHasta());
        verify(docRepo).save(any(DocumentoGenerado.class));
    }

    @Test
    void marcarCompletadaRechazaLeaseTokenInvalido() {
        UUID tareaId = UUID.randomUUID();
        TareaPersistente t = new TareaPersistente();
        t.setEstado("EN_PROCESO");
        t.setLeaseToken(UUID.randomUUID());

        when(tareaRepo.findById(tareaId)).thenReturn(Optional.of(t));

        assertThrows(IllegalStateException.class, () ->
                service.marcarCompletada(tareaId, UUID.randomUUID(), null, "doc.pdf", "PDF"));
        verify(docRepo, never()).save(any());
    }

    @Test
    void marcarFalloMarcaFallidaCuandoAlcanzaMaxIntentos() {
        UUID tareaId = UUID.randomUUID();
        UUID lease = UUID.randomUUID();
        TareaPersistente t = new TareaPersistente();
        t.setEstado("EN_PROCESO");
        t.setLeaseToken(lease);
        t.setIntentos(5);
        t.setMaxIntentos(5);

        when(tareaRepo.findById(tareaId)).thenReturn(Optional.of(t));
        when(tareaRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.marcarFallo(tareaId, lease, "Timeout de almacenamiento");

        assertEquals("FALLIDA", t.getEstado());
        assertNull(t.getLeaseToken());
        assertNull(t.getLeaseHasta());
        assertEquals("Timeout de almacenamiento", t.getUltimoError());
    }
}
