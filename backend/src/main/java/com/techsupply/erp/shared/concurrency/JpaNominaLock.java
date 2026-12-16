package com.techsupply.erp.shared.concurrency;
import jakarta.persistence.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
/** Adaptador portable: el lock de fila dura hasta el commit/rollback del caso de uso. */
@Component
public class JpaNominaLock implements NominaLockPort {
 private final EntityManager em;
 public JpaNominaLock(EntityManager em){this.em=em;}
 @Override @Transactional
 public void bloquearGeneracion(){
  if(em.find(BloqueoProceso.class,"NOMINA",LockModeType.PESSIMISTIC_WRITE)==null)throw new IllegalStateException("Falta inicializar el mutex de nómina");
 }
}
