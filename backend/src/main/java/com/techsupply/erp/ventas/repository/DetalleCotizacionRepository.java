package com.techsupply.erp.ventas.repository;

import com.techsupply.erp.ventas.domain.DetalleCotizacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DetalleCotizacionRepository extends JpaRepository<DetalleCotizacion, UUID> {
    List<DetalleCotizacion> findByCotizacionId(UUID cotizacionId);
}
