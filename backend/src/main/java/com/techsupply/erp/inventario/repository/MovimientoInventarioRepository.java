package com.techsupply.erp.inventario.repository;

import com.techsupply.erp.inventario.domain.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, UUID>, JpaSpecificationExecutor<MovimientoInventario> {
    List<MovimientoInventario> findByStockAlmacenIdOrderByFechaMovimientoDesc(UUID stockAlmacenId);
    List<MovimientoInventario> findByTipoInAndFechaMovimientoAfter(Collection<String> tipos, Instant desde);
}
