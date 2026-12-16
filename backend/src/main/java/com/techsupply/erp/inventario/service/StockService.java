package com.techsupply.erp.inventario.service;

import com.techsupply.erp.compras.domain.DetalleRequisicion;
import com.techsupply.erp.compras.domain.RequisicionAutomaticaActivaId;
import com.techsupply.erp.compras.domain.RequisicionCompra;
import com.techsupply.erp.compras.repository.DetalleRequisicionRepository;
import com.techsupply.erp.compras.repository.RequisicionAutomaticaActivaRepository;
import com.techsupply.erp.compras.repository.RequisicionCompraRepository;
import com.techsupply.erp.inventario.api.dto.AlertaStockResponse;
import com.techsupply.erp.inventario.api.dto.MovimientoRequest;
import com.techsupply.erp.inventario.api.dto.MovimientoResponse;
import com.techsupply.erp.inventario.api.dto.StockResponse;
import com.techsupply.erp.inventario.domain.AlertaStock;
import com.techsupply.erp.inventario.domain.MovimientoInventario;
import com.techsupply.erp.inventario.domain.StockAlmacen;
import com.techsupply.erp.inventario.repository.AlertaStockRepository;
import com.techsupply.erp.inventario.repository.MovimientoInventarioRepository;
import com.techsupply.erp.inventario.repository.StockAlmacenRepository;
import com.techsupply.erp.maestra.domain.Almacen;
import com.techsupply.erp.maestra.domain.Departamento;
import com.techsupply.erp.maestra.domain.Producto;
import com.techsupply.erp.maestra.repository.AlmacenRepository;
import com.techsupply.erp.maestra.repository.DepartamentoRepository;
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

import java.time.Year;
import java.util.Map;
import java.util.UUID;

@Service
public class StockService {

    private final StockAlmacenRepository stockRepo;
    private final MovimientoInventarioRepository movRepo;
    private final AlertaStockRepository alertaRepo;
    private final AlmacenRepository almacenRepo;
    private final ProductoRepository productoRepo;
    private final DepartamentoRepository deptoRepo;
    private final RequisicionCompraRepository reqRepo;
    private final DetalleRequisicionRepository detReqRepo;
    private final RequisicionAutomaticaActivaRepository autoReqRepo;
    private final DocumentoOrigenService docOrigenService;
    private final AuthPort authPort;
    private final CrudSupport crudSupport;
    private final AuditLoggerPort auditLogger;

    public StockService(StockAlmacenRepository stockRepo,
                        MovimientoInventarioRepository movRepo,
                        AlertaStockRepository alertaRepo,
                        AlmacenRepository almacenRepo,
                        ProductoRepository productoRepo,
                        DepartamentoRepository deptoRepo,
                        RequisicionCompraRepository reqRepo,
                        DetalleRequisicionRepository detReqRepo,
                        RequisicionAutomaticaActivaRepository autoReqRepo,
                        DocumentoOrigenService docOrigenService,
                        AuthPort authPort,
                        CrudSupport crudSupport,
                        AuditLoggerPort auditLogger) {
        this.stockRepo = stockRepo;
        this.movRepo = movRepo;
        this.alertaRepo = alertaRepo;
        this.almacenRepo = almacenRepo;
        this.productoRepo = productoRepo;
        this.deptoRepo = deptoRepo;
        this.reqRepo = reqRepo;
        this.detReqRepo = detReqRepo;
        this.autoReqRepo = autoReqRepo;
        this.docOrigenService = docOrigenService;
        this.authPort = authPort;
        this.crudSupport = crudSupport;
        this.auditLogger = auditLogger;
    }

