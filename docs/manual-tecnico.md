# Manual técnico

## Ambiente y arranque

JDK 21, Maven 3.9+, Node 20.19+ y npm. En macOS `scripts/backend.sh` selecciona Java 21; en otro sistema configura `JAVA_HOME` y `PATH` apuntando al JDK 21 antes de ejecutar Maven. La versión predeterminada de Java de otras herramientas puede ser distinta.

Desde `variante-nexus/`, ejecutar `./scripts/backend.sh`. En otra terminal, `cd frontend`, `npm ci`, `npm run dev`. React abre el puerto 5174 y la API usa 8082. No hay secretos ni credenciales de servicios externos necesarios para el perfil local. Si un puerto está ocupado, detener la otra instancia; si cambia el puerto API, ajustar el proxy de Vite.

El fixture `LocalDemoData` crea un conjunto consistente la primera vez que no encuentra usuarios. H2 se guarda en `backend/data/nexus.mv.db`. Después de cargar, el contenido permanece entre reinicios. Si inicia el siguiente año, crear periodos y presupuestos del año correspondiente desde Finanzas; el seed no sobreescribe una instalación existente.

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
| `application.yml` | Perfil local por defecto, API en loopback:8082, JWT de demo |
| `application-local.yml` | H2 archivo, modo PostgreSQL, generación local del esquema |
| `application-postgres.yml` | Perfil opcional, credenciales externas y migraciones |
| `PORT` | Puerto API; actualizar proxy Vite si se cambia |
| `JWT_SECRET` | Secreto de firma; el valor incluido es exclusivo de demo |
| `VITE_API_URL` | Base de la API en compilación React; predeterminado `/api/v1` |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Solo perfil PostgreSQL opcional |

El esquema SQL PostgreSQL se mantiene en `backend/src/main/resources/db/migration/V1__schema.sql`. No se ejecuta en la demo H2. La estructura local proviene de entidades JPA; no se afirma igualdad de todas las restricciones SQL entre motores.

## API

Swagger está en `/swagger-ui/index.html` y OpenAPI en `/v3/api-docs`. Iniciar sesión con `/api/v1/auth/login`, copiar `accessToken` y usar `Authorization: Bearer <token>`. Las operaciones de venta y recepción utilizan claves idempotentes en el cuerpo. La nueva fachada recupera el efecto por identidad de la orden.

La proyección `/api/v1/nexus/contexto-comercial` no entrega otros clientes a un principal B2B. `/api/v1/nexus/despachos` exige permisos de remisión y factura y conserva la comprobación de sede en recuperaciones.

## Respaldo, reinicio y extensión

Detener el backend antes de copiar `backend/data/`. Para empezar otra demostración, **mover** esa carpeta a una copia de respaldo y volver a iniciar. No se ofrece una ruta HTTP de borrado global.

Para extender un módulo, definir DTO con Bean Validation, una operación de servicio con reglas y alcance, repositorios y pruebas. Si atraviesa varios módulos y requiere atomicidad, introducir un puerto de aplicación y un coordinador transaccional como el ejemplo Nexus. Actualizar diagrama de clases, caso de uso, API y trazabilidad en el mismo cambio.

No se deben introducir llamadas externas dentro de una transacción de stock/contabilidad. La evolución hacia notificaciones confiables requiere completar worker, reclamación, lease y política de reintentos; los métodos de OutboxService son una base, no la evidencia de un consumidor ejecutándose.

## Verificación

`./scripts/verificar.sh` ejecuta Maven y compila React. Los resultados están en `backend/target/surefire-reports` y `backend/target/site/jacoco`. La versión Java 21 evita incompatibilidades de JaCoCo/Mockito observadas con el JDK predeterminado más reciente del equipo. El reporte de ejecución de la entrega documenta lo que efectivamente pasó.
