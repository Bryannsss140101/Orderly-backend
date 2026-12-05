# Ordearly — Backend API

API REST para la gestión de pedidos, catálogo de productos y control de caja en restaurantes. Desarrollada con Java 21 y Spring Boot 3.

![Ordearly Swagger UI](docs/images/swagger-preview.png)

## Stack

- **Lenguaje:** Java 21
- **Framework:** Spring Boot 3.x (Web, Data JPA, Validation, Security)
- **Autenticación:** JWT (roles y control de acceso)
- **Documentación:** OpenAPI 3 / Swagger UI (`springdoc-openapi`)
- **Build:** Maven

## Módulos

- **Auth (`/api/v1/auth`):** Login y emisión de tokens JWT.
- **Catálogo (`/api/v1/productos`, `/api/v1/categorias`):** Administración de productos y categorías.
- **Pedidos (`/api/v1/pedidos`):** Creación de órdenes (`EN_MESA`, `PARA_LLEVAR`), ítems, estados y cobro.
- **Caja (`/api/v1/caja`):** Apertura y cierre de jornada, movimientos de efectivo, registro automático de pagos y arqueo.
- **Errores:** Respuestas estandarizadas (`ErrorResponse`) mediante `@RestControllerAdvice`.

## Ejecución local

1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/tu-usuario/ordearly-backend.git](https://github.com/tu-usuario/ordearly-backend.git)
   cd orderly-backend
