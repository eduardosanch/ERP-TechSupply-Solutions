package com.techsupply.erp.compras.domain;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class RequisicionAutomaticaActivaId implements Serializable {
    private UUID productoId;
    private UUID almacenId;

    public RequisicionAutomaticaActivaId() {}

    public RequisicionAutomaticaActivaId(UUID productoId, UUID almacenId) {
        this.productoId = productoId;
        this.almacenId = almacenId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RequisicionAutomaticaActivaId that)) return false;
        return Objects.equals(productoId, that.productoId) && Objects.equals(almacenId, that.almacenId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productoId, almacenId);
    }
}
