# Arquitectura Hexagonal y Patrones de Diseño Consolidados (`v1.0`)
## 1. Visión Arquitectónica General (M01–M15)
El sistema `ventas-tcsw` (`v1.0`) implementa **Arquitectura Hexagonal (Puertos y Adaptadores)**
para desacoplar las reglas del negocio de punto de venta respecto de las tecnologías de
presentación, transporte HTTP y almacenamiento relacional. Gracias a esta separación, **dos
clientes distintos** (la aplicación Web en **Angular 20 + Spring Boot REST** y el cliente de
escritorio en **Java Swing**) operan simultáneamente sobre el mismo núcleo de dominio y la misma
base de datos **PostgreSQL 16** sin duplicar invariantes.

```mermaid
flowchart LR
subgraph IN["Adaptadores Primarios (Entrada)"]
ANG["Cliente Web Angular 20\n(Nginx :4200 /api/)"] --> REST["API REST Spring Boot\n(Producto / Venta /Version)"]
SWING["Cliente Escritorio Swing\n(MainFrame + SwingWorker)"]
end
subgraph HEX["Núcleo Hexagonal (ventas.domain / application / ports)"]
PIN["Puertos de Entrada\n(RegistrarProductoUseCase,\nCrearVentaUseCase, ConfirmarVentaUseCase)"]
FAC["VentaFacade (Facade)\n+ Servicios de Aplicación"]
STR["PoliticaDescuento (Strategy)\nSinDescuento | DescuentoEstudiante"]
OBS["VentaObserver (Observer)\nActualizadorInventario | BitacoraVenta"]
DOM["Dominio Puro + Factories\nProducto, Venta, DetalleVenta,\nCliente, Dinero, VentaFactory"]
POUT["Puertos de Salida\n(ProductoRepository, VentaRepository)"]
end
subgraph OUT["Adaptadores Secundarios (Salida)"]
HIB["Hibernate ORM\n(ProductoHibernateRepository,\nVentaHibernateRepository)"]
JDBC["JDBC Transaccional\n(ProductoJdbcRepository,\nVentaJdbcRepository)"]
MEM["En Memoria\n(InMemory*Repository)"]
PG[("PostgreSQL 16\n(producto, venta, detalle_venta)")]
end
REST --> PIN
REST --> FAC
SWING --> PIN
SWING --> FAC
PIN --> FAC
FAC --> DOM
FAC --> STR
FAC --> OBS
FAC --> POUT
POUT --> HIB
POUT --> JDBC
POUT --> MEM
HIB --> PG
JDBC --> PG
```
---
## 2. Recorrido Transaccional de una Venta Extremo a Extremo
```mermaid
sequenceDiagram
actor U as Usuario (Angular o Swing)
participant A as Adaptador Primario (VentaRestController / VentaSwingController)
participant F as VentaFacade
participant VF as VentaFactory / DetalleVentaFactory
participant R as VentaHibernateRepository
participant DB as PostgreSQL 16
participant C as ConfirmarVentaService
participant O as VentaObserver (Bitacora / Inventario)
U->>A: Solicita registrar venta (cliente + partidas)
A->>F: procesarVentaCompleta(cliente, productos, cantidades)
F->>VF: crear(cliente) y agregarDetalle(producto, cantidad)
VF-->>F: Venta en estado CREADA (invariantes validadas)
F->>R: guardar(venta) [Transacción ACID]
alt Existencia insuficiente en producto
R->>DB: ROLLBACK
R-->>A: IllegalStateException ("Existencia insuficiente...")
A-->>U: 409 Conflict ProblemDetail (RFC 9457) / Alerta Swing
else Existencia suficiente
R->>DB: INSERT venta, detalle_venta + UPDATE producto SET existencia
DB-->>R: COMMIT exitoso
F->>C: confirmar(venta.id)
C->>R: guardar(venta PAGADA)
C->>O: alConfirmar(VentaConfirmada)
F-->>A: Venta confirmada con folio VNT-*
A-->>U: 201 Created VentaResponse / Confirmación Swing
end
```
--- 
## 3. Decisiones de Diseño, Patrones GoF y Consecuencias
| Patrón / Decisión | Clases en el Repositorio | Problema que Resuelve | Beneficios Obtenidos | Costos y Compensaciones Asumidas |
| :--- | :--- | :--- | :--- | :--- |
| **Arquitectura Hexagonal** | `ventas.domain`, `ventas.application`, `ventas.ports.*`, `ventas.adapters.*` | Evitar que SQL, Hibernate, Spring o Swing contaminen las reglas de negocio. | Reutilización real del núcleo entre Swing y REST; pruebas unitarias rápidas sin levantar servidor ni BD. | Mayor número de clases (DTOs, entidades ORM, mapeos e interfaces de puertos). |
| **Factory** | `VentaFactory`, `DetalleVentaFactory` | Prevenir la construcción de ventas sin cliente o partidas con cantidades inválidas. | Centraliza validaciones de creación y garantiza objetos válidos desde su nacimiento. | Introduce clases creacionales adicionales frente al uso directo de `new`. |
| **Strategy** | `PoliticaDescuento`, `SinDescuento`, `DescuentoEstudiante` | Desacoplar el cálculo de promociones respecto de la entidad `Venta` y de la interfaz gráfica. | Permite incorporar nuevas políticas comerciales cumpliendo Abierto/Cerrado (OCP) sin alterar el cálculo base. | El cliente o caso de uso debe seleccionar explícitamente la estrategia activa. |
| **Observer** | `VentaObserver`, `VentaConfirmada`, `ActualizadorInventario`, `BitacoraVenta` | Evitar que `ConfirmarVentaService` dependa directamente de bitácoras o efectos secundarios posteriores al cierre. | Desacoplamiento de reacciones ante la confirmación de una venta y facilidad para verificar notificaciones con Mockito. | El orden de notificación en memoria es secuencial y requiere cuidar que no sustituya la atomicidad en BD. |
| **Facade** | `VentaFacade` | Ocultar a los controladores REST y Swing la coordinación entre fábricas, repositorio y servicio de confirmación. | Punto único de entrada (`procesarVentaCompleta`) utilizado de forma idéntica por `VentaRestController` y `VentaSwingController`. | Concentra la orquestación del caso de uso compuesto, por lo que debe mantenerse libre de lógica de presentación. |
| **Rechazo explícito de Singleton** | `InMemory*Repository`, `ConfirmarVentaService`, `VentaFacade` | Evitar estado global compartido oculto entre casos de prueba e hilos concurrentes. | Aislamiento total entre pruebas de backend (inyección explícita por constructor). | Requiere ensamblar las dependencias explícitamente en `RestApplication` y `SwingApplication`. |

---
## 4. Verificación Automatizada de la Arquitectura (ArchUnit)
Las decisiones anteriores no dependen únicamente de revisión manual; se validan en cada ejecución de `mvn clean verify` mediante dos suites ArchUnit:
1. **`ArchitectureTest`:** Verifica que `..domain..` y `..application..` jamás dependan de `..adapters..`, y que `..domain..` no importe `java.sql..`, `javax.swing..` ni `org.springframework..`.
2. **`RestArchitectureTest`:** Garantiza que ni el dominio ni la capa de aplicación conozcan controladores o DTOs de `..adapters.in.rest..`.
```[cite: 3]

