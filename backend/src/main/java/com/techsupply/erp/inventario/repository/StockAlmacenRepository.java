package com.techsupply.erp.inventario.repository;

import com.techsupply.erp.inventario.domain.StockAlmacen;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockAlmacenRepository extends JpaRepository<StockAlmacen, UUID>, JpaSpecificationExecutor<StockAlmacen> {
    Optional<StockAlmacen> findByProductoIdAndAlmacenId(UUID productoId, UUID almacenId);
    List<StockAlmacen> findByAlmacenId(UUID almacenId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockAlmacen s WHERE s.productoId = :productoId AND s.almacenId = :almacenId")
    Optional<StockAlmacen> findByProductoIdAndAlmacenIdForUpdate(@Param("productoId") UUID productoId, @Param("almacenId") UUID almacenId);

    @Modifying
    @Query(value = """
            INSERT INTO stock_almacen (id, producto_id, almacen_id, cantidad_fisica, cantidad_reservada, ultima_actualizacion)
            VALUES (gen_random_uuid(), :productoId, :almacenId, 0, 0, NOW())
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    void asegurarFilaStock(@Param("productoId") UUID productoId, @Param("almacenId") UUID almacenId);
}
