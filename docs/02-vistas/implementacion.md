# Vista de implementación

```text
variante-nexus/
├── backend/                          Java 21 / Maven
│   ├── src/main/java/com/techsupply/erp/
│   │   ├── nexus/api/                Contrato HTTP nuevo
│   │   ├── nexus/application/        Puerto, fachada, resultado y proyección
│   │   ├── nexus/local/              Fixture y política de permisos de demo
│   │   ├── seguridad/maestra/...     Módulos con api, domain, service, repository
│   │   └── shared/                   Seguridad, auditoría, validación, CRUD, outbox
│   ├── src/main/resources/           Perfiles local y postgres; SQL de referencia
│   └── src/test/java/                Tests de servicios e integración Nexus
├── frontend/src/                     React / TypeScript
│   ├── components/Layout.tsx         Workspace y navegación
│   ├── pages/OperacionesPage.tsx     Flujo comercial nuevo
│   ├── pages/DashboardPage.tsx       KPI y atención a inventario
│   ├── pages/*                      Formularios especializados por módulo
│   ├── api/                          Contratos e interceptor Axios
│   └── context/AuthContext.tsx       Sesión y permisos
├── diagramas/                        .puml editables y .svg
├── api/                              OpenAPI y ejemplos
├── docs/                             Análisis, vistas, requisitos y manuales
└── scripts/                          Arranque, pruebas y render de diagramas
```

La carpeta es autónoma: sus imports y builds no dependen de `../frontend` ni `../backend`. Los paquetes `com.techsupply.erp` agrupan las responsabilidades de dominio. La capa `nexus` introduce un límite nuevo verificable. No hay runtime Python en la entrega.

Los recursos React se construyen con Vite; el backend se empaqueta con Maven. Flyway materializa y evoluciona el esquema PostgreSQL y `LocalDemoData` inicializa datos solo si no existen usuarios. Los archivos generados de datos, dependencias y compilación están excluidos de Git.
