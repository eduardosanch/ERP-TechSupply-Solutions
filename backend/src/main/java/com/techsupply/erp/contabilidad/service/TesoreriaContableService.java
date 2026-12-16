package com.techsupply.erp.contabilidad.service;

import com.techsupply.erp.compras.domain.CuentaPorPagar;
import com.techsupply.erp.compras.repository.CuentaPorPagarRepository;
import com.techsupply.erp.contabilidad.api.dto.DetalleAsientoRequest;
import com.techsupply.erp.contabilidad.api.dto.PagoProveedorRequest;
import com.techsupply.erp.contabilidad.api.dto.PagoProveedorResponse;
import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.domain.PagoProveedor;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.contabilidad.repository.PagoProveedorRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class TesoreriaContableService {

    private final PagoProveedorRepository pagoProvRepo;
    private final CuentaPorPagarRepository cxpRepo;
    private final CuentaContableRepository cuentaRepo;
    private final DocumentoOrigenService docOrigenService;
    private final AsientoContableService asientoService;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public TesoreriaContableService(PagoProveedorRepository pagoProvRepo,
                                    CuentaPorPagarRepository cxpRepo,
                                    CuentaContableRepository cuentaRepo,
                                    DocumentoOrigenService docOrigenService,
                                    AsientoContableService asientoService,
                                    AuthPort authPort,
                                    CrudSupport crudSupport,
                                    AuditLoggerPort auditLogger) {
        this.pagoProvRepo = pagoProvRepo;
        this.cxpRepo = cxpRepo;
        this.cuentaRepo = cuentaRepo;
        this.docOrigenService = docOrigenService;
        this.asientoService = asientoService;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<CuentaPorPagar> listarCuentasPorPagar(int page, int size, String estado) {
        authPort.requirePermission("CONTABILIDAD:ASIENTO:READ");
        Specification<CuentaPorPagar> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (estado != null && !estado.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estado"), estado.trim()));
        }
        return crudSupport.listarPaginado(cxpRepo, spec, page, size, Sort.by("fechaVencimiento").ascending(), c -> c);
    }

    @Transactional(readOnly = true)
    public PageResponse<PagoProveedorResponse> listarPagosProveedor(int page, int size, UUID cuentaPorPagarId) {
        authPort.requirePermission("CONTABILIDAD:ASIENTO:READ");
        Specification<PagoProveedor> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (cuentaPorPagarId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("cuentaPorPagarId"), cuentaPorPagarId));
        }
        return crudSupport.listarPaginado(pagoProvRepo, spec, page, size, Sort.by("fechaPago").descending(), this::toResponse);
    }

    @Transactional
    public PagoProveedorResponse pagarProveedor(PagoProveedorRequest req, String ip) {
        authPort.requirePermission("CONTABILIDAD:ASIENTO:CREATE");
        String key = req.idempotencyKey().trim();
        String metodo = req.metodoPago().trim();
        String ref = req.referencia() != null ? req.referencia().trim() : null;

        CuentaPorPagar cxp = cxpRepo.findByIdForUpdate(req.cuentaPorPagarId())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta por pagar no encontrada: " + req.cuentaPorPagarId()));

        Optional<PagoProveedor> existente = pagoProvRepo.findByIdempotencyKey(key);
        if (existente.isPresent()) {
            return validarIdempotencia(existente.get(), req, metodo, ref);
        }

        if ("PAGADA".equals(cxp.getEstado())) {
            throw new BusinessException("La cuenta por pagar ya está liquidada");
        }
        if (req.monto().compareTo(cxp.getSaldoPendiente()) > 0) {
            throw new BusinessException("El monto excede el saldo pendiente de la CxP");
        }

        CuentaContable cProveedores = cuentaRepo.findByCodigo("2101")
                .orElseThrow(() -> new BusinessException("Cuenta contable requerida no configurada: 2101 (Proveedores)"));
        CuentaContable cBancos = cuentaRepo.findByCodigo("1101")
                .orElseThrow(() -> new BusinessException("Cuenta contable requerida no configurada: 1101 (Bancos)"));

        PagoProveedor pago = new PagoProveedor();
        pago.setCuentaPorPagarId(cxp.getId());
        pago.setUsuarioId(authPort.getCurrentUser().id());
        pago.setMonto(req.monto());
        pago.setMetodoPago(metodo);
        pago.setReferencia(ref);
        pago.setIdempotencyKey(key);

        PagoProveedor saved;
        try {
            saved = pagoProvRepo.saveAndFlush(pago);
        } catch (DataIntegrityViolationException ex) {
            PagoProveedor concurrente = pagoProvRepo.findByIdempotencyKey(key).orElseThrow(() -> ex);
            return validarIdempotencia(concurrente, req, metodo, ref);
        }

        cxp.setSaldoPendiente(cxp.getSaldoPendiente().subtract(req.monto()));
        cxp.setEstado(cxp.getSaldoPendiente().compareTo(BigDecimal.ZERO) == 0 ? "PAGADA" : "PARCIAL");
        cxpRepo.save(cxp);

        UUID docOrigenId = docOrigenService.registrarOEncontrar(
                "PAGO_PROVEEDOR",
                saved.getId(),
                ref != null ? ref : saved.getId().toString()
        );

        asientoService.generarAsientoAutomatico(
                docOrigenId,
                "Pago a proveedor CxP " + cxp.getId(),
                List.of(
                        new DetalleAsientoRequest(cProveedores.getId(), req.monto(), BigDecimal.ZERO, "Liquidación CxP"),
                        new DetalleAsientoRequest(cBancos.getId(), BigDecimal.ZERO, req.monto(), "Salida bancaria")
                ),
                ip
        );

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "PAGO_PROVEEDOR",
                saved.getId(),
                "CREATE",
                null,
                Map.of("cxpId", cxp.getId(), "monto", saved.getMonto(), "estadoCxp", cxp.getEstado()),
                ip
        );
        return toResponse(saved);
    }

    private PagoProveedorResponse validarIdempotencia(PagoProveedor p, PagoProveedorRequest req, String metodo, String ref) {
        if (!p.getCuentaPorPagarId().equals(req.cuentaPorPagarId())
                || p.getMonto().compareTo(req.monto()) != 0
                || !Objects.equals(p.getMetodoPago(), metodo)
                || !Objects.equals(p.getReferencia(), ref)) {
            throw new BusinessException("La idempotencyKey ya fue usada con otro pago a proveedor");
        }
        return toResponse(p);
    }

    private PagoProveedorResponse toResponse(PagoProveedor p) {
        return new PagoProveedorResponse(
                p.getId(), p.getCuentaPorPagarId(), p.getUsuarioId(),
                p.getMonto(), p.getMetodoPago(), p.getReferencia(),
                p.getFechaPago() != null ? p.getFechaPago().atOffset(ZoneOffset.UTC) : null
        );
    }
}
