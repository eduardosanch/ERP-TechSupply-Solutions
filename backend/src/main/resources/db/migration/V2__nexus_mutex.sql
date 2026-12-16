-- Evolución opcional PostgreSQL; en local Hibernate crea la entidad y el fixture la inicializa.
CREATE TABLE IF NOT EXISTS nexus_bloqueo_proceso (clave VARCHAR(40) PRIMARY KEY);
INSERT INTO nexus_bloqueo_proceso(clave) VALUES ('NOMINA') ON CONFLICT DO NOTHING;
