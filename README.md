# Lavadero API

API REST para administrar un lavadero de vehículos: clientes, vehículos, catálogo de servicios, órdenes de servicio con su ciclo de vida, pagos y reporte de ventas del día. Hecha con Spring Boot 3.5, Java 21 y PostgreSQL.

## Qué necesitas

- Java 21 y Maven 3.9 (para correrla sin Docker)
- Docker y Docker Compose (para correrla con la base de datos incluida)

## Correrla con Docker

```bash
docker compose up --build
```

Levanta PostgreSQL y la API en http://localhost:8080. Las tablas se crean solas la primera vez.

## Correrla sin Docker

Necesitas un PostgreSQL con una base `lavadero`. Por defecto usa usuario y clave `lavadero`; se cambian con las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`.

```bash
mvn spring-boot:run
```

## Pruebas

```bash
mvn test
```

Las pruebas usan H2 en memoria, no necesitan PostgreSQL. Hay pruebas del dominio, de los servicios (con Mockito), del controlador (`@WebMvcTest`) y una de integración que recorre el flujo completo de una venta.

## Endpoints

Todos cuelgan de `/api/v1`.

| Recurso | Operaciones |
|---|---|
| `/clientes` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/vehiculos` | POST, GET (filtro `?clienteId=`), GET `/{id}` |
| `/servicios` | POST, GET (`?soloActivos=true`), GET `/{id}`, PUT `/{id}`, PATCH `/{id}/desactivar` |
| `/ordenes` | POST, GET (`?estado=`), GET `/{id}`, PATCH `/{id}/iniciar`, `/terminar`, `/pagar`, `/cancelar` |
| `/reportes/ventas-diarias` | GET (`?fecha=2026-12-04`, si no se manda usa hoy) |

### Ciclo de vida de una orden

`PENDIENTE` → `EN_PROCESO` → `TERMINADA` → `PAGADA`. Se puede `CANCELAR` mientras esté pendiente o en proceso. Cualquier salto que no esté permitido responde 409.

### Errores

Se responden en formato ProblemDetail (RFC 7807): 400 si los datos no pasan la validación (con el detalle por campo en `errores`), 404 si el recurso no existe y 409 si se rompe una regla de negocio.

## Postman

Importa `postman/lavadero-api.postman_collection.json`. Corre las carpetas en orden y las variables (`clienteId`, `ordenId`, etc.) se llenan solas.

## Estructura

```
domain      entidades y reglas de negocio (la orden controla sus propias transiciones)
repository  acceso a datos con Spring Data JPA
service     casos de uso, transacciones
controller  endpoints REST
dto         records de entrada y salida con validación
exception   errores de negocio y manejador global
```
