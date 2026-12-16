package com.techsupply.erp.reportes.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.techsupply.erp.maestra.domain.Cliente;
import com.techsupply.erp.maestra.repository.ClienteRepository;
import com.techsupply.erp.reportes.api.dto.BalanceGeneralResponse;
import com.techsupply.erp.reportes.api.dto.CuentaSaldoItem;
import com.techsupply.erp.reportes.api.dto.EstadoResultadosResponse;
import com.techsupply.erp.rrhh.domain.DetalleNomina;
import com.techsupply.erp.rrhh.domain.Empleado;
import com.techsupply.erp.rrhh.domain.Nomina;
import com.techsupply.erp.rrhh.repository.DetalleNominaRepository;
import com.techsupply.erp.rrhh.repository.EmpleadoRepository;
import com.techsupply.erp.rrhh.repository.NominaRepository;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.exception.ResourceNotFoundException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.ventas.domain.DetalleOrdenVenta;
import com.techsupply.erp.ventas.domain.Factura;
import com.techsupply.erp.ventas.repository.DetalleOrdenVentaRepository;
import com.techsupply.erp.ventas.repository.FacturaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class PdfExportService {

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.DARK_GRAY);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.GRAY);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
    private static final Font BOLD_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);

    private final ReporteFinancieroService financieroService;
    private final FacturaRepository facturaRepo;
    private final DetalleOrdenVentaRepository detalleOvRepo;
    private final ClienteRepository clienteRepo;
    private final NominaRepository nominaRepo;
    private final DetalleNominaRepository detalleNominaRepo;
    private final EmpleadoRepository empleadoRepo;
    private final AuthPort authPort;

    public PdfExportService(ReporteFinancieroService financieroService,
                            FacturaRepository facturaRepo,
                            DetalleOrdenVentaRepository detalleOvRepo,
                            ClienteRepository clienteRepo,
                            NominaRepository nominaRepo,
                            DetalleNominaRepository detalleNominaRepo,
                            EmpleadoRepository empleadoRepo,
                            AuthPort authPort) {
        this.financieroService = financieroService;
        this.facturaRepo = facturaRepo;
        this.detalleOvRepo = detalleOvRepo;
        this.clienteRepo = clienteRepo;
        this.nominaRepo = nominaRepo;
        this.detalleNominaRepo = detalleNominaRepo;
        this.empleadoRepo = empleadoRepo;
        this.authPort = authPort;
    }

    @Transactional(readOnly = true)
    public byte[] generarBalanceGeneralPdf(UUID periodoId) {
        authPort.requirePermission("REPORTES:EXPORTAR:CREATE");
        BalanceGeneralResponse bg = financieroService.balanceGeneral(periodoId);
        return buildPdf("Balance General — TechSupply Solutions", doc -> {
            agregarSeccionTabla(doc, "ACTIVOS", bg.activos(), "Total Activos", bg.totalActivos().toPlainString());
            agregarSeccionTabla(doc, "PASIVOS", bg.pasivos(), "Total Pasivos", bg.totalPasivos().toPlainString());
            agregarSeccionTabla(doc, "CAPITAL CONTABLE", bg.capital(), "Total Capital (incl. Utilidad: $" + bg.utilidadPeriodo() + ")", bg.totalCapital().toPlainString());
        });
    }

    @Transactional(readOnly = true)
    public byte[] generarEstadoResultadosPdf(UUID periodoId) {
        authPort.requirePermission("REPORTES:EXPORTAR:CREATE");
        EstadoResultadosResponse er = financieroService.estadoResultados(periodoId);
        return buildPdf("Estado de Resultados — TechSupply Solutions", doc -> {
            agregarSeccionTabla(doc, "INGRESOS", er.ingresos(), "Total Ingresos", er.totalIngresos().toPlainString());
            agregarSeccionTabla(doc, "EGRESOS", er.egresos(), "Total Egresos", er.totalEgresos().toPlainString());
            Paragraph p = new Paragraph("Utilidad Neta del Periodo: $" + er.utilidadNeta().toPlainString(), BOLD_FONT);
            p.setSpacingBefore(10);
            doc.add(p);
        });
    }

    @Transactional(readOnly = true)
    public byte[] generarFacturaPdf(UUID facturaId) {
        authPort.requirePermission("VENTAS:FACTURA:READ");
        Factura fac = facturaRepo.findById(facturaId)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + facturaId));
        authPort.requireClienteAccess(fac.getClienteId());

        Cliente cli = clienteRepo.findById(fac.getClienteId()).orElse(null);
        List<DetalleOrdenVenta> detalles = detalleOvRepo.findByOrdenVentaId(fac.getOrdenVentaId());

        return buildPdf("Factura Interna " + fac.getFolioInterno(), doc -> {
            doc.add(new Paragraph("Cliente: " + (cli != null ? cli.getRazonSocial() + " (" + cli.getRfc() + ")" : fac.getClienteId()), BODY_FONT));
            doc.add(new Paragraph("Estado de pago: " + fac.getEstadoPago(), BODY_FONT));
            doc.add(new Paragraph(" "));

            PdfPTable table = crearTabla(new String[]{"Producto ID", "Cantidad", "Precio Unit.", "Subtotal"}, 4);
            for (DetalleOrdenVenta d : detalles) {
                table.addCell(celda(d.getProductoId().toString().substring(0, 8)));
                table.addCell(celda(String.valueOf(d.getCantidad())));
                table.addCell(celda("$" + d.getPrecioUnitario()));
                table.addCell(celda("$" + d.getPrecioUnitario().multiply(java.math.BigDecimal.valueOf(d.getCantidad()))));
            }
            doc.add(table);
            doc.add(new Paragraph("Subtotal: $" + fac.getSubtotal(), BODY_FONT));
            doc.add(new Paragraph("IVA: $" + fac.getIva(), BODY_FONT));
            doc.add(new Paragraph("Total: $" + fac.getTotal(), BOLD_FONT));
        });
    }

    @Transactional(readOnly = true)
    public byte[] generarNominaPdf(UUID nominaId) {
        authPort.requirePermission("RRHH:NOMINA:READ");
        if (!authPort.hasGlobalSedeAccess()) {
            throw new BusinessException("Acceso restringido a personal autorizado globalmente");
        }
        Nomina nom = nominaRepo.findById(nominaId)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada: " + nominaId));
        List<DetalleNomina> detalles = detalleNominaRepo.findByNominaId(nominaId);

        return buildPdf("Recibo Consolidado de Nómina", doc -> {
            doc.add(new Paragraph("Periodo: " + nom.getPeriodoInicio() + " al " + nom.getPeriodoFin() + " | Estado: " + nom.getEstado(), BODY_FONT));
            doc.add(new Paragraph(" "));
            PdfPTable table = crearTabla(new String[]{"Empleado", "Bruto", "Deducciones", "Neto"}, 4);
            for (DetalleNomina d : detalles) {
                String nombre = empleadoRepo.findById(d.getEmpleadoId())
                        .map(Empleado::getNombreCompleto)
                        .orElse(d.getEmpleadoId().toString().substring(0, 8));
                table.addCell(celda(nombre));
                table.addCell(celda("$" + d.getSueldoBruto()));
                table.addCell(celda("$" + d.getDeducciones()));
                table.addCell(celda("$" + d.getNetoAPagar()));
            }
            doc.add(table);
            doc.add(new Paragraph("Total Percepciones: $" + nom.getTotalPercepciones(), BODY_FONT));
            doc.add(new Paragraph("Total Deducciones: $" + nom.getTotalDeducciones(), BODY_FONT));
            doc.add(new Paragraph("Total Neto: $" + nom.getTotalNeto(), BOLD_FONT));
        });
    }

    @Transactional(readOnly = true)
    public byte[] generarCsvEstadoResultados(UUID periodoId) {
        authPort.requirePermission("REPORTES:EXPORTAR:CREATE");
        EstadoResultadosResponse er = financieroService.estadoResultados(periodoId);
        StringBuilder sb = new StringBuilder("Tipo,Codigo,Cuenta,Saldo\n");
        for (CuentaSaldoItem item : er.ingresos()) {
            sb.append("INGRESO,").append(item.codigo()).append(",\"").append(item.nombre()).append("\",").append(item.saldo()).append('\n');
        }
        for (CuentaSaldoItem item : er.egresos()) {
            sb.append("EGRESO,").append(item.codigo()).append(",\"").append(item.nombre()).append("\",").append(item.saldo()).append('\n');
        }
        sb.append("RESUMEN,,Utilidad Neta,").append(er.utilidadNeta()).append('\n');
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @FunctionalInterface
    private interface PdfBodyWriter {
        void write(Document doc) throws Exception;
    }

    private byte[] buildPdf(String titulo, PdfBodyWriter writer) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.LETTER, 36, 36, 40, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Paragraph header = new Paragraph(titulo, TITLE_FONT);
            header.setAlignment(Element.ALIGN_LEFT);
            doc.add(header);
            Paragraph fecha = new Paragraph("Generado: " + LocalDate.now(), SUBTITLE_FONT);
            fecha.setSpacingAfter(12);
            doc.add(fecha);

            writer.write(doc);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Error al generar PDF: " + e.getMessage());
        }
    }

    private void agregarSeccionTabla(Document doc, String titulo, List<CuentaSaldoItem> items, String labelTotal, String total) throws Exception {
        Paragraph sec = new Paragraph(titulo, BOLD_FONT);
        sec.setSpacingBefore(8);
        sec.setSpacingAfter(4);
        doc.add(sec);

        PdfPTable table = crearTabla(new String[]{"Código", "Cuenta", "Saldo"}, 3);
        for (CuentaSaldoItem item : items) {
            table.addCell(celda(item.codigo()));
            table.addCell(celda(item.nombre()));
            table.addCell(celda("$" + item.saldo()));
        }
        table.addCell(celda(""));
        table.addCell(new PdfPCell(new Phrase(labelTotal, BOLD_FONT)));
        table.addCell(new PdfPCell(new Phrase("$" + total, BOLD_FONT)));
        doc.add(table);
    }

    private PdfPTable crearTabla(String[] headers, int cols) {
        PdfPTable table = new PdfPTable(cols);
        table.setWidthPercentage(100);
        table.setSpacingAfter(8);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, HEADER_FONT));
            cell.setBackgroundColor(new Color(49, 46, 129));
            cell.setPadding(6);
            table.addCell(cell);
        }
        return table;
    }

    private PdfPCell celda(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", BODY_FONT));
        cell.setPadding(5);
        return cell;
    }
}
