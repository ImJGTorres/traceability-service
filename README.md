# traceability-service

Microservicio de **trazabilidad** de la plazoleta de comidas. Guarda un registro por cada cambio de estado de un pedido y deja al cliente consultar el historial de **sus** pedidos, con los segundos que pasó en cada estado. Base de datos **DynamoDB** (sin relaciones: la tabla se diseña según las consultas).

```
food-court-service  --(HTTP + JWT)-->  traceability-service  -->  DynamoDB (tabla order_traces)
cliente             --(HTTP + JWT)-->  traceability-service
```

Arquitectura hexagonal (`domain` / `application` / `infrastructure`), Spring Boot 3.5, Java 17, Gradle, Spring Security (JWT), Swagger. Puerto **8084**.

## Endpoints

| Método | Ruta | Quién | Respuestas |
|---|---|---|---|
| `POST` | `/api/v1/traces` | Token con rol `CLIENT` o `EMPLOYEE` | `201` sin cuerpo · `400` datos o cambio inválido · `401` · `403` |
| `GET` | `/api/v1/traces/orders/{orderId}` | Solo `CLIENT` | `200` lista ordenada · `404` el pedido no tiene registros para ese cliente · `400` id no numérico · `401` · `403` |

El `POST` lo llama `food-court-service` cada vez que un pedido cambia de estado. El `GET` devuelve solo los pedidos del cliente del token: un pedido ajeno responde `404`, igual que uno que no existe.

Swagger: `http://localhost:8084/swagger-ui/index.html`

## Tabla de DynamoDB

`order_traces`: clave de partición `orderId` (N) y clave de ordenación `newStatus` (S). Un `Query` por `orderId` trae todo el historial del pedido. Como la clave de ordenación es el estado, registrar dos veces el mismo cambio **sobrescribe** el registro en lugar de duplicarlo. La tabla se crea sola al arrancar si no existe.

## Variables de entorno

| Variable | Obligatoria | Para qué |
|---|---|---|
| `JWT_SECRET` | Sí | Mismo secreto (Base64) que `users-service`, `food-court-service` y `messaging-service`. |
| `AWS_REGION` | No (por defecto `us-east-1`) | Región de DynamoDB. |
| `AWS_DYNAMODB_ENDPOINT` | No | Para desarrollo con DynamoDB Local, p. ej. `http://localhost:8000`. Vacío = AWS real. |
| `TRACEABILITY_TABLE` | No (por defecto `order_traces`) | Nombre de la tabla. |
| `TRACEABILITY_CREATE_TABLE` | No (por defecto `true`) | Crea la tabla al arrancar si no existe. |

Con `AWS_DYNAMODB_ENDPOINT` el servicio usa credenciales de mentira (`local`/`local`): no son secretos y no sirven en AWS real. **Nunca** se guardan claves de AWS en el repositorio.

## Cómo correrlo con DynamoDB Local (sin cuenta de AWS)

```
docker run -d --name dynamodb-local -p 8000:8000 amazon/dynamodb-local -jar DynamoDBLocal.jar -sharedDb -inMemory
```

Con `-inMemory` los datos se pierden al reiniciar el contenedor. Después, con `JWT_SECRET` y `AWS_DYNAMODB_ENDPOINT=http://localhost:8000` definidos:

```
.\gradlew bootRun
```
