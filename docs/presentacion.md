# Guion de presentación y defensa del diseño

Duración sugerida: 12–15 minutos.

1. **Problema (1 min).** La distribuidora tiene información fragmentada y procesos que cambian de sistema. Mostrar la tabla AS-IS/TO-BE.
2. **Propuesta Nexus (2 min).** Explicar navegación por operación, implementación local y nueva frontera transaccional. Mostrar cómo las clases y los servicios implementan esas responsabilidades.
3. **Arquitectura 4+1 (3 min).** Abrir capas, clases de orquestación, secuencia de despacho y despliegue local. Señalar la misma operación en las cuatro vistas y el caso de uso NX-01.
4. **Demostración (4 min).** Entrar como admin, crear pedido, mostrar reserva, despachar y facturar en un paso. Consultar factura, póliza y tablero. Mostrar la ruta Personas y reportes integrados.
5. **Calidad (2 min).** Mostrar prueba de reintento y rollback con almacenamiento H2 real. Explicar diferencia entre tests aprobados, cobertura medida y metas de carga no verificadas.
6. **Evolución (1 min).** Devoluciones completas, worker externo, endurecimiento de despliegue y validación sobre PostgreSQL. Explicar por qué no se presentan como terminados.

Preguntas de defensa:

- ¿Por qué un puerto de aplicación? Separa la intención de negocio de la coordinación concreta y permite probar la frontera.
- ¿Por qué no una transacción por pantalla? Una pantalla no define consistencia: la operación puede atravesar módulos.
- ¿Qué ocurre si falla la factura? La transacción exterior revierte remisión, stock, reserva y asiento.
- ¿Qué cambia en un reintento? Se verifica autorización y se recuperan documentos existentes por orden.
- ¿Por qué datos locales? Permiten evaluar sin infraestructura; no demuestran disponibilidad ni concurrencia productivas.
- ¿Cómo concuerda UML con Java? Los atributos de los diagramas por módulo se obtuvieron de las clases finales y existe un mapa con enlaces al código.

Lección principal: el diseño del sistema debe expresar responsabilidades y comportamiento observable, además de apariencia. Las correcciones de transacción y acceso deben acompañarse de pruebas, no solo de diagramas.
