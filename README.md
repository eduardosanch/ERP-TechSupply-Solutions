# TechSupply Solutions · Nexus ERP

Sistema de gestión empresarial para una distribuidora de componentes electrónicos y suministros de TI. Integra compras, inventario, ventas, finanzas y recursos humanos en una plataforma web con control de acceso y trazabilidad.

Desarrollado con **Java 21 + Spring Boot** y **React + TypeScript**, utiliza **PostgreSQL** como base de datos, con migraciones Flyway y datos persistentes.

![Centro de operaciones de TechSupply Nexus]

## Funcionalidades

| Área | Capacidades |
|---|---|
| Seguridad | Inicio de sesión con JWT, contraseñas BCrypt, roles, permisos y bitácora |
| Catálogos | Productos, categorías, proveedores, clientes, sedes, departamentos, almacenes y rutas |
| Compras | Requisiciones, aprobación presupuestaria, órdenes, recepción de mercancía y cuentas por pagar |
| Inventario | Existencias físicas y reservadas, movimientos, conteos, ajustes, alertas y análisis ABC |
| Ventas | Cotizaciones, pedidos, reserva de existencias y crédito, remisiones, facturas y cobros |
| Finanzas | Cuentas, periodos, presupuestos, asientos, balanza, libro mayor y estados financieros |
| Personas | Expedientes, historial laboral, asistencia, vacaciones y nómina |
| Inteligencia | Indicadores operativos, rentabilidad y exportaciones PDF/CSV |

El **flujo comercial** permite despachar y facturar un pedido en una sola transacción. Si falla un paso, se revierten los cambios de esa operación. Los reintentos sobre un despacho completado recuperan sus documentos sin duplicar la salida de inventario ni la factura.

## Tecnologías

| Capa | Tecnologías |
|---|---|
| Frontend | React 19, TypeScript, Vite, Tailwind CSS, React Router y Axios |
| Backend | Java 21, Spring Boot, Spring MVC y Spring Data JPA |
| Seguridad | Spring Security, JWT y BCrypt |
| Persistencia | PostgreSQL y Flyway |
| API | OpenAPI y Swagger UI |
| Documentos | OpenPDF y exportación CSV |
| Pruebas | JUnit, Mockito, MockMvc y JaCoCo |
| Diseño | UML con PlantUML y modelo arquitectónico 4+1 |

## Requisitos

- JDK **21**, con `JAVA_HOME` y `PATH` configurados.
- Maven **3.9 o superior**.
- Node.js **20.19 o superior** y npm.
- PostgreSQL instalado, o Docker con Compose para el servicio de base de datos.
- Acceso a internet para descargar dependencias durante la primera instalación.

PostgreSQL puede ejecutarse localmente; no requiere una cuenta cloud. Copia `.env.example` como `.env` para configurar la conexión.

## Instalación y ejecución

Clona este repositorio o descarga su contenido y abre una terminal en su carpeta raíz. Los comandos siguientes suponen que allí se encuentran `backend/` y `frontend/`.

### 0. Iniciar PostgreSQL

```bash
cp .env.example .env
./scripts/postgres.sh start
```

El script utiliza PostgreSQL instalado y crea una instancia propia en `127.0.0.1:5433`. Como alternativa, usa `docker compose up -d postgres` en lugar del script. Consulta la [guía de PostgreSQL](docs/postgresql.md), incluida la transferencia de datos H2 antes del primer arranque si tienes datos que conservar.

### 1. Iniciar el backend

```bash
cd backend
mvn spring-boot:run
```

La API estará disponible en `http://127.0.0.1:8082`.

En macOS o Linux también puedes ejecutar, desde la raíz:

```bash
./scripts/backend.sh
```

En macOS, el script selecciona el JDK 21 instalado.

### 2. Iniciar el frontend

En una segunda terminal, desde la raíz:

```bash
cd frontend
npm ci
npm run dev
```

