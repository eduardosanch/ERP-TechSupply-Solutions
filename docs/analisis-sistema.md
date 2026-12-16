# Análisis del sistema y alcance

TechSupply Nexus integra seguridad, catálogos, compras, inventario, ventas, contabilidad, personas y reportes para una distribuidora TI con tres sedes.

## Necesidades y respuesta de diseño

- **Información fragmentada:** los módulos comparten datos operativos y ofrecen consultas consolidadas.
- **Consistencia comercial:** la confirmación reserva existencias y crédito; el despacho coordina salida, remisión, factura y asiento.
- **Trazabilidad:** los documentos operativos se vinculan a sus registros contables y eventos de auditoría.
- **Control de acceso:** el backend comprueba permisos, sede y propiedad de los datos del cliente.
- **Gestión de personas:** historiales por vigencia, asistencia, vacaciones y nómina integrada.
- **Ejecución accesible:** almacenamiento H2 embebido y datos de demostración sin configuración de servicios externos.

## Organización técnica

Los paquetes se agrupan por dominio. La capa `nexus.application` define los casos de uso coordinados mediante puertos y servicios. `StockAlmacen` encapsula las operaciones de reservar, liberar y despachar. `NominaLockPort` abstrae el bloqueo de generación de nómina y su adaptador JPA conserva el lock durante la transacción.

La documentación comprende requisitos, entrevistas simuladas, procesos, casos de uso, vistas 4+1, componentes, decisiones arquitectónicas y manuales. Los diagramas SVG y PNG se obtienen de las fuentes PlantUML.

El [inventario del proyecto](inventario-proyecto.json) enumera los archivos documentales y fuentes con sus hashes. Excluye credenciales, datos de ejecución, dependencias y compilados. El [catálogo de código](catalogo-codigo.md) permite localizar las responsabilidades Java.

Las pruebas verifican los escenarios descritos en el reporte de ejecución. Las limitaciones funcionales, fiscales y de infraestructura se mantienen explícitas en la trazabilidad; no se consideran verificadas capacidades que solo están diseñadas.
