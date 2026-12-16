package com.techsupply.erp.reportes.service;

import com.techsupply.erp.contabilidad.domain.AsientoContable;
import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.domain.DetalleAsiento;
import com.techsupply.erp.contabilidad.domain.PagoProveedor;
import com.techsupply.erp.contabilidad.domain.PeriodoContable;
import com.techsupply.erp.contabilidad.repository.*;
import com.techsupply.erp.reportes.api.dto.*;
import com.techsupply.erp.rrhh.domain.Nomina;
import com.techsupply.erp.rrhh.domain.PagoNomina;
import com.techsupply.erp.rrhh.repository.NominaRepository;
import com.techsupply.erp.rrhh.repository.PagoNominaRepository;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.ventas.domain.Factura;
import com.techsupply.erp.ventas.domain.PagoCliente;
import com.techsupply.erp.ventas.repository.FacturaRepository;
import com.techsupply.erp.ventas.repository.PagoClienteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

@Service
public class ReporteFinancieroService {

    private final CuentaContableRepository cuentaRepo;
    private final AsientoContableRepository asientoRepo;
    private final DetalleAsientoRepository detalleRepo;
    private final PeriodoContableRepository periodoRepo;
    private final PagoClienteRepository pagoClienteRepo;
    private final PagoProveedorRepository pagoProveedorRepo;
    private final PagoNominaRepository pagoNominaRepo;
    private final FacturaRepository facturaRepo;
    private final NominaRepository nominaRepo;
    private final AuthPort authPort;

    public ReporteFinancieroService(CuentaContableRepository cuentaRepo,
                                    AsientoContableRepository asientoRepo,
                                    DetalleAsientoRepository detalleRepo,
                                    PeriodoContableRepository periodoRepo,
                                    PagoClienteRepository pagoClienteRepo,
                                    PagoProveedorRepository pagoProveedorRepo,
                                    PagoNominaRepository pagoNominaRepo,
                                    FacturaRepository facturaRepo,
                                    NominaRepository nominaRepo,
                                    AuthPort authPort) {
        this.cuentaRepo = cuentaRepo;
        this.asientoRepo = asientoRepo;
        this.detalleRepo = detalleRepo;
        this.periodoRepo = periodoRepo;
        this.pagoClienteRepo = pagoClienteRepo;
        this.pagoProveedorRepo = pagoProveedorRepo;
        this.pagoNominaRepo = pagoNominaRepo;
        this.facturaRepo = facturaRepo;
        this.nominaRepo = nominaRepo;
        this.authPort = authPort;
    }

    @Transactional(readOnly = true)
    public List<LibroMayorCuentaResponse> libroMayor(UUID cuentaId, UUID periodoId) {
        authPort.requirePermission("REPORTES:FINANCIERO:READ");
        requireAccesoCorporativo();

        List<CuentaContable> cuentas = cuentaId != null
                ? List.of(cuentaRepo.findById(cuentaId)
                        .orElseThrow(() -> new ResourceNotFoundException("Cuenta contable no encontrada: " + cuentaId)))
                : cuentaRepo.findAllByOrderByCodigoAsc();

        Map<UUID, BigDecimal> saldosIniciales = periodoId != null
                ? calcularSaldosAnterioresAlPeriodo(periodoId)
                : Map.of();

        List<AsientoContable> asientos = cargarAsientosDelPeriodo(periodoId);
        Map<UUID, AsientoContable> asientoMap = new LinkedHashMap<>();
        for (AsientoContable a : asientos) {
            asientoMap.put(a.getId(), a);
        }

        List<DetalleAsiento> detalles = asientos.isEmpty()
                ? List.of()
                : detalleRepo.findByAsientoIdIn(new ArrayList<>(asientoMap.keySet()));

        Map<UUID, List<DetalleAsiento>> porCuenta = new HashMap<>();
        for (DetalleAsiento d : detalles) {
            porCuenta.computeIfAbsent(d.getCuentaId(), k -> new ArrayList<>()).add(d);
        }

        List<LibroMayorCuentaResponse> res = new ArrayList<>();
        for (CuentaContable c : cuentas) {
            List<DetalleAsiento> lista = new ArrayList<>(porCuenta.getOrDefault(c.getId(), List.of()));
            lista.sort(Comparator.comparing(d -> {
                AsientoContable a = asientoMap.get(d.getAsientoId());
                return a != null && a.getFecha() != null ? a.getFecha() : Instant.EPOCH;
            }));

            BigDecimal saldoInicial = saldosIniciales.getOrDefault(c.getId(), BigDecimal.ZERO);
            BigDecimal totalDebe = BigDecimal.ZERO;
            BigDecimal totalHaber = BigDecimal.ZERO;
            BigDecimal saldoAcum = saldoInicial;
            List<LibroMayorMovimiento> movs = new ArrayList<>();

            for (DetalleAsiento d : lista) {
                AsientoContable a = asientoMap.get(d.getAsientoId());
                totalDebe = totalDebe.add(d.getDebe());
                totalHaber = totalHaber.add(d.getHaber());
                BigDecimal delta = "DEUDORA".equals(c.getNaturaleza())
                        ? d.getDebe().subtract(d.getHaber())
                        : d.getHaber().subtract(d.getDebe());
                saldoAcum = saldoAcum.add(delta);
                movs.add(new LibroMayorMovimiento(
                        d.getAsientoId(),
                        a != null ? a.getNumeroPoliza() : "-",
                        a != null && a.getFecha() != null ? a.getFecha().atOffset(ZoneOffset.UTC) : null,
                        a != null ? a.getConcepto() : d.getDescripcion(),
                        d.getDebe(),
                        d.getHaber(),
                        saldoAcum
                ));
            }
            if (!movs.isEmpty() || saldoInicial.compareTo(BigDecimal.ZERO) != 0 || cuentaId != null) {
                res.add(new LibroMayorCuentaResponse(
                        c.getId(), c.getCodigo(), c.getNombre(), c.getTipo(), c.getNaturaleza(),
                        saldoInicial, totalDebe, totalHaber, saldoAcum, movs
                ));
            }
        }
        return res;
    }