    @Transactional(readOnly = true)
    public PageResponse<StockResponse> listarStock(int page, int size, UUID almacenId, UUID productoId) {
        authPort.requirePermission("INVENTARIO:STOCK:READ");
        Specification<StockAlmacen> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (almacenId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("almacenId"), almacenId));
        }
        if (productoId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("productoId"), productoId));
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
        return crudSupport.listarPaginado(stockRepo, spec, page, size, Sort.by("ultimaActualizacion").descending(), this::toStockResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<MovimientoResponse> listarMovimientos(int page, int size, UUID stockAlmacenId, String tipo) {
        authPort.requirePermission("INVENTARIO:MOVIMIENTO:READ");
        Specification<MovimientoInventario> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (stockAlmacenId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("stockAlmacenId"), stockAlmacenId));
        }
        if (tipo != null && !tipo.isBlank()) {
            String t = tipo.trim().toUpperCase();
            spec = spec.and((root, q, cb) -> cb.equal(root.get("tipo"), t));
        }
        if (!authPort.hasGlobalSedeAccess()) {
            UUID sedeId = authPort.getCurrentUser().sedeId();
            if (sedeId == null) {
                spec = spec.and((root, q, cb) -> cb.disjunction());
            } else {
                spec = spec.and((root, q, cb) -> {
                    var subAlm = q.subquery(UUID.class);
                    var alm = subAlm.from(Almacen.class);
                    subAlm.select(alm.get("id")).where(cb.equal(alm.get("sedeId"), sedeId));

                    var subStock = q.subquery(UUID.class);
                    var stk = subStock.from(StockAlmacen.class);
                    subStock.select(stk.get("id")).where(stk.get("almacenId").in(subAlm));
                    return root.get("stockAlmacenId").in(subStock);
                });
            }
        }
        return crudSupport.listarPaginado(movRepo, spec, page, size, Sort.by("fechaMovimiento").descending(), this::toMovResponse);
    }

    @Transactional
    public MovimientoResponse registrarMovimiento(MovimientoRequest req, String ip) {
        authPort.requirePermission("INVENTARIO:MOVIMIENTO:CREATE");

        Almacen almacen = almacenRepo.findById(req.almacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + req.almacenId()));
        if (!almacen.isActivo()) {
            throw new BusinessException("El almacén seleccionado está inactivo");
        }
        authPort.requireSedeAccess(almacen.getSedeId());

        Producto producto = productoRepo.findById(req.productoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + req.productoId()));
        if (!producto.isActivo()) {
            throw new BusinessException("El producto está inactivo: " + producto.getSku());
        }

        if (req.cantidad() == 0) {
            throw new BusinessException("La cantidad del movimiento no puede ser cero");
        }
        if (!"AJUSTE".equals(req.tipo()) && req.cantidad() < 0) {
            throw new BusinessException("Para movimientos de tipo " + req.tipo() + " la cantidad debe ser positiva");
        }

        int delta = switch (req.tipo()) {
            case "ENTRADA" -> req.cantidad();
            case "SALIDA", "SALIDA_DEVOLUCION" -> -req.cantidad();
            case "AJUSTE" -> req.cantidad();
            default -> throw new BusinessException("Tipo de movimiento no válido: " + req.tipo());
        };

        return aplicarDeltaStock(producto, almacen, req.tipo(), delta, req.motivo().trim(), req.documentoOrigenId(), ip);
    }

    @Transactional
    public void ingresarStockPorRecepcion(UUID productoId,
                                          UUID almacenId,
                                          int cantidad,
                                          UUID recepcionId,
                                          String folioRecepcion,
                                          String ip) {
        if (cantidad <= 0) {
            return;
        }
        Almacen almacen = almacenRepo.findById(almacenId)
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + almacenId));
        Producto producto = productoRepo.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + productoId));
        UUID docOrigenId = docOrigenService.registrarOEncontrar("RECEPCION_COMPRA", recepcionId, folioRecepcion);
        aplicarDeltaStock(producto, almacen, "ENTRADA", cantidad, "Entrada por recepción " + folioRecepcion, docOrigenId, ip);
    }

    private MovimientoResponse aplicarDeltaStock(Producto producto,
                                                 Almacen almacen,
                                                 String tipo,
                                                 int delta,
                                                 String motivo,
                                                 UUID documentoOrigenId,
                                                 String ip) {
        StockAlmacen stock = stockRepo.findByProductoIdAndAlmacenIdForUpdate(producto.getId(), almacen.getId())
                .orElseGet(() -> {
                    if (delta < 0) {
                        throw new BusinessException("Stock insuficiente: no existe inventario en el almacén para " + producto.getSku());
                    }
                    stockRepo.asegurarFilaStock(producto.getId(), almacen.getId());
                    return stockRepo.findByProductoIdAndAlmacenIdForUpdate(producto.getId(), almacen.getId())
                            .orElseThrow(() -> new IllegalStateException("No se pudo inicializar el stock del almacén"));
                });

        int nuevoFisico = stock.getCantidadFisica() + delta;
        if (nuevoFisico < 0) {
            throw new BusinessException("Stock insuficiente para realizar la operación (físico resultante < 0)");
        }
        if (nuevoFisico < stock.getCantidadReservada()) {
            throw new BusinessException("El stock físico resultante no puede ser menor a la cantidad reservada (" + stock.getCantidadReservada() + ")");
        }

        stock.setCantidadFisica(nuevoFisico);
        StockAlmacen savedStock = stockRepo.save(stock);

        MovimientoInventario mov = new MovimientoInventario();
        mov.setStockAlmacenId(savedStock.getId());
        mov.setTipo(tipo);
        mov.setCantidad(delta);
        mov.setMotivo(motivo);
        mov.setDocumentoOrigenId(documentoOrigenId);
        mov.setUsuarioId(authPort.getCurrentUser().id());
        MovimientoInventario savedMov = movRepo.save(mov);

        int disponible = savedStock.getCantidadFisica() - savedStock.getCantidadReservada();
        if (producto.getStockMinimo() != null && disponible <= producto.getStockMinimo()) {
            boolean yaExisteAlerta = alertaRepo.existsByProductoIdAndAlmacenIdAndTipoAlertaAndAtendidaFalse(
                    producto.getId(), almacen.getId(), "STOCK_BAJO"
            );
            if (!yaExisteAlerta) {
                AlertaStock alerta = new AlertaStock();
                alerta.setProductoId(producto.getId());
                alerta.setAlmacenId(almacen.getId());
                alerta.setTipoAlerta("STOCK_BAJO");
                alerta.setAtendida(false);
                alertaRepo.save(alerta);
            }
            generarRequisicionAutomaticaSiNoExiste(producto, almacen, disponible, ip);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "MOVIMIENTO_INVENTARIO",
                savedMov.getId(),
                "CREATE",
                null,
                Map.of("tipo", tipo, "cantidad", delta, "productoId", producto.getId(), "almacenId", almacen.getId()),
                ip
        );
        return toMovResponse(savedMov);
    }

    @Transactional
    public void despacharReserva(UUID productoId, UUID almacenId, int cantidad, UUID documentoOrigenId, String motivo, String ip) {
        if (cantidad <= 0) {
            throw new BusinessException("La cantidad a despachar debe ser mayor a cero");
        }
        Almacen almacen = almacenRepo.findById(almacenId)
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + almacenId));
        Producto producto = productoRepo.findById(productoId)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + productoId));
        StockAlmacen stk = stockRepo.findByProductoIdAndAlmacenIdForUpdate(productoId, almacenId)
                .orElseThrow(() -> new BusinessException("Stock no encontrado para " + producto.getSku()));
        if (stk.getCantidadReservada() < cantidad || stk.getCantidadFisica() < cantidad) {
            throw new BusinessException("Inconsistencia de stock/reserva para " + producto.getSku());
        }
        stk.despachar(cantidad);
        stockRepo.save(stk);

        MovimientoInventario mov = new MovimientoInventario();
        mov.setStockAlmacenId(stk.getId());
        mov.setTipo("SALIDA");
        mov.setCantidad(-cantidad);
        mov.setMotivo(motivo);
        mov.setDocumentoOrigenId(documentoOrigenId);
        mov.setUsuarioId(authPort.getCurrentUser().id());
        MovimientoInventario savedMov = movRepo.save(mov);

        int disponible = stk.getCantidadFisica() - stk.getCantidadReservada();
        if (producto.getStockMinimo() != null && disponible <= producto.getStockMinimo()) {
            boolean yaExisteAlerta = alertaRepo.existsByProductoIdAndAlmacenIdAndTipoAlertaAndAtendidaFalse(
                    producto.getId(), almacen.getId(), "STOCK_BAJO"
            );
            if (!yaExisteAlerta) {
                AlertaStock alerta = new AlertaStock();
                alerta.setProductoId(producto.getId());
                alerta.setAlmacenId(almacen.getId());
                alerta.setTipoAlerta("STOCK_BAJO");
                alerta.setAtendida(false);
                alertaRepo.save(alerta);
            }
            generarRequisicionAutomaticaSiNoExiste(producto, almacen, disponible, ip);
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "MOVIMIENTO_INVENTARIO",
                savedMov.getId(),
                "CREATE",
                null,
                Map.of("tipo", "SALIDA", "cantidad", -cantidad, "productoId", producto.getId(), "almacenId", almacen.getId()),
                ip
        );
    }

    private void generarRequisicionAutomaticaSiNoExiste(Producto producto, Almacen almacen, int disponible, String ip) {
        if (autoReqRepo.existsById(new RequisicionAutomaticaActivaId(producto.getId(), almacen.getId()))) {
            return;
        }
        var activos = deptoRepo.findBySedeId(almacen.getSedeId()).stream()
                .filter(Departamento::isActivo)
                .toList();
        var deptoOpt = activos.stream()
                .filter(d -> {
                    String n = d.getNombre() == null ? "" : d.getNombre().toLowerCase();
                    return n.contains("compra") || n.contains("almac") || n.contains("abast") || n.contains("invent");
                })
                .findFirst()
                .or(() -> activos.stream().findFirst());
        if (deptoOpt.isEmpty()) {
            return;
        }

        int cantidadSugerida = Math.max(1, (producto.getStockMinimo() * 2) - disponible);
        RequisicionCompra rq = new RequisicionCompra();
        rq.setFolio("REQ-" + Year.now().getValue() + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
        rq.setDepartamentoId(deptoOpt.get().getId());
        rq.setSolicitanteId(authPort.getCurrentUser().id());
        rq.setAlmacenId(almacen.getId());
        rq.setOrigen("AUTOMATICA");
        rq.setEstado("PENDIENTE");
        rq.setJustificacion("Reposición automática por stock bajo (" + disponible + " <= " + producto.getStockMinimo() + ")");
        RequisicionCompra savedRq = reqRepo.save(rq);

        DetalleRequisicion det = new DetalleRequisicion();
        det.setRequisicionId(savedRq.getId());
        det.setProductoId(producto.getId());
        det.setCantidadSolicitada(cantidadSugerida);
        detReqRepo.save(det);

        if (autoReqRepo.insertIfAbsent(producto.getId(), almacen.getId(), savedRq.getId()) == 0) {
            detReqRepo.delete(det);
            reqRepo.delete(savedRq);
            return;
        }

        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "REQUISICION_COMPRA",
                savedRq.getId(),
                "AUTO_CREATE",
                null,
                Map.of("folio", savedRq.getFolio(), "productoId", producto.getId(), "almacenId", almacen.getId()),
                ip
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<AlertaStockResponse> listarAlertas(int page, int size, Boolean atendida) {
        authPort.requirePermission("INVENTARIO:ALERTA:READ");
        Specification<AlertaStock> spec = Specification.where((root, q, cb) -> cb.conjunction());
        if (atendida != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("atendida"), atendida));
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
        return crudSupport.listarPaginado(alertaRepo, spec, page, size, Sort.by("fechaGeneracion").descending(), this::toAlertaResponse);
    }

    @Transactional
    public AlertaStockResponse atenderAlerta(UUID id, String ip) {
        authPort.requirePermission("INVENTARIO:ALERTA:UPDATE");
        AlertaStock alerta = alertaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alerta de stock no encontrada: " + id));
        Almacen alm = almacenRepo.findById(alerta.getAlmacenId())
                .orElseThrow(() -> new ResourceNotFoundException("Almacén no encontrado: " + alerta.getAlmacenId()));
        authPort.requireSedeAccess(alm.getSedeId());
        if (alerta.isAtendida()) {
            return toAlertaResponse(alerta);
        }
        alerta.setAtendida(true);
        AlertaStock saved = alertaRepo.save(alerta);
        auditLogger.registrar(
                authPort.getCurrentUser().id(),
                "ALERTA_STOCK",
                saved.getId(),
                "UPDATE",
                Map.of("atendida", false),
                Map.of("atendida", true),
                ip
        );
        return toAlertaResponse(saved);
    }

    private StockResponse toStockResponse(StockAlmacen s) {
        int disp = s.getCantidadFisica() - s.getCantidadReservada();
        return new StockResponse(
                s.getId(), s.getProductoId(), s.getAlmacenId(),
                s.getCantidadFisica(), s.getCantidadReservada(), disp, s.getUltimaActualizacion()
        );
    }

    private MovimientoResponse toMovResponse(MovimientoInventario m) {
        return new MovimientoResponse(
                m.getId(), m.getStockAlmacenId(), m.getTipo(), m.getCantidad(),
                m.getMotivo(), m.getDocumentoOrigenId(), m.getUsuarioId(), m.getFechaMovimiento()
        );
    }

    private AlertaStockResponse toAlertaResponse(AlertaStock a) {
        return new AlertaStockResponse(
                a.getId(), a.getProductoId(), a.getAlmacenId(),
                a.getTipoAlerta(), a.getFechaGeneracion(), a.isAtendida()
        );
    }
}
