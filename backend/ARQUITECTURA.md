# Arquitectura del backend (Hexagonal / Puertos y Adaptadores)

Este backend implementa una arquitectura hexagonal orientada a dominio. La idea principal es separar el núcleo de negocio (dominio y casos de uso) de los detalles de infraestructura (HTTP, JPA, seguridad, etc.). Así, el dominio no conoce frameworks y las dependencias apuntan siempre hacia adentro.

## Mapa de paquetes

- Dominio (reglas de negocio)
  - `domain.model`
    - Entidades y valores: [ShipmentOrder](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/domain/model/ShipmentOrder.java), [Location](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/domain/model/Location.java), [OrderStatus](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/domain/model/OrderStatus.java)
  - `domain.exception`
    - Excepciones de negocio: [InvalidStatusTransitionException](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/domain/exception/InvalidStatusTransitionException.java)

- Aplicación (casos de uso, orquestación)
  - `application.port.input`
    - Puertos de entrada (interfaces de casos de uso): [CreateOrderUseCase](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/input/CreateOrderUseCase.java), [ChangeOrderStatusUseCase](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/input/ChangeOrderStatusUseCase.java), [GetOrderUseCase](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/input/GetOrderUseCase.java), [ListOrdersUseCase](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/input/ListOrdersUseCase.java)
  - `application.port.output`
    - Puertos de salida (dependencias externas): [OrderRepositoryPort](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/output/OrderRepositoryPort.java), [IdGeneratorPort](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/output/IdGeneratorPort.java)
  - `application.usecase`
    - Implementaciones de casos de uso: [CreateOrderService](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/CreateOrderService.java), [ChangeOrderStatusService](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/ChangeOrderStatusService.java), [GetOrderService](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/GetOrderService.java), [ListOrdersService](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/ListOrdersService.java)
  - `application.usecase.command`
    - Objetos de comando de entrada: [CreateOrderCommand](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/command/CreateOrderCommand.java), [ChangeOrderStatusCommand](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/command/ChangeOrderStatusCommand.java)

- Entradas (adaptadores de entrada)
  - `entrypoints.rest`
    - Controladores y DTOs HTTP: [OrderController](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/OrderController.java), [RestExceptionHandler](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/RestExceptionHandler.java)
    - DTOs: [CreateOrderRequest](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/dto/CreateOrderRequest.java), [ChangeStatusRequest](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/dto/ChangeStatusRequest.java), [OrderResponse](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/dto/OrderResponse.java), [ErrorResponse](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/dto/ErrorResponse.java)

- Salidas (adaptadores de salida)
  - `infrastructure.adapter.output.id`
    - Implementación de IDs: [UuidIdGeneratorAdapter](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/adapter/output/id/UuidIdGeneratorAdapter.java)
  - `infrastructure.adapter.output.persistence.inmemory`
    - Repositorio en memoria: [InMemoryOrderRepositoryAdapter](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/adapter/output/persistence/inmemory/InMemoryOrderRepositoryAdapter.java)
  - `infrastructure.adapter.output.persistence.jpa`
    - Repositorio JPA: [JpaOrderRepositoryAdapter](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/adapter/output/persistence/jpa/JpaOrderRepositoryAdapter.java), [SpringDataOrderRepository](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/adapter/output/persistence/jpa/SpringDataOrderRepository.java), [OrderJpaEntity](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/adapter/output/persistence/jpa/OrderJpaEntity.java), [OrderStatusEntity](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/adapter/output/persistence/jpa/OrderStatusEntity.java)

- Composición y Seguridad
  - `infrastructure.config`
    - Ensamble de la app y selección de adaptadores: [ApplicationConfig](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/config/ApplicationConfig.java), [TransferProperties](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/config/TransferProperties.java), [TransferSecurityProperties](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/config/TransferSecurityProperties.java)
  - `infrastructure.security`
    - Configuración de seguridad: [SecurityConfig](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/security/SecurityConfig.java)

## Flujo de una petición (ejemplo: cambiar estado de una orden)

