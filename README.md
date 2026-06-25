# Similar Products API

API REST en Spring Boot que agrega productos similares consumiendo servicios existentes. Construida con arquitectura hexagonal (puertos y adaptadores).

## API

```
GET /product/{productId}/similar
```

Devuelve una lista de productos similares con su detalle (id, name, price, availability).

## Arquitectura

```
┌──────────────────────────────────────────────────────┐
│               Arquitectura Hexagonal                  │
│                                                       │
│  ┌──────────────┐          ┌──────────────────┐       │
│  │   REST API   │          │  ProductRestClient │      │
│  │  (inbound)   │ ──────── │   (outbound)     │       │
│  └──────────────┘          └──────────────────┘       │
│         │                            │                 │
│         ▼                            ▼                 │
│  ┌──────────────────────────────────────────┐         │
│  │         SimilarProductService            │         │
│  │           (core de la app)               │         │
│  └──────────────────────────────────────────┘         │
└──────────────────────────────────────────────────────┘
```

### Capas

- **domain** — Modelos de negocio (ProductDetail), puertos de repositorio
- **application** — Casos de uso, servicio de dominio
- **infrastructure** — Adaptadores (controller REST, cliente HTTP, config)

## DDD (Domain-Driven Design)

- **Entidad raíz**: `ProductDetail` como modelo de dominio inmutable
- **Puertos**: Interfaces `ProductRepository` definidas en dominio
- **Servicio de dominio**: `SimilarProductService` con la lógica de orquestación
- **Adaptadores**: Implementaciones concretas en infraestructura

## Principios SOLID

| Principio | Aplicación |
|-----------|-----------|
| **S** — Single Responsibility | Cada clase tiene una única responsabilidad (controller, service, client) |
| **O** — Open/Closed | Abierto a extensión vía interfaces de puerto, cerrado a modificación |
| **L** — Liskov Substitution | Implementaciones de puertos intercambiables (mock vs real) |
| **I** — Interface Segregation | Puertos pequeños y específicos (`ProductRepository` solo con métodos necesarios) |
| **D** — Dependency Inversion | Capa de dominio define contratos, infraestructura los implementa |

## TDD (Test-Driven Development)

1. **Red** — Escribir test que falla
2. **Green** — Implementar mínimo para que pase
3. **Refactor** — Mejorar código manteniendo tests verdes

### Tests

- **Unitarios**: Servicio mockeando el repositorio
- **Integración**: Controller con WireMock simulando APIs externas
- **Carga**: vía k6 con los escenarios del test

## Stack Tecnológico

- Java 21
- Spring Boot 4.1
- RestClient + Apache HttpClient5
- JUnit 5 + Mockito
- Ejecución paralela con CompletableFuture