    @Transactional(readOnly = true)
    public BalanceGeneralResponse balanceGeneral(UUID periodoId) {
        authPort.requirePermission("REPORTES:FINANCIERO:READ");
        requireAccesoCorporativo();

        // El Balance General siempre refleja saldos acumulados al cierre del periodo seleccionado.
        Map<UUID, BigDecimal> saldos = calcularSaldosAcumuladosHastaPeriodo(periodoId);
        List<CuentaContable> cuentas = cuentaRepo.findAllByOrderByCodigoAsc();

        List<CuentaSaldoItem> activos = new ArrayList<>();
        List<CuentaSaldoItem> pasivos = new ArrayList<>();
        List<CuentaSaldoItem> capital = new ArrayList<>();
        BigDecimal totalActivos = BigDecimal.ZERO;
        BigDecimal totalPasivos = BigDecimal.ZERO;
        BigDecimal totalCapitalBase = BigDecimal.ZERO;
        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalEgresos = BigDecimal.ZERO;

        for (CuentaContable c : cuentas) {
            BigDecimal saldo = saldos.getOrDefault(c.getId(), BigDecimal.ZERO);
            switch (c.getTipo()) {
                case "ACTIVO" -> {
                    if (saldo.compareTo(BigDecimal.ZERO) != 0) {
                        activos.add(new CuentaSaldoItem(c.getCodigo(), c.getNombre(), saldo));
                    }
                    totalActivos = totalActivos.add(saldo);
                }
                case "PASIVO" -> {
                    if (saldo.compareTo(BigDecimal.ZERO) != 0) {
                        pasivos.add(new CuentaSaldoItem(c.getCodigo(), c.getNombre(), saldo));
                    }
                    totalPasivos = totalPasivos.add(saldo);
                }
                case "CAPITAL" -> {
                    if (saldo.compareTo(BigDecimal.ZERO) != 0) {
                        capital.add(new CuentaSaldoItem(c.getCodigo(), c.getNombre(), saldo));
                    }
                    totalCapitalBase = totalCapitalBase.add(saldo);
                }
                case "INGRESO" -> totalIngresos = totalIngresos.add(saldo);
                case "EGRESO" -> totalEgresos = totalEgresos.add(saldo);
                default -> { }
            }
        }

        BigDecimal utilidadPeriodo = totalIngresos.subtract(totalEgresos);
        BigDecimal totalCapital = totalCapitalBase.add(utilidadPeriodo);
        boolean cuadrado = totalActivos.compareTo(totalPasivos.add(totalCapital)) == 0;

        return new BalanceGeneralResponse(
                activos, pasivos, capital, utilidadPeriodo,
                totalActivos, totalPasivos, totalCapital, cuadrado
        );
    }

