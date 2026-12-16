package com.techsupply.erp.reportes.service;

import com.techsupply.erp.reportes.api.dto.DashboardKpiResponse;
import com.techsupply.erp.reportes.api.dto.RentabilidadComercialResponse;
import com.techsupply.erp.shared.exception.BusinessException;
import com.techsupply.erp.shared.security.AuthPort;
import com.techsupply.erp.shared.security.AuthenticatedUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReporteOperativoServiceTest {

    @Mock private EntityManager em;
    @Mock private AuthPort authPort;
    @Mock private Query query;

    private ReporteOperativoService service;

    @BeforeEach
    void setUp() {
        service = new ReporteOperativoService(em, authPort);
        lenient().when(authPort.hasGlobalSedeAccess()).thenReturn(true);
    }

    @Test
    void dashboardKpisCalculaTotalesDesdeConsultasAgregadas() {
        when(em.createNativeQuery(anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(
                new BigDecimal("1000.00"),
                new BigDecimal("400.00"),
                new BigDecimal("500.00"),
                2L,
                new BigDecimal("200.00"),
                new BigDecimal("3000.00"),
                new BigDecimal("1500.00"),
                3L
        );

        DashboardKpiResponse res = service.dashboardKpis();

        assertThat(res.ventasTotales()).isEqualByComparingTo("1000.00");
        assertThat(res.cxcPendiente()).isEqualByComparingTo("600.00");
        assertThat(res.comprasTotales()).isEqualByComparingTo("500.00");
        assertThat(res.ordenesCompraActivas()).isEqualTo(2L);
        assertThat(res.ordenesVentaActivas()).isEqualTo(3L);
    }

    @Test
    void rentabilidadComercialCalculaUtilidadYMargen() {
        when(em.createNativeQuery(anyString())).thenReturn(query);
        Object[] row = new Object[]{
                UUID.randomUUID(), "SKU-01", "Laptop Pro", 2L,
                new BigDecimal("2000.00"), new BigDecimal("1200.00")
        };
        when(query.getResultList()).thenReturn(List.<Object[]>of(row));

        RentabilidadComercialResponse res = service.rentabilidadComercial();

        assertThat(res.porProducto()).hasSize(1);
        assertThat(res.porProducto().get(0).utilidadBruta()).isEqualByComparingTo("800.00");
        assertThat(res.porProducto().get(0).margenPorcentaje()).isEqualByComparingTo("40.00");
    }

    @Test
    void usuarioSinAccesoGlobalYSinSedeEsRechazado() {
        when(authPort.hasGlobalSedeAccess()).thenReturn(false);
        when(authPort.getCurrentUser()).thenReturn(
                new AuthenticatedUser(UUID.randomUUID(), "user", "u@techsupply.mx", null, null, null, Set.of("USER"), Set.of())
        );

        assertThatThrownBy(() -> service.dashboardKpis())
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("sede asignada");
    }
}
