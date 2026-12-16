# PostgreSQL: instalación, datos y operación

PostgreSQL es la persistencia predeterminada. La aplicación utiliza Flyway para crear/evolucionar el esquema y Hibernate en `ddl-auto: validate` para comprobarlo; Hibernate no crea ni altera tablas de producción.

## Arranque local con PostgreSQL instalado

Se requieren `initdb`, `pg_ctl`, `psql` y `createdb` en PATH. Desde la raíz:

```bash
cp .env.example .env
./scripts/postgres.sh start
./scripts/backend.sh
```

En otra terminal: `cd frontend`, `npm ci`, `npm run dev`.

El script crea una instancia propia en `backend/data/postgres/`, ligada a `127.0.0.1:5433`, con las bases `nexus` y `nexus_test`. No modifica instalaciones del sistema ni bases existentes. La autenticación TCP usa SCRAM; el socket Unix reside en el directorio privado del clúster. El usuario de desarrollo es propietario de esta instancia de demostración.

```bash
./scripts/postgres.sh status
./scripts/postgres.sh stop
```

Las credenciales iniciales se toman de `.env` al crear el clúster. Cambiar posteriormente el archivo no cambia automáticamente las credenciales ya registradas en PostgreSQL.

## Alternativa con Docker

Usa esta opción en lugar de la instancia nativa, para no ocupar el mismo puerto:

```bash
cp .env.example .env
docker compose up -d postgres
# Crear la base de pruebas una sola vez:
docker compose exec postgres createdb -U nexus nexus_test
./scripts/backend.sh
```

El servicio publica solo loopback y conserva los datos en el volumen `postgres_data`. `docker compose down` detiene el servicio conservando el volumen. No elimines el volumen si necesitas sus datos.

## Configuración

| Variable | Predeterminado de desarrollo | Propósito |
|---|---|---|
| DB_URL | jdbc:postgresql://127.0.0.1:5433/nexus | Conexión de aplicación |
| DB_USER | nexus | Usuario de conexión |
| DB_PASSWORD | nexus_local_demo | Contraseña de desarrollo |
| POSTGRES_PORT | 5433 | Puerto de la instancia local |
| DEMO_DATA_ENABLED | true | Cargar usuarios y catálogos de ejemplo en una base sin usuarios |
| TEST_DB_URL | jdbc:postgresql://127.0.0.1:5433/nexus_test | Base dedicada para pruebas |
| TEST_DB_USER / TEST_DB_PASSWORD | Credenciales locales de desarrollo | Acceso de pruebas |
| JWT_SECRET | Valor exclusivo de demostración | Firma de sesión |

Spring carga `.env` desde la raíz cuando se ejecuta el backend desde `backend/`; también admite variables del entorno. Para un servidor existente, configurar su URL/usuario/contraseña. El perfil `postgres` es el predeterminado; `local` utiliza también PostgreSQL.

En producción, desactivar los datos de demostración (`DEMO_DATA_ENABLED=false`), configurar un secreto JWT propio, usar credenciales de aplicación con permisos limitados y disponer de respaldos/TLS. No apuntar las pruebas a la base operativa.

## Migraciones

- V1: tablas, claves foráneas, restricciones e índices del dominio.
- V2: mutex de generación de nómina.
- V3: tipos de documento de las operaciones y columna `justificacion` de requisiciones.

Flyway aplica solo migraciones pendientes y valida sus checksums. No activar `baseline-on-migrate` para ocultar diferencias de un esquema existente. Una base con tablas ajenas o sin historial de migración requiere una revisión previa.

## Transferir los datos H2 existentes

El backend utiliza PostgreSQL; H2 se conserva únicamente como dependencia de la herramienta de lectura para esta transferencia.

1. Detener la aplicación que escriba el archivo H2 y crear una copia de respaldo consistente.
2. Iniciar PostgreSQL con una base de destino vacía. No iniciar todavía el backend con datos de demostración.
3. Configurar `DB_URL`, `DB_USER` y `DB_PASSWORD` en `.env`.
4. Ejecutar desde la raíz:

```bash
./scripts/migrar-h2.sh /ruta/absoluta/nexus.mv.db
```

La herramienta aplica Flyway, abre H2 en modo de solo lectura, comprueba que el destino esté vacío, ordena las inserciones por dependencias y conserva UUID, relaciones, hashes de contraseña e historial. Verifica conteos por tabla y confirma la copia en una sola transacción. Si falla un registro o restricción, revierte la transferencia; las tablas creadas por Flyway permanecen listas para revisar/reintentar. No hace mezclas, sobrescrituras ni borra el archivo de origen.

Para la copia se necesita espacio adicional. Los archivos H2 ya existentes se conservan como respaldo; no los elimines hasta verificar el resultado y contar con un respaldo PostgreSQL.

## Pruebas y respaldos

`./scripts/verificar.sh` utiliza `nexus_test`. Los tests de contexto/integración crean un esquema único por ejecución, ejecutan Flyway y validan los flujos sobre PostgreSQL real. Los esquemas de prueba se conservan para inspección y pueden eliminarse administrativamente cuando ya no sean necesarios.

Para un respaldo lógico, usar `pg_dump` sobre `nexus`; para restauración, `pg_restore` en una base nueva. Configura las credenciales mediante un archivo `.pgpass` con permisos restringidos o las variables apropiadas del cliente. Un archivo H2 no es un respaldo de nuevas operaciones realizadas en PostgreSQL.
