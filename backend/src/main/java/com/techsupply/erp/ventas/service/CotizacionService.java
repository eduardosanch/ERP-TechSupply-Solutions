package com.techsupply.erp.ventas.service;

import com.techsupply.erp.maestra.domain.Cliente;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.ClienteRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import com.techsupply.erp.ventas.api.dto.*;
import com.techsupply.erp.ventas.domain.Cotizacion;
import com.techsupply.erp.ventas.domain.DetalleCotizacion;
import com.techsupply.erp.ventas.repository.CotizacionRepository;
import com.techsupply.erp.ventas.repository.DetalleCotizacionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class CotizacionService {

    private final CotizacionRepository cotizacionRepo;
    private final DetalleCotizacionRepository detalleRepo;
    private final ClienteRepository clienteRepo;
    private final ProductoRepository productoRepo;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public CotizacionService(CotizacionRepository cotizacionRepo,
                             DetalleCotizacionRepository detalleRepo,
                             ClienteRepository clienteRepo,
                             ProductoRepository productoRepo,
                             AuthPort authPort,
                             CrudSupport crudSupport,
                             AuditLoggerPort auditLogger) {
        this.cotizacionRepo = cotizacionRepo;
        this.detalleRepo = detalleRepo;
        this.clienteRepo = clienteRepo;
        this.productoRepo = productoRepo;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<CotizacionResponse> listar(int page, int size, UUID clienteId, String estado) {
        authPort.requirePermission("VENTAS:COTIZACION:READ");
        Specification<Cotizacion> spec = Specification.where((root, q, cb) -> cb.conjunction());
        UUID userClienteId = authPort.getCurrentUser().clienteId();
        if (!authPort.hasGlobalSedeAccess() && userClienteId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("clienteId"), userClienteId));
        } else if (clienteId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("clienteId"), clienteId));
        }
        if (estado != null && !estado.isBlank()) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estado"), estado.trim()));
        }
        return crudSupport.listarPaginado(cotizacionRepo, spec, page, size, Sort.by("fecha").descending(), this::toResponse);
    }

    @Transactional
    public CotizacionResponse crear(CotizacionRequest req, String ip) {
        authPort.requirePermission("VENTAS:COTIZACION:CREATE");
        authPort.requireClienteAccess(req.clienteId());

        Cliente cliente = clienteRepo.findById(req.clienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + req.clienteId()));
        if (!cliente.isActivo()) {
            throw new BusinessException("El cliente está inactivo");
        }
        if (req.vigencia().isBefore(LocalDate.now())) {
            throw new BusinessException("La vigencia de la cotización no puede ser pasada");
        }

        Set<UUID> vistos = new HashSet<>();
        List<DetalleCotizacion> detalles = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (DetalleCotizacionRequest d : req.detalles()) {
            if (!vistos.add(d.productoId())) {
                throw new BusinessException("Producto duplicado en cotización: " + d.productoId());
            }
            Producto prod = productoRepo.findById(d.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + d.productoId()));
            if (!prod.isActivo()) {
                throw new BusinessException("El producto está inactivo: " + prod.getSku());
            }
            BigDecimal desc = d.descuento() != null ? d.descuento() : BigDecimal.ZERO;
            BigDecimal linea = prod.getPrecioVenta().multiply(BigDecimal.valueOf(d.cantidad())).subtract(desc);
            if (linea.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("El descuento excede el importe de la línea para " + prod.getSku());
            }
            total = total.add(linea);

            DetalleCotizacion det = new DetalleCotizacion();
            det.setProductoId(prod.getId());
            det.setCantidad(d.cantidad());
            det.setPrecioUnitario(prod.getPrecioVenta());
            det.setDescuento(desc);
            detalles.add(det);
        }

        Cotizacion cot = new Cotizacion();
        cot.setFolio(generarFolio());
        cot.setClienteId(cliente.getId());
        cot.setVendedorId(authPort.getCurrentUser().id());
        cot.setVigencia(req.vigencia());
        cot.setTotal(total);
        cot.setEstado("VIGENTE");

        Cotizacion saved = cotizacionRepo.save(cot);
        for (DetalleCotizacion det : detalles) {
            det.setCotizacionId(saved.getId());
            detalleRepo.save(det);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "COTIZACION",
                saved.getId(),
                "CREATE",
                null,
                Map.of("folio", saved.getFolio(), "clienteId", saved.getClienteId(), "total", saved.getTotal()),
                ip
        );
        return toResponse(saved);
    }

    @Transactional
    public CotizacionResponse cancelar(UUID id, String ip) {
        authPort.requirePermission("VENTAS:COTIZACION:DELETE");
        Cotizacion cot = cotizacionRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cotización no encontrada: " + id));
        authPort.requireClienteAccess(cot.getClienteId());
        if (!"VIGENTE".equals(cot.getEstado())) {
            throw new BusinessException("Solo se pueden cancelar cotizaciones vigentes");
        }
        String anterior = cot.getEstado();
        cot.setEstado("CANCELADA");
        Cotizacion saved = cotizacionRepo.save(cot);

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "COTIZACION",
                saved.getId(),
                "CANCEL",
                Map.of("estado", anterior),
                Map.of("estado", saved.getEstado()),
                ip
        );
        return toResponse(saved);
    }

    private String generarFolio() {
        String prefix = "COT-" + Year.now().getValue() + "-";
        String folio;
        do {
            folio = prefix + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (cotizacionRepo.existsByFolio(folio));
        return folio;
    }

    private CotizacionResponse toResponse(Cotizacion c) {
        List<DetalleCotizacionResponse> dets = detalleRepo.findByCotizacionId(c.getId()).stream()
                .map(d -> new DetalleCotizacionResponse(
                        d.getId(), d.getProductoId(), d.getCantidad(), d.getPrecioUnitario(), d.getDescuento()
                ))
                .toList();
        return new CotizacionResponse(
                c.getId(),
                c.getFolio(),
                c.getClienteId(),
                c.getVendedorId(),
                c.getFecha() != null ? c.getFecha().atOffset(ZoneOffset.UTC) : null,
                c.getVigencia(),
                c.getTotal(),
                c.getEstado(),
                dets
        );
    }
}
