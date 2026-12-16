package com.techsupply.erp.shared.concurrency;
import jakarta.persistence.*;
@Entity
@Table(name="nexus_bloqueo_proceso")
public class BloqueoProceso {
 @Id @Column(length=40) private String clave;
 protected BloqueoProceso() {}
 public BloqueoProceso(String clave){this.clave=clave;}
 public String getClave(){return clave;}
}
