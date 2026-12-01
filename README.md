# traceability-service

Microservicio de **trazabilidad** de la plazoleta de comidas. Guarda un registro por cada cambio de estado de un pedido y deja al cliente consultar el historial de **sus** pedidos. Base de datos **DynamoDB** (sin relaciones: la tabla se diseña según las consultas).

```
food-court-service  --(HTTP + JWT)-->  traceability-service  -->  DynamoDB (tabla order_traces)
cliente             --(HTTP + JWT)-->  traceability-service
```

Arquitectura hexagonal (`domain` / `application` / `infrastructure`), Spring Boot 3.5, Java 17, Gradle, Spring Security (JWT), Swagger. Puerto **8084**.

Estado: en construcción (HU17). Los endpoints y el diseño de la tabla se documentan al cerrar la HU.

## Variables de entorno

| Variable | Obligatoria | Para qué |
|---|---|---|
| `JWT_SECRET` | Sí | Mismo secreto (Base64) que `users-service`, `food-court-service` y `messaging-service`. |
| `AWS_REGION` | No (por defecto `us-east-1`) | Región de DynamoDB. |
| `AWS_DYNAMODB_ENDPOINT` | No | Para desarrollo con DynamoDB Local, p. ej. `http://localhost:8000`. Vacío = AWS real. |
| `TRACEABILITY_TABLE` | No (por defecto `order_traces`) | Nombre de la tabla. |
| `TRACEABILITY_CREATE_TABLE` | No (por defecto `true`) | Crea la tabla al arrancar si no existe. |

## Cómo correrlo

```
.\gradlew bootRun
```