Abre **[http://127.0.0.1:5174](http://127.0.0.1:5174)**. Mantén ambos procesos activos durante la demostración.

### 3. Acceder

| Usuario | Perfil |
|---|---|
| `admin` | Administración y recorrido completo |
| `compras` | Abastecimiento |
| `almacen` | Operación de inventario y despacho |
| `ventas` | Gestión comercial |
| `contador` | Finanzas y reportes |
| `rrhh` | Gestión de personas |
| `direccion` | Consulta e indicadores |
| `cliente` | Pedidos y contexto comercial propio |

**Contraseña de demostración para todos los usuarios:** `Nexus2026!`.

Las cuentas y el secreto predeterminado de firma son exclusivos del entorno de demostración. Un despliegue público requiere configurar credenciales y seguridad propias.

## Datos locales

El primer arranque prepara sedes, un almacén, proveedores, clientes, productos con existencias, empleados, cuentas contables, periodos y presupuestos.

Los cambios se guardan en la base PostgreSQL `nexus`. La instancia nativa utiliza `backend/data/postgres/`; Docker utiliza el volumen `postgres_data`. Los datos se conservan entre reinicios.

Para detener la instancia nativa: `./scripts/postgres.sh stop`. Utiliza `pg_dump` para respaldos lógicos. No elimines el directorio o volumen de PostgreSQL para reiniciar la aplicación.

La [herramienta de migración](docs/postgresql.md#transferir-los-datos-h2-existentes) permite transferir datos desde H2 conservando el archivo de origen. Los secretos y nuevos datos de ejecución se excluyen mediante `.gitignore`.

## Recorrido de demostración

1. Inicia sesión con `admin` y revisa el **Centro de operaciones**.
2. En **Flujo comercial**, selecciona **Nuevo pedido**.
3. Elige cliente, almacén y productos; confirma el pedido.
4. Consulta la reserva: se comprometen existencias y crédito sin descontar el stock físico.
5. Selecciona **Despachar y facturar** para registrar salida, remisión, factura y asiento contable.
6. Revisa la factura en **Ventas y pedidos**, registra un cobro y consulta **Finanzas**.
7. Explora compras, conteos, asistencia, vacaciones, nómina y reportes.

![Pedido despachado desde el flujo comercial]
## Arquitectura y diseño

El sistema utiliza un **monolito modular**, organizado por dominio, con una capa de aplicación que coordina operaciones entre módulos.

```text
React / TypeScript
        ↓ HTTP + JWT
API REST / Spring MVC
        ↓
Casos de uso y servicios de negocio
        ↓
Repositorios / Spring Data JPA
        ↓
Persistencia / PostgreSQL
```

La documentación sigue el modelo **4+1**: vistas lógica, de procesos, de implementación y de despliegue, unificadas mediante casos de uso. Incluye **54 casos de uso** y **43 diagramas** con fuentes `.puml` y representaciones SVG/PNG.

- [Documento de arquitectura — SAD](docs/04-arquitectura/sad.md).
- [Decisiones arquitectónicas — ADR](docs/04-arquitectura/adr.md).
- [Índice de diagramas UML](diagramas/README.md).
- [Clases y correspondencia con Java](docs/02-vistas/mapa-clases-codigo.md).
- [Componentes reutilizables](docs/03-componentes/componentes.md).

El [atlas visual](diagramas/index.html) puede abrirse localmente en un navegador; GitHub muestra el código fuente de ese archivo HTML.

## API

Con el backend iniciado:

| Recurso | Dirección |
|---|---|
| Base de la API | `http://127.0.0.1:8082/api/v1` |
| Swagger UI | [Explorar endpoints](http://127.0.0.1:8082/swagger-ui/index.html) |
| OpenAPI | [Consultar contrato vivo](http://127.0.0.1:8082/v3/api-docs) |
| Estado del servicio | [Health](http://127.0.0.1:8082/actuator/health) |

El inicio de sesión se realiza mediante `POST /api/v1/auth/login`. Las solicitudes protegidas utilizan `Authorization: Bearer <accessToken>`.

Consulta la [guía de API](api/README.md) y el [contrato OpenAPI incluido](api/openapi.json) para conocer campos, rutas y ejemplos.

## Pruebas y compilación

Desde la raíz del repositorio:

```bash
# Pruebas Java sobre una base PostgreSQL dedicada y reporte de cobertura
# Crear nexus_test antes de ejecutar; ver docs/postgresql.md
mvn -f backend/pom.xml verify

# Comprobación TypeScript y build de React
npm --prefix frontend run build
```

En macOS o Linux puedes ejecutar ambas comprobaciones con:

```bash
./scripts/verificar.sh
```

El script presupone que PostgreSQL está iniciado, la base `nexus_test` existe y las dependencias del frontend están instaladas. Los tests crean esquemas aislados; no usan la base operativa.

La ejecución documentada del **16 de diciembre de 2026** registró **120 pruebas aprobadas**, sin fallos ni errores, y **73.96% de cobertura de líneas**. Consulta el [reporte de pruebas](docs/pruebas.md) y su [evidencia](docs/evidencia/pruebas-java.json).

Los reportes regenerados se encuentran en `backend/target/surefire-reports/` y `backend/target/site/jacoco/index.html`. Los artefactos de compilación se generan en `backend/target/` y `frontend/dist/`.

Para generar los SVG con una instalación de PlantUML:

```bash
PLANTUML_JAR=/ruta/plantuml.jar ./scripts/diagramas.sh
```

## Estructura del repositorio

```text
.
├── backend/       API Java, dominio, servicios, persistencia y pruebas
├── frontend/      Interfaz React, formularios y clientes HTTP
├── api/           Contrato OpenAPI y ejemplos
├── diagramas/     Fuentes PlantUML, SVG, PNG y atlas visual
├── docs/          Requisitos, arquitectura, manuales y evidencias
├── scripts/       PostgreSQL, migración, arranque y verificación
├── tools/         Transferencia transaccional H2 → PostgreSQL
├── compose.yaml   Servicio PostgreSQL para Docker
├── .env.example   Variables de desarrollo
└── README.md
```

## Documentación

| Documento | Contenido |
|---|---|
| [Índice general](docs/README.md) | Ruta de lectura de la documentación |
| [Propuesta de software](docs/propuesta.md) | Objetivo y solución de diseño |
| [Especificación de requisitos](docs/01-requisitos/srs.md) | Requisitos y criterios de aceptación |
| [Casos de uso](docs/01-requisitos/casos-de-uso.md) | Escenarios, reglas y límites |
| [Trazabilidad](docs/trazabilidad.md) | Relación entre requisitos, código y pruebas |
| [PostgreSQL y migración](docs/postgresql.md) | Configuración, transferencia, pruebas y respaldos |
| [Manual técnico](docs/manual-tecnico.md) | Instalación, configuración y mantenimiento |
| [Manual de usuario](docs/manual-usuario.md) | Procedimientos por módulo y capturas |
| [Guion de presentación](docs/presentacion.md) | Recorrido de demostración y defensa del diseño |

## Alcance

La implementación es académica. Las facturas, los cálculos de nómina y los reportes fiscales no constituyen documentos certificados ni realizan operaciones con servicios fiscales o bancarios externos.

Las devoluciones completas, los canales externos de notificación y algunas automatizaciones permanecen identificados como capacidades parciales o previstas. El estado de cada escenario está documentado en los casos de uso. Las pruebas locales no acreditan por sí solas disponibilidad productiva ni capacidad para 200 usuarios simultáneos.

## Documentos PDF

La [carpeta de entregables PDF](output/pdf/README.md) contiene la documentación consolidada, los manuales de usuario y técnico y la presentación. Las fuentes Markdown y PlantUML siguen disponibles para edición.