    @Transactional(readOnly = true)
    public EstadoResultadosResponse estadoResultados(UUID periodoId) {
        authPort.requirePermission("REPORTES:FINANCIERO:READ");
        requireAccesoCorporativo();

        Map<UUID, BigDecimal> saldos = calcularSaldosDeAsientos(cargarAsientosDelPeriodo(periodoId));
        List<CuentaContable> cuentas = cuentaRepo.findAllByOrderByCodigoAsc();

        List<CuentaSaldoItem> ingresos = new ArrayList<>();
        List<CuentaSaldoItem> egresos = new ArrayList<>();
        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalEgresos = BigDecimal.ZERO;

        for (CuentaContable c : cuentas) {
            BigDecimal saldo = saldos.getOrDefault(c.getId(), BigDecimal.ZERO);
            if ("INGRESO".equals(c.getTipo())) {
                if (saldo.compareTo(BigDecimal.ZERO) != 0) {
                    ingresos.add(new CuentaSaldoItem(c.getCodigo(), c.getNombre(), saldo));
                }
                totalIngresos = totalIngresos.add(saldo);
            } else if ("EGRESO".equals(c.getTipo())) {
                if (saldo.compareTo(BigDecimal.ZERO) != 0) {
                    egresos.add(new CuentaSaldoItem(c.getCodigo(), c.getNombre(), saldo));
                }
                totalEgresos = totalEgresos.add(saldo);
            }
        }

        return new EstadoResultadosResponse(
                ingresos, egresos, totalIngresos, totalEgresos, totalIngresos.subtract(totalEgresos)
        );
    }

