# Manual técnico

## Ambiente y arranque

JDK 21, Maven 3.9+, Node 20.19+ y npm. En macOS `scripts/backend.sh` selecciona Java 21; en otro sistema configura `JAVA_HOME` y `PATH` apuntando al JDK 21 antes de ejecutar Maven. La versión predeterminada de Java de otras herramientas puede ser distinta.

Desde la raíz, copiar `.env.example` a `.env`, ejecutar `./scripts/postgres.sh start` (o `docker compose up -d postgres`) y después `./scripts/backend.sh`. En otra terminal, `cd frontend`, `npm ci`, `npm run dev`. React abre el puerto 5174 y la API usa 8082. La conexión usa DB_URL, DB_USER y DB_PASSWORD; los valores de demostración están en `.env.example`. Si un puerto está ocupado, detener la otra instancia; si cambia el puerto API, ajustar el proxy de Vite.

El fixture `LocalDemoData` crea un conjunto consistente la primera vez que no encuentra usuarios. PostgreSQL conserva los datos de la instancia nativa en `backend/data/postgres/`, o en el volumen Docker. Después de cargar, el contenido permanece entre reinicios. Si inicia el siguiente año, crear periodos y presupuestos del año correspondiente desde Finanzas; el seed no sobreescribe una instalación existente.

## Compilación y distribución

```bash
# Desde variante-nexus
npm --prefix frontend ci
npm --prefix frontend run build
mvn -f backend/pom.xml package
```

Al usar `java -jar`, ejecutarlo **desde `backend/`** para que los datos queden en la ruta documentada:

```bash
cd backend
java -jar target/techsupply-nexus-0.0.1-SNAPSHOT.jar
```

Para servir el build React localmente, usar un servidor estático con proxy `/api` hacia 8082. `npm run dev` ya proporciona el proxy en la demostración. `vite preview` por sí solo no define un despliegue de producción. La topología productiva del diagrama es una propuesta, no una instalación realizada.

## Configuración

| Archivo / variable | Uso |
|---|---|
| `application.yml` | Perfil postgres por defecto, API en loopback:8082, JWT de demo |
| `application-local.yml` | Configuración PostgreSQL para desarrollo local |
| `application-postgres.yml` | Conexión PostgreSQL, Flyway activo y validación Hibernate |
| `PORT` | Puerto API; actualizar proxy Vite si se cambia |
| `JWT_SECRET` | Secreto de firma; el valor incluido es exclusivo de demo |
| `VITE_API_URL` | Base de la API en compilación React; predeterminado `/api/v1` |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexión PostgreSQL de aplicación |

El esquema SQL PostgreSQL se mantiene en `backend/src/main/resources/db/migration/V1__schema.sql`. Flyway ejecuta V1..V3 y Hibernate valida las entidades contra las tablas. No usar ddl-auto:update para evolucionar el esquema.

## API

Swagger está en `/swagger-ui/index.html` y OpenAPI en `/v3/api-docs`. Iniciar sesión con `/api/v1/auth/login`, copiar `accessToken` y usar `Authorization: Bearer <token>`. Las operaciones de venta y recepción utilizan claves idempotentes en el cuerpo. La nueva fachada recupera el efecto por identidad de la orden.

La proyección `/api/v1/nexus/contexto-comercial` no entrega otros clientes a un principal B2B. `/api/v1/nexus/despachos` exige permisos de remisión y factura y conserva la comprobación de sede en recuperaciones.

## Respaldo, reinicio y extensión

Usar `pg_dump` para respaldos consistentes de PostgreSQL y restaurar en una base nueva. Los archivos H2 existentes se conservan como respaldo de la transferencia; no contienen las operaciones posteriores en PostgreSQL. No se ofrece una ruta HTTP de borrado global.

Para extender un módulo, definir DTO con Bean Validation, una operación de servicio con reglas y alcance, repositorios y pruebas. Si atraviesa varios módulos y requiere atomicidad, introducir un puerto de aplicación y un coordinador transaccional como el ejemplo Nexus. Actualizar diagrama de clases, caso de uso, API y trazabilidad en el mismo cambio.

No se deben introducir llamadas externas dentro de una transacción de stock/contabilidad. La evolución hacia notificaciones confiables requiere completar worker, reclamación, lease y política de reintentos; los métodos de OutboxService son una base, no la evidencia de un consumidor ejecutándose.

## Verificación

`./scripts/verificar.sh` ejecuta Maven y compila React. Los resultados están en `backend/target/surefire-reports` y `backend/target/site/jacoco`. La versión Java 21 evita incompatibilidades de JaCoCo/Mockito observadas con el JDK predeterminado más reciente del equipo. El reporte de ejecución de la entrega documenta lo que efectivamente pasó.

## PostgreSQL y datos existentes

Consultar la [guía de PostgreSQL](postgresql.md) para instalar, migrar H2, configurar una base de pruebas y respaldar. Las pruebas de integración requieren PostgreSQL real.
