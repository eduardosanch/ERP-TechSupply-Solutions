package com.techsupply.erp.reportes.service;

import com.techsupply.erp.reportes.api.dto.*;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.security.AuthPort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ReporteOperativoService {

    private final EntityManager em;
    private final AuthPort authPort;

    public ReporteOperativoService(EntityManager em, AuthPort authPort) {
        this.em = em;
        this.authPort = authPort;
    }

    @Transactional(readOnly = true)
    public DashboardKpiResponse dashboardKpis() {
        authPort.requirePermission("REPORTES:DASHBOARD:READ");
        UUID sedeId = resolveSedeScope();

        BigDecimal ventasTotales = scalarDecimal("""
                SELECT COALESCE(SUM(f.total), 0)
                FROM factura f
                JOIN orden_venta ov ON ov.id = f.orden_venta_id
                JOIN almacen a ON a.id = ov.almacen_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                """, sedeId);

        BigDecimal totalCobrado = scalarDecimal("""
                SELECT COALESCE(SUM(pc.monto), 0)
                FROM pago_cliente pc
                JOIN factura f ON f.id = pc.factura_id
                JOIN orden_venta ov ON ov.id = f.orden_venta_id
                JOIN almacen a ON a.id = ov.almacen_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                """, sedeId);

        BigDecimal cxcPendiente = ventasTotales.subtract(totalCobrado).max(BigDecimal.ZERO);

        BigDecimal comprasTotales = scalarDecimal("""
                SELECT COALESCE(SUM(oc.total), 0)
                FROM orden_compra oc
                LEFT JOIN requisicion_compra rq ON rq.id = oc.requisicion_id
                LEFT JOIN departamento d ON d.id = rq.departamento_id
                WHERE oc.estado <> 'CANCELADA'
                  AND (CAST(:sedeId AS uuid) IS NULL OR d.sede_id = :sedeId)
                """, sedeId);

        long ocActivas = scalarLong("""
                SELECT COUNT(oc.id)
                FROM orden_compra oc
                LEFT JOIN requisicion_compra rq ON rq.id = oc.requisicion_id
                LEFT JOIN departamento d ON d.id = rq.departamento_id
                WHERE oc.estado IN ('EMITIDA', 'PARCIALMENTE_RECIBIDA')
                  AND (CAST(:sedeId AS uuid) IS NULL OR d.sede_id = :sedeId)
                """, sedeId);

        BigDecimal cxpPendiente = scalarDecimal("""
                SELECT COALESCE(SUM(cxp.saldo_pendiente), 0)
                FROM cuenta_por_pagar cxp
                JOIN recepcion_bienes rb ON rb.id = cxp.recepcion_id
                JOIN almacen a ON a.id = rb.almacen_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                """, sedeId);

        BigDecimal valorInventario = scalarDecimal("""
                SELECT COALESCE(SUM(sa.cantidad_fisica * p.precio_compra_base), 0)
                FROM stock_almacen sa
                JOIN producto p ON p.id = sa.producto_id
                JOIN almacen a ON a.id = sa.almacen_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                """, sedeId);

        BigDecimal nominaPagada = sedeId == null
                ? scalarDecimal("SELECT COALESCE(SUM(total_neto), 0) FROM nomina WHERE estado = 'PAGADA'", null)
                : scalarDecimal("""
                        SELECT COALESCE(SUM(dn.neto_a_pagar), 0)
                        FROM detalle_nomina dn
                        JOIN nomina n ON n.id = dn.nomina_id
                        JOIN departamento d ON d.id = dn.departamento_id
                        WHERE n.estado = 'PAGADA' AND d.sede_id = :sedeId
                        """, sedeId);

        long ovActivas = scalarLong("""
                SELECT COUNT(ov.id)
                FROM orden_venta ov
                JOIN almacen a ON a.id = ov.almacen_id
                WHERE ov.estado NOT IN ('CANCELADA', 'DESPACHADA')
                  AND (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                """, sedeId);

        return new DashboardKpiResponse(
                ventasTotales, comprasTotales, valorInventario,
                cxcPendiente, cxpPendiente, nominaPagada,
                ovActivas, ocActivas
        );
    }

    @Transactional(readOnly = true)
    public ReporteOperativoResponse reporteOperativo() {
        authPort.requirePermission("REPORTES:OPERATIVO:READ");
        UUID sedeId = resolveSedeScope();

        long reqs = scalarLong("""
                SELECT COUNT(rq.id) FROM requisicion_compra rq
                JOIN departamento d ON d.id = rq.departamento_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR d.sede_id = :sedeId)
                """, sedeId);

        long ocs = scalarLong("""
                SELECT COUNT(oc.id) FROM orden_compra oc
                LEFT JOIN requisicion_compra rq ON rq.id = oc.requisicion_id
                LEFT JOIN departamento d ON d.id = rq.departamento_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR d.sede_id = :sedeId)
                """, sedeId);

        long recs = scalarLong("""
                SELECT COUNT(rb.id) FROM recepcion_bienes rb
                JOIN almacen a ON a.id = rb.almacen_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                """, sedeId);

        long ovs = scalarLong("""
                SELECT COUNT(ov.id) FROM orden_venta ov
                JOIN almacen a ON a.id = ov.almacen_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                """, sedeId);

        long facs = scalarLong("""
                SELECT COUNT(f.id) FROM factura f
                JOIN orden_venta ov ON ov.id = f.orden_venta_id
                JOIN almacen a ON a.id = ov.almacen_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                """, sedeId);

        long emps = scalarLong("""
                SELECT COUNT(e.id) FROM empleado e
                WHERE e.activo = TRUE AND (CAST(:sedeId AS uuid) IS NULL OR e.sede_id = :sedeId)
                """, sedeId);

        long noms = scalarLong("SELECT COUNT(id) FROM nomina WHERE estado = 'PAGADA'", null);

        return new ReporteOperativoResponse(reqs, ocs, recs, ovs, facs, emps, noms);
    }

    @Transactional(readOnly = true)
    public RentabilidadComercialResponse rentabilidadComercial() {
        authPort.requirePermission("REPORTES:OPERATIVO:READ");
        UUID sedeId = resolveSedeScope();

        List<RentabilidadItemResponse> porProducto = queryRentabilidad("""
                SELECT p.id, p.sku, p.nombre,
                       COALESCE(SUM(dov.cantidad), 0) AS volumen,
                       COALESCE(SUM(dov.cantidad * dov.precio_unitario), 0) AS ingresos,
                       COALESCE(SUM(dov.cantidad * p.precio_compra_base), 0) AS costo
                FROM factura f
                JOIN orden_venta ov ON ov.id = f.orden_venta_id
                JOIN almacen a ON a.id = ov.almacen_id
                JOIN detalle_orden_venta dov ON dov.orden_venta_id = ov.id
                JOIN producto p ON p.id = dov.producto_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                GROUP BY p.id, p.sku, p.nombre
                ORDER BY ingresos DESC
                """, sedeId);

        List<RentabilidadItemResponse> porCategoria = queryRentabilidad("""
                SELECT cp.id, cp.nombre, cp.nombre,
                       COALESCE(SUM(dov.cantidad), 0) AS volumen,
                       COALESCE(SUM(dov.cantidad * dov.precio_unitario), 0) AS ingresos,
                       COALESCE(SUM(dov.cantidad * p.precio_compra_base), 0) AS costo
                FROM factura f
                JOIN orden_venta ov ON ov.id = f.orden_venta_id
                JOIN almacen a ON a.id = ov.almacen_id
                JOIN detalle_orden_venta dov ON dov.orden_venta_id = ov.id
                JOIN producto p ON p.id = dov.producto_id
                JOIN categoria_producto cp ON cp.id = p.categoria_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                GROUP BY cp.id, cp.nombre
                ORDER BY ingresos DESC
                """, sedeId);

        List<RentabilidadItemResponse> porCliente = queryRentabilidad("""
                SELECT c.id, c.rfc, c.razon_social,
                       COUNT(DISTINCT f.id) AS volumen,
                       COALESCE(SUM(dov.cantidad * dov.precio_unitario), 0) AS ingresos,
                       COALESCE(SUM(dov.cantidad * p.precio_compra_base), 0) AS costo
                FROM factura f
                JOIN orden_venta ov ON ov.id = f.orden_venta_id
                JOIN almacen a ON a.id = ov.almacen_id
                JOIN cliente c ON c.id = f.cliente_id
                JOIN detalle_orden_venta dov ON dov.orden_venta_id = ov.id
                JOIN producto p ON p.id = dov.producto_id
                WHERE (CAST(:sedeId AS uuid) IS NULL OR a.sede_id = :sedeId)
                GROUP BY c.id, c.rfc, c.razon_social
                ORDER BY ingresos DESC
                """, sedeId);

        return new RentabilidadComercialResponse(porProducto, porCategoria, porCliente);
    }

    private List<RentabilidadItemResponse> queryRentabilidad(String sql, UUID sedeId) {
        Query q = em.createNativeQuery(sql);
        if (sql.contains(":sedeId")) {
            q.setParameter("sedeId", sedeId);
        }
        @SuppressWarnings("unchecked")
        List<Object[]> rows = q.getResultList();
        List<RentabilidadItemResponse> list = new ArrayList<>(rows.size());
        for (Object[] r : rows) {
            UUID id = com.techsupply.erp.shared.persistence.JdbcValues.uuid(r[0]);
            String clave = String.valueOf(r[1]);
            String nombre = String.valueOf(r[2]);
            long volumen = ((Number) r[3]).longValue();
            BigDecimal ingresos = toBigDecimal(r[4]);
            BigDecimal costo = toBigDecimal(r[5]);
            BigDecimal utilidad = ingresos.subtract(costo);
            BigDecimal margen = ingresos.compareTo(BigDecimal.ZERO) > 0
                    ? utilidad.multiply(BigDecimal.valueOf(100)).divide(ingresos, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            list.add(new RentabilidadItemResponse(id, clave, nombre, volumen, ingresos, costo, utilidad, margen));
        }
        return list;
    }

    private UUID resolveSedeScope() {
        if (authPort.hasGlobalSedeAccess()) {
            return null;
        }
        UUID sedeId = authPort.getCurrentUser().sedeId();
        if (sedeId == null) {
            throw new BusinessException("El usuario no tiene una sede asignada para consultar reportes operativos");
        }
        return sedeId;
    }

    private BigDecimal scalarDecimal(String sql, UUID sedeId) {
        Query q = em.createNativeQuery(sql);
        if (sql.contains(":sedeId")) {
            q.setParameter("sedeId", sedeId);
        }
        return toBigDecimal(q.getSingleResult());
    }

    private long scalarLong(String sql, UUID sedeId) {
        Query q = em.createNativeQuery(sql);
        if (sql.contains(":sedeId")) {
            q.setParameter("sedeId", sedeId);
        }
        Object res = q.getSingleResult();
        return res instanceof Number n ? n.longValue() : 0L;
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) {
            return BigDecimal.ZERO;
        }
        if (val instanceof BigDecimal bd) {
            return bd;
        }
        if (val instanceof Number n) {
            return BigDecimal.valueOf(n.doubleValue());
        }
        return new BigDecimal(val.toString());
    }
}