    @Transactional(readOnly = true)
    public ConciliacionBancariaResponse conciliacionBancaria(UUID periodoId, BigDecimal saldoEstadoCuentaExterno) {
        authPort.requirePermission("REPORTES:FINANCIERO:READ");
        requireAccesoCorporativo();

        Map<UUID, BigDecimal> saldos = calcularSaldosAcumuladosHastaPeriodo(periodoId);
        BigDecimal saldoBancos = cuentaRepo.findByCodigo("1101")
                .map(c -> saldos.getOrDefault(c.getId(), BigDecimal.ZERO))
                .orElse(BigDecimal.ZERO);

        PeriodoContable periodo = periodoId != null
                ? periodoRepo.findById(periodoId).orElse(null)
                : null;

        BigDecimal cobros = pagoClienteRepo.findAll().stream()
                .filter(p -> coincideHastaPeriodo(p.getFechaPago(), periodo))
                .map(PagoCliente::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pagosProv = pagoProveedorRepo.findAll().stream()
                .filter(p -> coincideHastaPeriodo(p.getFechaPago(), periodo))
                .map(PagoProveedor::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pagosNom = pagoNominaRepo.findAll().stream()
                .filter(p -> coincideHastaPeriodo(p.getFechaPago(), periodo))
                .map(PagoNomina::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal flujoNeto = cobros.subtract(pagosProv).subtract(pagosNom);
        BigDecimal diferenciaInterna = saldoBancos.subtract(flujoNeto);
        BigDecimal diferenciaExterna = saldoEstadoCuentaExterno != null
                ? saldoBancos.subtract(saldoEstadoCuentaExterno)
                : null;
        boolean conciliado = diferenciaInterna.compareTo(BigDecimal.ZERO) == 0
                && (diferenciaExterna == null || diferenciaExterna.compareTo(BigDecimal.ZERO) == 0);

        String tipo = saldoEstadoCuentaExterno != null
                ? "CONCILIACION_EXTERNA_E_INTERNA"
                : "CONCILIACION_INTERNA_SIMPLIFICADA";

        return new ConciliacionBancariaResponse(
                tipo, saldoBancos, cobros, pagosProv, pagosNom, flujoNeto,
                saldoEstadoCuentaExterno, diferenciaInterna, diferenciaExterna, conciliado
        );
    }

    @Transactional(readOnly = true)
    public ReporteFiscalResponse reporteFiscal(Integer anio, Integer mes) {
        authPort.requirePermission("REPORTES:FISCAL:READ");
        requireAccesoCorporativo();

        BigDecimal ingresosGravados = BigDecimal.ZERO;
        BigDecimal ivaTrasladado = BigDecimal.ZERO;

        for (Factura f : facturaRepo.findAll()) {
            if (coincideAnioMes(f.getFechaEmision(), anio, mes)) {
                ingresosGravados = ingresosGravados.add(f.getSubtotal());
                ivaTrasladado = ivaTrasladado.add(f.getIva());
            }
        }

        BigDecimal retencionesNomina = BigDecimal.ZERO;
        for (Nomina n : nominaRepo.findAll()) {
            if (("CONFIRMADA".equals(n.getEstado()) || "PAGADA".equals(n.getEstado()))
                    && (anio == null || n.getPeriodoFin().getYear() == anio)
                    && (mes == null || n.getPeriodoFin().getMonthValue() == mes)) {
                retencionesNomina = retencionesNomina.add(n.getTotalDeducciones());
            }
        }

        return new ReporteFiscalResponse(
                anio, mes, ingresosGravados, ivaTrasladado, retencionesNomina,
                ivaTrasladado.add(retencionesNomina)
        );
    }

    private void requireAccesoCorporativo() {
        if (!authPort.hasGlobalSedeAccess()) {
            throw new BusinessException("Acceso restringido: los reportes financieros requieren alcance corporativo");
        }
    }

    private List<AsientoContable> cargarAsientosDelPeriodo(UUID periodoId) {
        if (periodoId != null) {
            return asientoRepo.findAll(
                    (root, q, cb) -> cb.equal(root.get("periodoId"), periodoId),
                    Sort.by("fecha").ascending()
            );
        }
        return asientoRepo.findAll(Sort.by("fecha").ascending());
    }

    private Map<UUID, BigDecimal> calcularSaldosAcumuladosHastaPeriodo(UUID periodoId) {
        if (periodoId == null) {
            return calcularSaldosDeAsientos(asientoRepo.findAll(Sort.by("fecha").ascending()));
        }
        PeriodoContable objetivo = periodoRepo.findById(periodoId)
                .orElseThrow(() -> new ResourceNotFoundException("Periodo contable no encontrado: " + periodoId));
        Set<UUID> periodoIds = new HashSet<>();
        for (PeriodoContable p : periodoRepo.findAll()) {
            if (p.getAnio() < objetivo.getAnio()
                    || (p.getAnio().equals(objetivo.getAnio()) && p.getMes() <= objetivo.getMes())) {
                periodoIds.add(p.getId());
            }
        }
        if (periodoIds.isEmpty()) {
            return Map.of();
        }
        List<AsientoContable> asientos = asientoRepo.findAll(
                (root, q, cb) -> root.get("periodoId").in(periodoIds),
                Sort.by("fecha").ascending()
        );
        return calcularSaldosDeAsientos(asientos);
    }

    private Map<UUID, BigDecimal> calcularSaldosAnterioresAlPeriodo(UUID periodoId) {
        PeriodoContable objetivo = periodoRepo.findById(periodoId)
                .orElseThrow(() -> new ResourceNotFoundException("Periodo contable no encontrado: " + periodoId));
        Set<UUID> periodoIds = new HashSet<>();
        for (PeriodoContable p : periodoRepo.findAll()) {
            if (p.getAnio() < objetivo.getAnio()
                    || (p.getAnio().equals(objetivo.getAnio()) && p.getMes() < objetivo.getMes())) {
                periodoIds.add(p.getId());
            }
        }
        if (periodoIds.isEmpty()) {
            return Map.of();
        }
        List<AsientoContable> asientos = asientoRepo.findAll(
                (root, q, cb) -> root.get("periodoId").in(periodoIds),
                Sort.by("fecha").ascending()
        );
        return calcularSaldosDeAsientos(asientos);
    }

    private Map<UUID, BigDecimal> calcularSaldosDeAsientos(List<AsientoContable> asientos) {
        List<UUID> asientoIds = asientos.stream().map(AsientoContable::getId).toList();
        List<DetalleAsiento> detalles = asientoIds.isEmpty() ? List.of() : detalleRepo.findByAsientoIdIn(asientoIds);

        Map<UUID, CuentaContable> cuentaMap = new HashMap<>();
        for (CuentaContable c : cuentaRepo.findAll()) {
            cuentaMap.put(c.getId(), c);
        }

        Map<UUID, BigDecimal> saldos = new HashMap<>();
        for (DetalleAsiento d : detalles) {
            CuentaContable c = cuentaMap.get(d.getCuentaId());
            if (c == null) {
                continue;
            }
            BigDecimal delta = "DEUDORA".equals(c.getNaturaleza())
                    ? d.getDebe().subtract(d.getHaber())
                    : d.getHaber().subtract(d.getDebe());
            saldos.merge(c.getId(), delta, BigDecimal::add);
        }
        return saldos;
    }

    private boolean coincideHastaPeriodo(Instant instant, PeriodoContable periodo) {
        if (periodo == null) {
            return true;
        }
        if (instant == null) {
            return false;
        }
        var zdt = instant.atOffset(ZoneOffset.UTC);
        return zdt.getYear() < periodo.getAnio()
                || (zdt.getYear() == periodo.getAnio() && zdt.getMonthValue() <= periodo.getMes());
    }

    private boolean coincideAnioMes(Instant instant, Integer anio, Integer mes) {
        if (anio == null && mes == null) {
            return true;
        }
        if (instant == null) {
            return false;
        }
        var zdt = instant.atOffset(ZoneOffset.UTC);
        if (anio != null && zdt.getYear() != anio) {
            return false;
        }
        return mes == null || zdt.getMonthValue() == mes;
    }
}