1. HTTP PATCH `/api/orders/{orderId}/status` llega a [OrderController](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/OrderController.java).
2. El controlador traduce el payload a `ChangeStatusRequest` y construye `ChangeOrderStatusCommand`.
3. Invoca el puerto de entrada [ChangeOrderStatusUseCase](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/input/ChangeOrderStatusUseCase.java).
4. La implementación [ChangeOrderStatusService](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/ChangeOrderStatusService.java) orquesta:
   - Busca la orden vía [OrderRepositoryPort](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/output/OrderRepositoryPort.java).
   - Aplica la regla de negocio en [ShipmentOrder.changeStatus](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/domain/model/ShipmentOrder.java#L46-L55).
   - Persiste la orden actualizada mediante el puerto de salida.
5. Un adaptador concreto ejecuta la persistencia:
   - En memoria: [InMemoryOrderRepositoryAdapter](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/adapter/output/persistence/inmemory/InMemoryOrderRepositoryAdapter.java).
   - JPA: [JpaOrderRepositoryAdapter](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/adapter/output/persistence/jpa/JpaOrderRepositoryAdapter.java).
6. El controlador mapea el dominio a [OrderResponse](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/dto/OrderResponse.java) y responde.

Diagrama textual:

```
HTTP (REST) ──> Controller (entrypoint)
                   │
                   ▼
             Puerto de entrada (UseCase)
                   │
                   ▼
             Servicio de aplicación
                   │
                   ▼
               Dominio (Entidad)
                   │
                   ▼
             Puerto de salida (Repo)
                   │
                   ▼
         Adaptador (InMemory/JPA/…)
                   │
                   ▼
                 DB/Infra
```

## Responsabilidades clave

- Entidad de dominio [ShipmentOrder](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/domain/model/ShipmentOrder.java)
  - Contiene invariantes y reglas: creación con estado `CREATED`, transiciones válidas entre estados, actualización de `updatedAt`.
- Casos de uso (servicios en `application.usecase`)
  - Orquestan el flujo; no contienen lógica de infraestructura. Ejemplos: [CreateOrderService](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/CreateOrderService.java), [ChangeOrderStatusService](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/usecase/ChangeOrderStatusService.java).
- Puertos
  - Entrada: definen qué operaciones expone la aplicación ([CreateOrderUseCase](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/input/CreateOrderUseCase.java), etc.).
  - Salida: describen dependencias externas ([OrderRepositoryPort](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/output/OrderRepositoryPort.java), [IdGeneratorPort](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/application/port/output/IdGeneratorPort.java)).
- Adaptadores
  - Implementan puertos de salida con tecnología concreta: memoria o JPA.
- Composición
  - [ApplicationConfig](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/config/ApplicationConfig.java) crea beans, elige adaptadores y cablea los casos de uso.

## Cómo crear un nuevo caso de uso

Ejemplo: "Asignar conductor a una orden".

1. Definir el puerto de entrada
   - Crear `application.port.input.AssignDriverUseCase` con el método necesario y un `command` si aplica.
2. Definir/usar puertos de salida
   - Si requiere persistencia u otra dependencia, agregar métodos al puerto existente o crear un nuevo puerto en `application.port.output`.
3. Implementar el servicio
   - Crear `application.usecase.AssignDriverService` que implemente el puerto de entrada y use los puertos de salida.
4. Extender el dominio
   - Agregar atributos/métodos a entidades o valores en `domain.model` respetando invariantes; lanzar excepciones de negocio en `domain.exception` si hace falta.
5. Exponer por un adaptador de entrada
   - Añadir endpoint en `entrypoints.rest` con sus DTOs de request/response.
6. Cablear en configuración
   - Registrar beans en [ApplicationConfig](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/config/ApplicationConfig.java) y elegir adaptadores de salida.
7. Probar por capas
   - Tests del dominio puros; tests de caso de uso con dobles de `port.output`; tests de controlador si aplica.

## Cambiar de persistencia sin tocar negocio

- La propiedad [TransferProperties](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/config/TransferProperties.java) permite seleccionar `INMEMORY` o `JPA`.
- [ApplicationConfig](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/config/ApplicationConfig.java) crea la implementación adecuada de `OrderRepositoryPort`.
- El dominio y los casos de uso permanecen inalterados.

## Glosario rápido

- Puerto de entrada: interfaz que expone un caso de uso a los adaptadores de entrada (REST, CLI, etc.).
- Puerto de salida: interfaz que representa una dependencia externa (BD, colas, cron, etc.).
- Adaptador: implementación concreta de un puerto, dependiente de tecnología.
- Servicio de aplicación: implementación de un caso de uso que orquesta entidades y puertos.
- Entidad/Valor de dominio: clases con reglas de negocio, sin dependencias de frameworks.

## Puntos de referencia

- Arranque de la app: [TransferApplication](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/TransferApplication.java)
- Seguridad: [SecurityConfig](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/infrastructure/security/SecurityConfig.java), [AuthController](file:///c:/git/transfer/backend/src/main/java/com/example/transfer/entrypoints/rest/AuthController.java)

