package com.techsupply.erp.reportes.service;

import com.techsupply.erp.maestra.repository.ClienteRepository;
import com.techsupply.erp.reportes.api.dto.BalanceGeneralResponse;
import com.techsupply.erp.reportes.api.dto.CuentaSaldoItem;
import com.techsupply.erp.reportes.api.dto.EstadoResultadosResponse;
import com.techsupply.erp.rrhh.repository.DetalleNominaRepository;
import com.techsupply.erp.rrhh.repository.EmpleadoRepository;
import com.techsupply.erp.rrhh.repository.NominaRepository;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.ventas.repository.DetalleOrdenVentaRepository;
import com.techsupply.erp.ventas.repository.FacturaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PdfExportServiceTest {

    @Mock private ReporteFinancieroService financieroService;
    @Mock private FacturaRepository facturaRepo;
    @Mock private DetalleOrdenVentaRepository detalleOvRepo;
    @Mock private ClienteRepository clienteRepo;
    @Mock private NominaRepository nominaRepo;
    @Mock private DetalleNominaRepository detalleNominaRepo;
    @Mock private EmpleadoRepository empleadoRepo;
    @Mock private AuthPort authPort;

    private PdfExportService buildService() {
        return new PdfExportService(
                financieroService, facturaRepo, detalleOvRepo, clienteRepo,
                nominaRepo, detalleNominaRepo, empleadoRepo, authPort
        );
    }

    @Test
    void generarBalanceGeneralPdfProduceBytesValidosPdf() {
        PdfExportService pdfService = buildService();
        BalanceGeneralResponse bg = new BalanceGeneralResponse(
                List.of(new CuentaSaldoItem("1101", "Bancos", new BigDecimal("1000.00"))),
                List.of(),
                List.of(),
                new BigDecimal("1000.00"),
                new BigDecimal("1000.00"),
                BigDecimal.ZERO,
                new BigDecimal("1000.00"),
                true
        );
        when(financieroService.balanceGeneral(null)).thenReturn(bg);

        byte[] pdf = pdfService.generarBalanceGeneralPdf(null);
        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    @Test
    void generarEstadoResultadosPdfProduceBytesValidosPdf() {
        PdfExportService pdfService = buildService();
        EstadoResultadosResponse er = new EstadoResultadosResponse(
                List.of(new CuentaSaldoItem("4101", "Ventas", new BigDecimal("5000.00"))),
                List.of(new CuentaSaldoItem("5101", "Costo de Ventas", new BigDecimal("2000.00"))),
                new BigDecimal("5000.00"),
                new BigDecimal("2000.00"),
                new BigDecimal("3000.00")
        );
        when(financieroService.estadoResultados(null)).thenReturn(er);

        byte[] pdf = pdfService.generarEstadoResultadosPdf(null);
        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    @Test
    void generarCsvEstadoResultadosIncluyeEncabezadoYCuentas() {
        PdfExportService pdfService = buildService();
        EstadoResultadosResponse er = new EstadoResultadosResponse(
                List.of(new CuentaSaldoItem("4101", "Ventas", new BigDecimal("5000.00"))),
                List.of(new CuentaSaldoItem("5101", "Costo de Ventas", new BigDecimal("2000.00"))),
                new BigDecimal("5000.00"),
                new BigDecimal("2000.00"),
                new BigDecimal("3000.00")
        );
        when(financieroService.estadoResultados(null)).thenReturn(er);

        String csv = new String(pdfService.generarCsvEstadoResultados(null), StandardCharsets.UTF_8);
        assertThat(csv).contains("4101").contains("Ventas").contains("5101").contains("3000.00");
    }
}
