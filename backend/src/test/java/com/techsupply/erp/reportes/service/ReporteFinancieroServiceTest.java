package com.techsupply.erp.reportes.service;

import com.techsupply.erp.contabilidad.domain.AsientoContable;
import com.techsupply.erp.contabilidad.domain.CuentaContable;
import com.techsupply.erp.contabilidad.domain.DetalleAsiento;
import com.techsupply.erp.contabilidad.domain.PagoProveedor;
import com.techsupply.erp.contabilidad.domain.PeriodoContable;
import com.techsupply.erp.contabilidad.repository.*;
import com.techsupply.erp.reportes.api.dto.BalanceGeneralResponse;
import com.techsupply.erp.reportes.api.dto.ConciliacionBancariaResponse;
import com.techsupply.erp.reportes.api.dto.EstadoResultadosResponse;
import com.techsupply.erp.reportes.api.dto.LibroMayorCuentaResponse;
import com.techsupply.erp.reportes.api.dto.ReporteFiscalResponse;
import com.techsupply.erp.rrhh.repository.NominaRepository;
import com.techsupply.erp.rrhh.repository.PagoNominaRepository;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.ventas.domain.PagoCliente;
import com.techsupply.erp.ventas.repository.FacturaRepository;
import com.techsupply.erp.ventas.repository.PagoClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteFinancieroServiceTest {

    @Mock private CuentaContableRepository cuentaRepo;
    @Mock private AsientoContableRepository asientoRepo;
    @Mock private DetalleAsientoRepository detalleRepo;
    @Mock private PeriodoContableRepository periodoRepo;
    @Mock private PagoClienteRepository pagoClienteRepo;
    @Mock private PagoProveedorRepository pagoProveedorRepo;
    @Mock private PagoNominaRepository pagoNominaRepo;
    @Mock private FacturaRepository facturaRepo;
    @Mock private NominaRepository nominaRepo;
    @Mock private AuthPort authPort;

    private ReporteFinancieroService service;

    @BeforeEach
    void setUp() {
        lenient().when(authPort.hasGlobalSedeAccess()).thenReturn(true);
        service = new ReporteFinancieroService(
                cuentaRepo, asientoRepo, detalleRepo, periodoRepo,
                pagoClienteRepo, pagoProveedorRepo, pagoNominaRepo,
                facturaRepo, nominaRepo, authPort
        );
    }

    @Test
    void balanceGeneralYEstadoResultadosCuadranConAsientos() {
        UUID cBancosId = UUID.randomUUID();
        UUID cVentasId = UUID.randomUUID();
        UUID cCostoId = UUID.randomUUID();

        CuentaContable cBancos = mockCuenta(cBancosId, "1101", "Bancos", "ACTIVO", "DEUDORA");
        CuentaContable cVentas = mockCuenta(cVentasId, "4101", "Ventas", "INGRESO", "ACREEDORA");
        CuentaContable cCosto = mockCuenta(cCostoId, "5101", "Costo", "EGRESO", "DEUDORA");

        UUID asientoId = UUID.randomUUID();
        AsientoContable asiento = mock(AsientoContable.class);
        when(asiento.getId()).thenReturn(asientoId);

        DetalleAsiento d1 = det(asientoId, cBancosId, "1000.00", "0.00");
        DetalleAsiento d2 = det(asientoId, cVentasId, "0.00", "1000.00");
        DetalleAsiento d3 = det(asientoId, cCostoId, "400.00", "0.00");
        DetalleAsiento d4 = det(asientoId, cBancosId, "0.00", "400.00");

        when(cuentaRepo.findAllByOrderByCodigoAsc()).thenReturn(List.of(cBancos, cVentas, cCosto));
        when(cuentaRepo.findAll()).thenReturn(List.of(cBancos, cVentas, cCosto));
        when(asientoRepo.findAll(any(Sort.class))).thenReturn(List.of(asiento));
        when(detalleRepo.findByAsientoIdIn(List.of(asientoId))).thenReturn(List.of(d1, d2, d3, d4));

        EstadoResultadosResponse er = service.estadoResultados(null);
        assertThat(er.totalIngresos()).isEqualByComparingTo("1000.00");
        assertThat(er.totalEgresos()).isEqualByComparingTo("400.00");
        assertThat(er.utilidadNeta()).isEqualByComparingTo("600.00");

        BalanceGeneralResponse bg = service.balanceGeneral(null);
        assertThat(bg.totalActivos()).isEqualByComparingTo("600.00");
        assertThat(bg.totalCapital()).isEqualByComparingTo("600.00");
        assertThat(bg.cuadrado()).isTrue();
    }

    @Test
    void conciliacionBancariaDetectaConciliadoYCeroDiferencia() {
        UUID cBancosId = UUID.randomUUID();
        CuentaContable cBancos = mockCuenta(cBancosId, "1101", "Bancos", "ACTIVO", "DEUDORA");
        UUID asientoId = UUID.randomUUID();
        AsientoContable asiento = mock(AsientoContable.class);
        when(asiento.getId()).thenReturn(asientoId);

        when(cuentaRepo.findAll()).thenReturn(List.of(cBancos));
        when(cuentaRepo.findByCodigo("1101")).thenReturn(Optional.of(cBancos));
        when(asientoRepo.findAll(any(Sort.class))).thenReturn(List.of(asiento));
        when(detalleRepo.findByAsientoIdIn(List.of(asientoId)))
                .thenReturn(List.of(det(asientoId, cBancosId, "1000.00", "0.00")));

        PagoCliente pc = new PagoCliente();
        pc.setMonto(new BigDecimal("1500.00"));
        PagoProveedor pp = new PagoProveedor();
        pp.setMonto(new BigDecimal("500.00"));

        when(pagoClienteRepo.findAll()).thenReturn(List.of(pc));
        when(pagoProveedorRepo.findAll()).thenReturn(List.of(pp));
        when(pagoNominaRepo.findAll()).thenReturn(List.of());

        ConciliacionBancariaResponse res = service.conciliacionBancaria(null, null);
        assertThat(res.tipoConciliacion()).isEqualTo("CONCILIACION_INTERNA_SIMPLIFICADA");
        assertThat(res.flujoNetoTesorerias()).isEqualByComparingTo("1000.00");
        assertThat(res.diferenciaInterna()).isEqualByComparingTo("0.00");
        assertThat(res.conciliado()).isTrue();
    }

    @Test
    void conciliacionBancariaConEstadoExternoDetectaDiferenciaExterna() {
        UUID cBancosId = UUID.randomUUID();
        CuentaContable cBancos = mockCuenta(cBancosId, "1101", "Bancos", "ACTIVO", "DEUDORA");
        UUID asientoId = UUID.randomUUID();
        AsientoContable asiento = mock(AsientoContable.class);
        when(asiento.getId()).thenReturn(asientoId);

        when(cuentaRepo.findAll()).thenReturn(List.of(cBancos));
        when(cuentaRepo.findByCodigo("1101")).thenReturn(Optional.of(cBancos));
        when(asientoRepo.findAll(any(Sort.class))).thenReturn(List.of(asiento));
        when(detalleRepo.findByAsientoIdIn(List.of(asientoId)))
                .thenReturn(List.of(det(asientoId, cBancosId, "1000.00", "0.00")));

        PagoCliente pc = new PagoCliente();
        pc.setMonto(new BigDecimal("1000.00"));
        when(pagoClienteRepo.findAll()).thenReturn(List.of(pc));
        when(pagoProveedorRepo.findAll()).thenReturn(List.of());
        when(pagoNominaRepo.findAll()).thenReturn(List.of());

        ConciliacionBancariaResponse res = service.conciliacionBancaria(null, new BigDecimal("950.00"));
        assertThat(res.tipoConciliacion()).isEqualTo("CONCILIACION_EXTERNA_E_INTERNA");
        assertThat(res.diferenciaExterna()).isEqualByComparingTo("50.00");
        assertThat(res.conciliado()).isFalse();
    }

    @Test
    void libroMayorPorPeriodoCalculaSaldoInicialYSaldoFinal() {
        UUID cBancosId = UUID.randomUUID();
        CuentaContable cBancos = mockCuenta(cBancosId, "1101", "Bancos", "ACTIVO", "DEUDORA");

        UUID perNovId = UUID.randomUUID();
        PeriodoContable perNov = mock(PeriodoContable.class);
        lenient().when(perNov.getId()).thenReturn(perNovId);
        lenient().when(perNov.getAnio()).thenReturn(2026);
        lenient().when(perNov.getMes()).thenReturn(11);

        UUID perDicId = UUID.randomUUID();
        PeriodoContable perDic = mock(PeriodoContable.class);
        lenient().when(perDic.getId()).thenReturn(perDicId);
        lenient().when(perDic.getAnio()).thenReturn(2026);
        lenient().when(perDic.getMes()).thenReturn(12);

        UUID asNovId = UUID.randomUUID();
        AsientoContable asNov = mock(AsientoContable.class);
        when(asNov.getId()).thenReturn(asNovId);
        lenient().when(asNov.getPeriodoId()).thenReturn(perNovId);

        UUID asDicId = UUID.randomUUID();
        AsientoContable asDic = mock(AsientoContable.class);
        when(asDic.getId()).thenReturn(asDicId);
        lenient().when(asDic.getPeriodoId()).thenReturn(perDicId);
        lenient().when(asDic.getNumeroPoliza()).thenReturn("POL-12");
        lenient().when(asDic.getConcepto()).thenReturn("Movimientos Dic");

        when(cuentaRepo.findById(cBancosId)).thenReturn(Optional.of(cBancos));
        when(cuentaRepo.findAll()).thenReturn(List.of(cBancos));
        when(periodoRepo.findById(perDicId)).thenReturn(Optional.of(perDic));
        when(periodoRepo.findAll()).thenReturn(List.of(perNov, perDic));

        when(asientoRepo.findAll(any(org.springframework.data.jpa.domain.Specification.class), any(Sort.class))).thenReturn(List.of(asNov), List.of(asDic));

        when(detalleRepo.findByAsientoIdIn(List.of(asNovId)))
                .thenReturn(List.of(det(asNovId, cBancosId, "100000.00", "0.00")));
        when(detalleRepo.findByAsientoIdIn(List.of(asDicId)))
                .thenReturn(List.of(
                        det(asDicId, cBancosId, "30000.00", "0.00"),
                        det(asDicId, cBancosId, "0.00", "20000.00")
                ));

        List<LibroMayorCuentaResponse> res = service.libroMayor(cBancosId, perDicId);
        assertThat(res).hasSize(1);
        assertThat(res.get(0).saldoInicial()).isEqualByComparingTo("100000.00");
        assertThat(res.get(0).saldoFinal()).isEqualByComparingTo("110000.00");
    }

    @Test
    void reporteFiscalConListasVaciasRetornaCero() {
        when(facturaRepo.findAll()).thenReturn(List.of());
        when(nominaRepo.findAll()).thenReturn(List.of());

        ReporteFiscalResponse res = service.reporteFiscal(2026, 12);
        assertThat(res.totalObligacionesFiscales()).isEqualByComparingTo("0.00");
    }

    private CuentaContable mockCuenta(UUID id, String codigo, String nombre, String tipo, String nat) {
        CuentaContable c = mock(CuentaContable.class);
        when(c.getId()).thenReturn(id);
        lenient().when(c.getCodigo()).thenReturn(codigo);
        lenient().when(c.getNombre()).thenReturn(nombre);
        lenient().when(c.getTipo()).thenReturn(tipo);
        when(c.getNaturaleza()).thenReturn(nat);
        return c;
    }

    private DetalleAsiento det(UUID asientoId, UUID cuentaId, String debe, String haber) {
        DetalleAsiento d = new DetalleAsiento();
        d.setAsientoId(asientoId);
        d.setCuentaId(cuentaId);
        d.setDebe(new BigDecimal(debe));
        d.setHaber(new BigDecimal(haber));
        return d;
    }
}
