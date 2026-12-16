# Vista de despliegue

1. Navegador → Vite en `127.0.0.1:5174` para React.
2. Vite → Spring Boot en `127.0.0.1:8082` mediante proxy `/api`, `/v3` y `/swagger-ui`.
3. Spring Data JPA → JDBC/TCP → PostgreSQL en `127.0.0.1:5433`, base `nexus`.

PostgreSQL corre como proceso separado, mediante `scripts/postgres.sh` o el servicio de `compose.yaml`. La instalación nativa mantiene datos en `backend/data/postgres/`; Docker en su volumen persistente. No utilizar ambas alternativas sobre el mismo puerto. Flyway administra las migraciones y Hibernate valida el esquema.

El [diagrama local](../../diagramas/despliegue/01-local.puml) describe esta topología. El [objetivo](../../diagramas/despliegue/02-objetivo.puml) añade proxy HTTPS y una base administrada para despliegue remoto; esa infraestructura remota no se considera desplegada.

La [guía PostgreSQL](../postgresql.md) explica credenciales, copia de datos H2 y respaldos. Los servicios locales se ligan a loopback. Las metas de disponibilidad y concurrencia requieren mediciones e infraestructura específicas.
