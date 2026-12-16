package com.techsupply.erp.inventario.repository;

import com.techsupply.erp.inventario.domain.AlertaStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface AlertaStockRepository extends JpaRepository<AlertaStock, UUID>, JpaSpecificationExecutor<AlertaStock> {
    boolean existsByProductoIdAndAlmacenIdAndTipoAlertaAndAtendidaFalse(UUID productoId, UUID almacenId, String tipoAlerta);
}
