package com.techsupply.erp.shared.concurrency;
/** Serialización de generación incluso cuando no existen nóminas previas. */
public interface NominaLockPort { void bloquearGeneracion(); }
