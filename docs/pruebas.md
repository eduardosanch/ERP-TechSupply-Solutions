# Plan y reporte de pruebas

Fecha: **16 de diciembre de 2026**. Backend de Nexus con Spring Boot 3.4.4; pruebas ejecutadas en **Java 21**. Persistencia de integración: H2 en memoria, independiente del archivo utilizado por la demo.

## Resultado medido

- **118 tests ejecutados; 0 fallos, 0 errores, 0 omitidos.**
- **73.91% de cobertura de líneas** (3,798 cubiertas de 5,139).
- 69.50% de instrucciones y 47.65% de ramas; no se presenta el porcentaje de líneas como cobertura de decisiones.
- React: compilación TypeScript y build Vite correctos.
- UML: 43 fuentes renderizadas correctamente a SVG y PNG; inspección visual de clases, despliegue y secuencia del flujo nuevo.
- Recorrido manual en navegador: login → pedido confirmado → despacho y factura → tablero actualizado.

Evidencia versionable resumida: [pruebas-java.json](evidencia/pruebas-java.json). Reportes completos regenerables: `backend/target/surefire-reports` y `backend/target/site/jacoco/index.html`; se excluyen compilados y logs de Git.

## Casos de integración nuevos

| Prueba | Riesgo que verifica | Resultado |
|---|---|---|
| authenticacionYContextoLocal | API sin token y contexto con datos reales | Aprobada |
| despachoFacturaReintentoNoDuplica | Doble salida/factura al repetir despacho | Aprobada |
| falloContableRevierteDespachoCompleto | Stock/remisión persistidos aunque falla la factura | Aprobada |
| claveOrdenIdempotenteYConflicto | Duplicación de una orden ante reintento compatible | Aprobada para recuperación; conflictos también tienen pruebas unitarias de servicio |
| clienteSoloVeSuContextoYNoDespacha | Exposición de otros clientes y despacho no autorizado | Aprobada |
| inventarioInicialYCuentasDisponibles | Datos locales insuficientes para operar | Aprobada |
| consultasDeTodosLosModulosYReportesSinErrores | Incompatibilidades JDBC/SQL con H2 | Aprobada; recorre 23 consultas |
| exportacionesPdfYCsvValidas | Dependencia PDF ausente o respuesta inválida | Aprobada; encabezado PDF y descarga CSV |
| compraRecepcionIdempotenteYCxp | Recepción repetida y stock duplicado | Aprobada; alta, aprobación, OC y recepción sobre H2 |
| nominaCalculadaConfirmadaYPagadaEnDatosLocales | Nómina que no puede operar en local o pago duplicado | Aprobada; cálculo, confirmación, pago y recuperación |
| contratoOpenApiIncluyeNuevaFrontera | Contrato API desalineado con fachada nueva | Aprobada; exporta contrato de la aplicación |

La suite también comprende pruebas de servicios, validación, JWT, autorización, CRUD, contabilidad, compras, inventario, ventas, RRHH, reportes y outbox.

## Defectos detectados y corregidos

1. Consultas de repositorio faltantes impedían compilar RRHH: se declararon superposición y vigencias.
2. `ON CONFLICT (columnas)` de PostgreSQL impedía reservar stock en H2: sintaxis adaptada al perfil compatible.
3. `pg_advisory_xact_lock` impedía calcular nómina local: reemplazado por `NominaLockPort` y lock de fila portable en `JpaNominaLock`.
4. UUID binarios de consultas nativas de H2 rompían rentabilidad: conversión explícita mediante `JdbcValues`.
5. Libro mayor intentaba ordenar una lista inmutable vacía: copia mutable antes de ordenar.
6. Pago de nómina tenía transacción independiente: ahora comparte commit con estado y asiento.
7. Despacho y factura podían quedar separados: fachada Nexus los hace atómicos y recuperables.
8. JDK predeterminado más reciente era incompatible con instrumentación JaCoCo: ejecución de tests con el JDK 21 requerido; scripts seleccionan esa versión en macOS.

## Plan de regresión y límites

Para repetir: `./scripts/verificar.sh` desde la carpeta del proyecto. Probar manualmente perfiles distintos, un pedido sin stock, una cuenta contable inactiva y un periodo cerrado. Para validar PostgreSQL, ejecutar una suite específica sobre ese motor: el resultado H2 no demuestra equivalencia completa de locks ni SQL.

No se ejecutó una prueba de carga con 200 usuarios ni una medición sostenida de disponibilidad. Tampoco se certifica seguridad, exactitud fiscal o cumplimiento integral del alcance funcional. La cobertura de líneas supera el mínimo técnico del enunciado, pero no la meta excelente de 80% de la rúbrica. La cobertura funcional se describe por caso de uso, no se deduce de JaCoCo.
