package com.techsupply.erp.inventario.service;

import com.techsupply.erp.inventario.api.dto.*;
import com.techsupply.erp.inventario.domain.ClasificacionAbc;
import com.techsupply.erp.inventario.domain.ConteoCiclico;
import com.techsupply.erp.inventario.domain.DetalleConteo;
import com.techsupply.erp.inventario.domain.MovimientoInventario;
import com.techsupply.erp.inventario.domain.StockAlmacen;
import com.techsupply.erp.inventario.repository.ClasificacionAbcRepository;
import com.techsupply.erp.inventario.repository.ConteoCiclicoRepository;
import com.techsupply.erp.inventario.repository.DetalleConteoRepository;
import com.techsupply.erp.inventario.repository.MovimientoInventarioRepository;
import com.techsupply.erp.inventario.repository.StockAlmacenRepository;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.ProductoRepository;
import com.techsupply.erp.shared.audit.AuditLoggerPort;
import com.techsupply.erp.shared.crud.CrudSupport;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.web.PageResponse;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ConteoAbcService {

    private final ConteoCiclicoRepository conteoRepo;
    private final DetalleConteoRepository detalleConteoRepo;
    private final ClasificacionAbcRepository abcRepo;
    private final StockAlmacenRepository stockRepo;
    private final MovimientoInventarioRepository movRepo;
    private final AlmacenRepository almacenRepo;
    private final ProductoRepository productoRepo;
    private final StockService stockService;
    private final DocumentoOrigenService docOrigenService;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public ConteoAbcService(ConteoCiclicoRepository conteoRepo,
                            DetalleConteoRepository detalleConteoRepo,
                            ClasificacionAbcRepository abcRepo,
                            StockAlmacenRepository stockRepo,
                            MovimientoInventarioRepository movRepo,
                            AlmacenRepository almacenRepo,
                            ProductoRepository productoRepo,
                            StockService stockService,
                            DocumentoOrigenService docOrigenService,
                            AuthPort authPort,
                            CrudSupport crudSupport,
                            AuditLoggerPort auditLogger) {
        this.conteoRepo = conteoRepo;
        this.detalleConteoRepo = detalleConteoRepo;
        this.abcRepo = abcRepo;
        this.stockRepo = stockRepo;
        this.movRepo = movRepo;
        this.almacenRepo = almacenRepo;
        this.productoRepo = productoRepo;
        this.stockService = stockService;
        this.docOrigenService = docOrigenService;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<ConteoResponse> listarConteos(int page, int size, UUID almacenId, String estado) {
        authPort.requirePermission("INVENTARIO:CONTEO:READ");
        Specification<ConteoCiclico> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (almacenId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("almacenId"), almacenId));
        }
        if (estado != null && !estado.isBlank()) {
            String est = estado.trim().toUpperCase();
            spec = spec.and((root, q, cb) -> cb.equal(root.get("estado"), est));
        }
        if (!authPort.hasGlobalSedeAccess()) {
            UUID sedeId = authPort.getCurrentUser().sedeId();
            if (sedeId == null) {
                spec = spec.and((root, q, cb) -> cb.disjunction());
            } else {
                spec = spec.and((root, q, cb) -> {
                    var sub = q.subquery(UUID.class);
                    var alm = sub.from(Almacen.class);
                    sub.select(alm.get("id")).where(cb.equal(alm.get("sedeId"), sedeId));
                    return root.get("almacenId").in(sub);
                });
            }
        }
        return crudSupport.listarPaginado(conteoRepo, spec, page, size, Sort.by("creadoEn").descending(), this::toConteoResponse);
    }

    @Transactional
    public ConteoResponse crearConteo(ConteoRequest req, String ip) {
        authPort.requirePermission("INVENTARIO:CONTEO:CREATE");

        Almacen almacen = almacenRepo.findById(req.almacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + req.almacenId()));
        if (!almacen.isActivo()) {
            throw new BusinessException("El almacén seleccionado está inactivo");
        }
        authPort.requireSedeAccess(almacen.getSedeId());

        Set<UUID> vistos = new HashSet<>();
        boolean cuadrado = true;
        List<DetalleConteo> detallesPorGuardar = new ArrayList<>();

        for (DetalleConteoRequest d : req.detalles()) {
            if (!vistos.add(d.productoId())) {
                throw new BusinessException("Producto duplicado en el conteo: " + d.productoId());
            }
            Producto p = productoRepo.findById(d.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + d.productoId()));
            if (!p.isActivo()) {
                throw new BusinessException("El producto está inactivo: " + p.getSku());
            }
            int teorico = stockRepo.findByProductoIdAndAlmacenId(p.getId(), almacen.getId())
                    .map(StockAlmacen::getCantidadFisica)
                    .orElse(0);
            int diff = d.stockFisico() - teorico;
            if (diff != 0) {
                cuadrado = false;
            }
            DetalleConteo det = new DetalleConteo();
            det.setProductoId(p.getId());
            det.setStockTeorico(teorico);
            det.setStockFisico(d.stockFisico());
            det.setDiferencia(diff);
            detallesPorGuardar.add(det);
        }

        ConteoCiclico conteo = new ConteoCiclico();
        conteo.setAlmacenId(almacen.getId());
        conteo.setUsuarioId(authPort.getCurrentUser().id());
        conteo.setFechaProgramada(req.fechaProgramada());
        conteo.setEstado(cuadrado ? "CUADRADO" : "EN_PROCESO");
        ConteoCiclico saved = conteoRepo.save(conteo);

        for (DetalleConteo det : detallesPorGuardar) {
            det.setConteoId(saved.getId());
            detalleConteoRepo.save(det);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "CONTEO_CICLICO",
                saved.getId(),
                "CREATE",
                null,
                Map.of("almacenId", saved.getAlmacenId(), "estado", saved.getEstado()),
                ip
        );
        return toConteoResponse(saved);
    }

    @Transactional
    public ConteoResponse aplicarAjusteConteo(UUID conteoId, String ip) {
        authPort.requirePermission("INVENTARIO:CONTEO:UPDATE");
        ConteoCiclico conteo = conteoRepo.findByIdForUpdate(conteoId)
                .orElseThrow(() -> new ResourceNotFoundException("Conteo cíclico no encontrado: " + conteoId));
        Almacen almacen = almacenRepo.findById(conteo.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + conteo.getAlmacenId()));
        authPort.requireSedeAccess(almacen.getSedeId());

        if (!"EN_PROCESO".equals(conteo.getEstado())) {
            throw new BusinessException("Solo se pueden ajustar conteos en estado EN_PROCESO");
        }

        List<DetalleConteo> detalles = detalleConteoRepo.findByConteoId(conteo.getId()).stream()
                .sorted(Comparator.comparing(DetalleConteo::getProductoId))
                .toList();

        UUID docOrigenId = docOrigenService.registrarOEncontrar("AJUSTE_INVENTARIO", conteo.getId(), "CNT-" + conteo.getId().toString().substring(0, 8).toUpperCase());

        for (DetalleConteo det : detalles) {
            if (det.getDiferencia() != 0) {
                int stockActual = stockRepo.findByProductoIdAndAlmacenIdForUpdate(det.getProductoId(), conteo.getAlmacenId())
                        .map(StockAlmacen::getCantidadFisica)
                        .orElse(0);
                if (!Objects.equals(stockActual, det.getStockTeorico())) {
                    throw new BusinessException("El stock teórico cambió tras el conteo para el producto " + det.getProductoId() + "; realiza un nuevo conteo");
                }
                stockService.registrarMovimiento(
                        new MovimientoRequest(
                                det.getProductoId(),
                                conteo.getAlmacenId(),
                                "AJUSTE",
                                det.getDiferencia(),
                                "Ajuste por conteo cíclico " + conteo.getId(),
                                docOrigenId
                        ),
                        ip
                );
            }
        }

        conteo.setEstado("AJUSTADO");
        ConteoCiclico saved = conteoRepo.save(conteo);
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "CONTEO_CICLICO",
                saved.getId(),
                "UPDATE",
                Map.of("estado", "EN_PROCESO"),
                Map.of("estado", "AJUSTADO"),
                ip
        );
        return toConteoResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClasificacionAbcResponse> listarClasificacionAbc(int page, int size, String categoria) {
        authPort.requirePermission("INVENTARIO:ABC:READ");
        Specification<ClasificacionAbc> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (categoria != null && !categoria.isBlank()) {
            String cat = categoria.trim().toUpperCase();
            spec = spec.and((root, q, cb) -> cb.equal(root.get("categoriaAbc"), cat));
        }
        return crudSupport.listarPaginado(abcRepo, spec, page, size, Sort.by("valorConsumoAnual").descending(), this::toAbcResponse);
    }

    @Transactional
    public List<ClasificacionAbcResponse> recalcularClasificacionAbc(String ip) {
        authPort.requirePermission("INVENTARIO:ABC:CREATE");
        if (!authPort.hasGlobalSedeAccess()) {
            throw new com.techsupply.erp.shared.exception.ForbiddenException("La clasificación ABC global requiere acceso multi-sede");
        }

        List<Producto> productos = productoRepo.findAll().stream()
                .filter(Producto::isActivo)
                .toList();
        List<StockAlmacen> stocks = stockRepo.findAll();

        Map<UUID, UUID> stockIdAProducto = new HashMap<>();
        Map<UUID, Integer> stockPorProducto = new HashMap<>();
        for (StockAlmacen s : stocks) {
            stockIdAProducto.put(s.getId(), s.getProductoId());
            stockPorProducto.merge(s.getProductoId(), s.getCantidadFisica(), Integer::sum);
        }

        Instant haceUnAnio = Instant.now().minus(365, ChronoUnit.DAYS);
        Map<UUID, Integer> salidasPorProducto = new HashMap<>();
        for (MovimientoInventario mov : movRepo.findByTipoInAndFechaMovimientoAfter(List.of("SALIDA"), haceUnAnio)) {
            UUID prodId = stockIdAProducto.get(mov.getStockAlmacenId());
            if (prodId != null) {
                salidasPorProducto.merge(prodId, Math.abs(mov.getCantidad()), Integer::sum);
            }
        }

        record ValorProducto(Producto producto, BigDecimal valorConsumo, int salidas, int stockActual) {}
        List<ValorProducto> valores = new ArrayList<>();
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (Producto p : productos) {
            int salidas = salidasPorProducto.getOrDefault(p.getId(), 0);
            int stockActual = stockPorProducto.getOrDefault(p.getId(), 0);
            BigDecimal valorConsumo = p.getPrecioCompraBase().multiply(BigDecimal.valueOf(salidas)).setScale(2, RoundingMode.HALF_UP);
            valores.add(new ValorProducto(p, valorConsumo, salidas, stockActual));
            valorTotal = valorTotal.add(valorConsumo);
        }

        valores.sort((a, b) -> b.valorConsumo().compareTo(a.valorConsumo()));

        BigDecimal acumuladoPrevio = BigDecimal.ZERO;
        List<ClasificacionAbcResponse> resultado = new ArrayList<>();

        for (ValorProducto vp : valores) {
            String cat = "C";
            if (valorTotal.compareTo(BigDecimal.ZERO) > 0 && vp.valorConsumo().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal pctPrevio = acumuladoPrevio.multiply(BigDecimal.valueOf(100)).divide(valorTotal, 2, RoundingMode.HALF_UP);
                if (pctPrevio.compareTo(BigDecimal.valueOf(80)) < 0) {
                    cat = "A";
                } else if (pctPrevio.compareTo(BigDecimal.valueOf(95)) < 0) {
                    cat = "B";
                }
            }
            acumuladoPrevio = acumuladoPrevio.add(vp.valorConsumo());

            BigDecimal rotacion = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            if (vp.salidas() > 0) {
                int baseInventario = Math.max(1, vp.stockActual());
                rotacion = BigDecimal.valueOf(vp.salidas()).divide(BigDecimal.valueOf(baseInventario), 2, RoundingMode.HALF_UP);
            }

            ClasificacionAbc abc = abcRepo.findByProductoId(vp.producto().getId()).orElseGet(ClasificacionAbc::new);
            abc.setProductoId(vp.producto().getId());
            abc.setCategoriaAbc(cat);
            abc.setValorConsumoAnual(vp.valorConsumo());
            abc.setIndiceRotacion(rotacion);
            ClasificacionAbc saved = abcRepo.save(abc);
            resultado.add(toAbcResponse(saved));
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "CLASIFICACION_ABC",
                authPort.getCurrentUser().id(),
                "RECALCULATE",
                null,
                Map.of("productosClasificados", resultado.size()),
                ip
        );
        return resultado;
    }

    private ConteoResponse toConteoResponse(ConteoCiclico c) {
        List<DetalleConteoResponse> detalles = detalleConteoRepo.findByConteoId(c.getId()).stream()
                .map(d -> new DetalleConteoResponse(
                        d.getId(), d.getProductoId(), d.getStockTeorico(), d.getStockFisico(), d.getDiferencia()
                ))
                .toList();
        return new ConteoResponse(
                c.getId(), c.getAlmacenId(), c.getUsuarioId(), c.getFechaProgramada(),
                c.getEstado(), c.getCreadoEn(), detalles
        );
    }

    private ClasificacionAbcResponse toAbcResponse(ClasificacionAbc a) {
        return new ClasificacionAbcResponse(
                a.getId(), a.getProductoId(), a.getCategoriaAbc(),
                a.getValorConsumoAnual(), a.getIndiceRotacion(), a.getActualizadoEn()
        );
    }
}
