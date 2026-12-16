# Pruebas sobre PostgreSQL

Fecha: 16 de diciembre de 2026. Java 21, Spring Boot 3.4.4 y **PostgreSQL 19.0 instalado localmente**. Las pruebas de integración ejecutan Flyway y Hibernate validate sobre esquemas aislados de `nexus_test`; no utilizan H2.

## Resultado

- **120 pruebas aprobadas**, 0 fallos, 0 errores y 0 omitidas.
- Cobertura de líneas: **73.96%**; instrucciones: 69.48%; ramas: 47.65%.
- Ensayo de transferencia H2 → PostgreSQL: **550 filas** verificadas por tabla, con commit único y archivo de origen conservado.
- La instancia nativa se inicia mediante el script local; también se entrega Compose con PostgreSQL 17. La imagen Docker no se ejecutó en este equipo porque Docker no estaba iniciado.

Evidencia: [pruebas-java.json](evidencia/pruebas-java.json). Reportes completos regenerables en `backend/target/surefire-reports` y `backend/target/site/jacoco`.

## Escenarios verificados

Autenticación y permisos; catálogo comercial filtrado por cliente; reserva idempotente; despacho y factura atómicos; rollback por fallo contable; recepción de compra idempotente; cálculo, confirmación y pago de nómina; 23 consultas de módulos y reportes; PDF/CSV; OpenAPI. Las nuevas pruebas PostgreSQL comprueban tipo JSONB, rechazo de una FK inexistente y dos ventas simultáneas que no pueden reservar las mismas unidades. Se conservan las pruebas unitarias de servicios y componentes transversales.

## Ajustes de compatibilidad

V3 permite los tipos de DocumentoOrigen usados por los servicios y agrega la columna de justificación de requisiciones. Las consultas nativas de reportes tipan parámetros UUID nulos con CAST para que PostgreSQL pueda resolverlos. Las migraciones V1/V2 permanecen inmutables. Los datos de demostración son opcionales y no se cargan durante la transferencia de un archivo existente.

## Repetición y límites

Iniciar PostgreSQL, crear una base dedicada `nexus_test` y ejecutar `./scripts/verificar.sh`. Configurar TEST_DB_URL, TEST_DB_USER y TEST_DB_PASSWORD si la base se encuentra en otro servidor. Cada ejecución crea un esquema aislado y lo conserva para inspección. No usar una base operativa para pruebas.

No se certifican disponibilidad, capacidad para 200 usuarios, seguridad productiva ni validez fiscal. Las capacidades funcionales parciales siguen identificadas en los casos de uso.
