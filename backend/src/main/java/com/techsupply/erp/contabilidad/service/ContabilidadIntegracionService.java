package com.techsupply.erp.contabilidad.service;

import com.techsupply.erp.contabilidad.api.dto.DetalleAsientoRequest;
import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.domain.PresupuestoDepartamento;
import com.techsupply.erp.contabilidad.repository.CuentaContableRepository;
import com.techsupply.erp.contabilidad.repository.PresupuestoDepartamentoRepository;
import com.techsupply.erp.shared.document.DocumentoOrigenService;
import com.techsupply.erp.shared.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ContabilidadIntegracionService {

    private final PresupuestoDepartamentoRepository presupuestoRepo;
    private final CuentaContableRepository cuentaRepo;
    private final DocumentoOrigenService docOrigenService;
    private final AsientoContableService asientoService;

    public ContabilidadIntegracionService(PresupuestoDepartamentoRepository presupuestoRepo,
                                          CuentaContableRepository cuentaRepo,
                                          DocumentoOrigenService docOrigenService,
                                          AsientoContableService asientoService) {
        this.presupuestoRepo = presupuestoRepo;
        this.cuentaRepo = cuentaRepo;
        this.docOrigenService = docOrigenService;
        this.asientoService = asientoService;
    }

    @Transactional
    public void comprometerPresupuesto(UUID departamentoId, BigDecimal monto, YearMonth periodo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        PresupuestoDepartamento p = lockPresupuesto(departamentoId, periodo);
        BigDecimal disponible = calcularDisponible(p);
        if (disponible.compareTo(monto) < 0) {
            throw new BusinessException("Presupuesto insuficiente en el departamento para " + periodo
                    + " (disponible: " + disponible + ", requerido: " + monto + ")");
        }
        p.setMontoComprometido(p.getMontoComprometido().add(monto));
        presupuestoRepo.save(p);
    }

    @Transactional
    public void ajustarCompromiso(UUID departamentoId, BigDecimal montoAnterior, BigDecimal montoNuevo, YearMonth periodo) {
        BigDecimal anterior = montoAnterior != null ? montoAnterior : BigDecimal.ZERO;
        BigDecimal nuevo = montoNuevo != null ? montoNuevo : BigDecimal.ZERO;
        BigDecimal diferencia = nuevo.subtract(anterior);
        if (diferencia.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        PresupuestoDepartamento p = lockPresupuesto(departamentoId, periodo);
        if (diferencia.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal disponible = calcularDisponible(p);
            if (disponible.compareTo(diferencia) < 0) {
                throw new BusinessException("Presupuesto insuficiente para cubrir el ajuste de la orden (disponible: "
                        + disponible + ", adicional requerido: " + diferencia + ")");
            }
            p.setMontoComprometido(p.getMontoComprometido().add(diferencia));
        } else {
            p.setMontoComprometido(p.getMontoComprometido().add(diferencia).max(BigDecimal.ZERO));
        }
        presupuestoRepo.save(p);
    }

    @Transactional
    public void liberarCompromiso(UUID departamentoId, BigDecimal monto, YearMonth periodo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        PresupuestoDepartamento p = lockPresupuesto(departamentoId, periodo);
        p.setMontoComprometido(p.getMontoComprometido().subtract(monto).max(BigDecimal.ZERO));
        presupuestoRepo.save(p);
    }

    @Transactional
    public void ejercerPresupuesto(UUID departamentoId, BigDecimal monto, YearMonth periodo) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        PresupuestoDepartamento p = lockPresupuesto(departamentoId, periodo);
        BigDecimal aLiberar = monto.min(p.getMontoComprometido());
        BigDecimal excedenteNoComprometido = monto.subtract(aLiberar);
        if (excedenteNoComprometido.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal disponible = calcularDisponible(p);
            if (disponible.compareTo(excedenteNoComprometido) < 0) {
                throw new BusinessException("Presupuesto insuficiente para ejercer recepción (disponible: "
                        + disponible + ", excedente: " + excedenteNoComprometido + ")");
            }
        }
        p.setMontoComprometido(p.getMontoComprometido().subtract(aLiberar));
        p.setMontoEjercido(p.getMontoEjercido().add(monto));
        presupuestoRepo.save(p);
    }

    @Transactional
    public void contabilizarRecepcionCompra(UUID recepcionId, String folio, BigDecimal monto, String ip) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        CuentaContable cInventario = requireCuenta("1104", "Inventario");
        CuentaContable cProveedores = requireCuenta("2101", "Proveedores");
        UUID docOrigenId = docOrigenService.registrarOEncontrar("RECEPCION_BIENES", recepcionId, folio);
        asientoService.generarAsientoAutomatico(
                docOrigenId,
                "Recepción de mercancía " + folio,
                List.of(
                        new DetalleAsientoRequest(cInventario.getId(), monto, BigDecimal.ZERO, "Entrada a inventario " + folio),
                        new DetalleAsientoRequest(cProveedores.getId(), BigDecimal.ZERO, monto, "CxP proveedor " + folio)
                ),
                ip
        );
    }

    @Transactional
    public void contabilizarFacturaVenta(UUID facturaId,
                                         String folio,
                                         BigDecimal subtotal,
                                         BigDecimal iva,
                                         BigDecimal total,
                                         BigDecimal costoVentas,
                                         String ip) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        CuentaContable cClientes = requireCuenta("1102", "Clientes");
        CuentaContable cVentas = requireCuenta("4101", "Ventas");

        List<DetalleAsientoRequest> lineas = new ArrayList<>();
        lineas.add(new DetalleAsientoRequest(cClientes.getId(), total, BigDecimal.ZERO, "CxC factura " + folio));
        lineas.add(new DetalleAsientoRequest(cVentas.getId(), BigDecimal.ZERO, subtotal, "Ingreso por venta " + folio));

        if (iva != null && iva.compareTo(BigDecimal.ZERO) > 0) {
            CuentaContable cIva = requireCuenta("2102", "IVA Trasladado");
            lineas.add(new DetalleAsientoRequest(cIva.getId(), BigDecimal.ZERO, iva, "IVA trasladado " + folio));
        }

        if (costoVentas != null && costoVentas.compareTo(BigDecimal.ZERO) > 0) {
            CuentaContable cCosto = requireCuenta("5101", "Costo de Ventas");
            CuentaContable cInventario = requireCuenta("1104", "Inventario");
            lineas.add(new DetalleAsientoRequest(cCosto.getId(), costoVentas, BigDecimal.ZERO, "Costo de ventas " + folio));
            lineas.add(new DetalleAsientoRequest(cInventario.getId(), BigDecimal.ZERO, costoVentas, "Salida de inventario " + folio));
        }

        UUID docOrigenId = docOrigenService.registrarOEncontrar("FACTURA_VENTA", facturaId, folio);
        asientoService.generarAsientoAutomatico(docOrigenId, "Facturación venta " + folio, lineas, ip);
    }

    @Transactional
    public void contabilizarPagoCliente(UUID pagoId, String referencia, BigDecimal monto, String ip) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        CuentaContable cBancos = requireCuenta("1101", "Bancos");
        CuentaContable cClientes = requireCuenta("1102", "Clientes");
        UUID docOrigenId = docOrigenService.registrarOEncontrar("PAGO_CLIENTE", pagoId, referencia);
        asientoService.generarAsientoAutomatico(
                docOrigenId,
                "Cobro de cliente " + referencia,
                List.of(
                        new DetalleAsientoRequest(cBancos.getId(), monto, BigDecimal.ZERO, "Ingreso bancario " + referencia),
                        new DetalleAsientoRequest(cClientes.getId(), BigDecimal.ZERO, monto, "Abono CxC " + referencia)
                ),
                ip
        );
    }

    private PresupuestoDepartamento lockPresupuesto(UUID departamentoId, YearMonth periodo) {
        return presupuestoRepo.findByDepartamentoIdAndAnioAndMesForUpdate(
                        departamentoId, periodo.getYear(), periodo.getMonthValue())
                .orElseThrow(() -> new BusinessException(
                        "No existe presupuesto asignado para el departamento en " + periodo));
    }

    private BigDecimal calcularDisponible(PresupuestoDepartamento p) {
        return p.getMontoAsignado()
                .subtract(p.getMontoComprometido())
                .subtract(p.getMontoEjercido());
    }

    private CuentaContable requireCuenta(String codigo, String nombre) {
        CuentaContable c = cuentaRepo.findByCodigo(codigo)
                .orElseThrow(() -> new BusinessException(
                        "Cuenta contable requerida no configurada: " + codigo + " (" + nombre + ")"));
        if (!c.isActivo()) {
            throw new BusinessException("La cuenta contable requerida está inactiva: " + codigo);
        }
        return c;
    }
}
