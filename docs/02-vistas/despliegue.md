# Vista de despliegue

La topología entregada es **local**, de una sola instancia:

1. Navegador → Vite en `127.0.0.1:5174` para la SPA React.
2. Vite → Spring Boot en `127.0.0.1:8082` mediante proxy `/api`, `/v3` y `/swagger-ui`.
3. Spring Data → H2 embebido → `backend/data/nexus.mv.db`.

H2 no necesita proceso independiente ni cuenta cloud. No abrir dos JVM sobre el mismo archivo. Para respaldar, detener el backend y copiar toda la carpeta de datos. Para una demo nueva, detenerlo y mover esa carpeta a otra ubicación; el siguiente arranque la recrea.

El diagrama [local](../../diagramas/despliegue/01-local.puml) describe lo implementado. El [objetivo](../../diagramas/despliegue/02-objetivo.puml) documenta evolución hacia proxy HTTPS, build estático y PostgreSQL. Este segundo escenario requiere secretos reales, política TLS, revisión de migraciones y pruebas específicas; no se declara desplegado.

La aplicación se liga a loopback para la demostración. Su configuración local de secreto y usuarios no se reutiliza en un despliegue público. Las metas de disponibilidad y concurrencia dependen de infraestructura y mediciones adicionales.
