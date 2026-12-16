package com.techsupply.erp.reportes.api;

import com.techsupply.erp.reportes.api.dto.*;
import com.techsupply.erp.reportes.service.PdfExportService;
import com.techsupply.erp.reportes.service.ReporteFinancieroService;
import com.techsupply.erp.reportes.service.ReporteOperativoService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reportes")
public class ReporteController {

    private final ReporteFinancieroService financieroService;
    private final ReporteOperativoService operativoService;
    private final PdfExportService pdfService;

    public ReporteController(ReporteFinancieroService financieroService,
                             ReporteOperativoService operativoService,
                             PdfExportService pdfService) {
        this.financieroService = financieroService;
        this.operativoService = operativoService;
        this.pdfService = pdfService;
    }

    @GetMapping("/dashboard")
    public DashboardKpiResponse dashboard() {
        return operativoService.dashboardKpis();
    }

    @GetMapping("/operativo")
    public ReporteOperativoResponse operativo() {
        return operativoService.reporteOperativo();
    }

    @GetMapping("/rentabilidad")
    public RentabilidadComercialResponse rentabilidad() {
        return operativoService.rentabilidadComercial();
    }

    @GetMapping("/libro-mayor")
    public List<LibroMayorCuentaResponse> libroMayor(
            @RequestParam(required = false) UUID cuentaId,
            @RequestParam(required = false) UUID periodoId) {
        return financieroService.libroMayor(cuentaId, periodoId);
    }

    @GetMapping("/balance-general")
    public BalanceGeneralResponse balanceGeneral(@RequestParam(required = false) UUID periodoId) {
        return financieroService.balanceGeneral(periodoId);
    }

    @GetMapping("/estado-resultados")
    public EstadoResultadosResponse estadoResultados(@RequestParam(required = false) UUID periodoId) {
        return financieroService.estadoResultados(periodoId);
    }

    @GetMapping("/conciliacion-bancaria")
    public ConciliacionBancariaResponse conciliacionBancaria(
            @RequestParam(required = false) UUID periodoId,
            @RequestParam(required = false) BigDecimal saldoEstadoCuentaExterno) {
        return financieroService.conciliacionBancaria(periodoId, saldoEstadoCuentaExterno);
    }

    @GetMapping("/fiscal")
    public ReporteFiscalResponse fiscal(
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) Integer mes) {
        return financieroService.reporteFiscal(anio, mes);
    }

    @GetMapping("/pdf/balance-general")
    public ResponseEntity<byte[]> balanceGeneralPdf(@RequestParam(required = false) UUID periodoId) {
        return pdfResponse(pdfService.generarBalanceGeneralPdf(periodoId), "balance-general.pdf");
    }

    @GetMapping("/pdf/estado-resultados")
    public ResponseEntity<byte[]> estadoResultadosPdf(@RequestParam(required = false) UUID periodoId) {
        return pdfResponse(pdfService.generarEstadoResultadosPdf(periodoId), "estado-resultados.pdf");
    }

    @GetMapping("/pdf/factura/{id}")
    public ResponseEntity<byte[]> facturaPdf(@PathVariable UUID id) {
        return pdfResponse(pdfService.generarFacturaPdf(id), "factura-" + id + ".pdf");
    }

    @GetMapping("/pdf/nomina/{id}")
    public ResponseEntity<byte[]> nominaPdf(@PathVariable UUID id) {
        return pdfResponse(pdfService.generarNominaPdf(id), "nomina-" + id + ".pdf");
    }

    @GetMapping("/csv/estado-resultados")
    public ResponseEntity<byte[]> estadoResultadosCsv(@RequestParam(required = false) UUID periodoId) {
        byte[] bytes = pdfService.generarCsvEstadoResultados(periodoId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"estado-resultados.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] bytes, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }
}
