# Sistema de Gestión de Órdenes E-commerce

Sistema de gestión de órdenes para e-commerce implementado con arquitectura orientada a eventos, programación reactiva y Clean Architecture.

## Descripción General

Este sistema implementa un e-commerce moderno con las siguientes características:

- **Arquitectura Event-Driven**: Comunicación asíncrona entre servicios mediante Apache Kafka
- **Programación Reactiva**: APIs no bloqueantes con Spring WebFlux y Project Reactor
- **Clean Architecture**: Separación clara de capas (Domain, Application, Infrastructure)
- **Event Sourcing**: Almacenamiento de eventos de dominio en MongoDB
- **CQRS**: Separación entre comandos y queries
- **Saga Pattern**: Gestión de transacciones distribuidas

## Arquitectura de Alto Nivel

El sistema está compuesto por tres microservicios principales:

1. **Order Service** (Puerto 8080): Gestión de órdenes, publicación de eventos
2. **Payment Service** (Puerto 8081): Procesamiento de pagos, consumidor de eventos
3. **Notification Service** (Puerto 8082): Envío de notificaciones, registro de eventos

### Flujo de Eventos

```
OrderCreated → ValidateInventory → ProcessPayment → 
ConfirmOrder → NotifyCustomer → UpdateInventory
```

## Stack Tecnológico

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring WebFlux** (Programación Reactiva)
- **Apache Kafka** (Message Broker)
- **PostgreSQL** con R2DBC (Persistencia Transaccional)
- **MongoDB Reactive** (Event Store)
- **Docker & Docker Compose** (Orquestación)
- **Maven** (Gestión de Dependencias)

## Prerequisitos

- Java 17 o superior
- Maven 3.8+
- Docker 20.10+
- Docker Compose 2.0+

## Instalación y Ejecución

### 1. Clonar el Repositorio

```bash
git clone <repository-url>
cd PRUEBA_JAVA_LIDER_ALEXIS_MENDOZA
```

### 2. Configurar Variables de Entorno

Copia el archivo `.env.example` y ajusta las variables según tu entorno:

```bash
cp .env.example .env
```

### 3. Ejecutar con Docker Compose

El comando único para levantar toda la infraestructura:

```bash
docker-compose up -d
```

Este comando levantará:
- Zookeeper y Kafka
- PostgreSQL
- MongoDB
- Redis (opcional)
- Order Service
- Payment Service
- Notification Service

### 4. Verificar que los Servicios Estén Activos

```bash
# Health checks
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```

### 5. Acceder a Swagger UI

- Order Service: http://localhost:8080/swagger-ui.html
- Payment Service: http://localhost:8081/swagger-ui.html
- Notification Service: http://localhost:8082/swagger-ui.html

## Ejecución de Tests

### Ejecutar Todos los Tests

```bash
# Desde la raíz del proyecto
mvn clean test

# Para un servicio específico
cd order-service
mvn clean test
```

### Ver Reporte de Cobertura

```bash
mvn clean test jacoco:report
```

El reporte estará disponible en: `target/site/jacoco/index.html`

## Endpoints Disponibles

### Order Service

```
POST   /api/v1/orders                    - Crear nueva orden
GET    /api/v1/orders/{id}               - Obtener orden por ID
GET    /api/v1/orders?customerId=X        - Listar órdenes del cliente
PATCH  /api/v1/orders/{id}/cancel        - Cancelar orden
GET    /api/v1/orders/{id}/events         - Historial de eventos (Event Sourcing)
```

### Payment Service

```
GET    /api/v1/payments/{orderId}         - Consultar estado de pago
POST   /api/v1/payments/{orderId}/retry   - Reintentar procesamiento
```

### Notification Service

```
GET    /api/v1/notifications?orderId=X    - Consultar notificaciones enviadas
```

## Ejemplos de Uso

### Crear una Orden

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "customer-123",
    "items": [
      {
        "productId": "product-1",
        "productName": "Laptop",
        "quantity": 1,
        "unitPrice": 999.99
      }
    ],
    "shippingAddress": "123 Main St, City, Country"
  }'
```

### Consultar una Orden

```bash
curl http://localhost:8080/api/v1/orders/{order-id}
```

### Consultar Eventos de una Orden

```bash
curl http://localhost:8080/api/v1/orders/{order-id}/events
```

## Decisiones Técnicas Principales

### Clean Architecture

Se implementó Clean Architecture para garantizar:
- Independencia del dominio de frameworks
- Testabilidad mejorada
- Facilidad de mantenimiento
- Escalabilidad

### Event-Driven Architecture

Kafka fue elegido como message broker por:
- Alta disponibilidad y escalabilidad
- Garantía de entrega de mensajes
- Soporte para múltiples consumidores
- Particionamiento y replicación

### Programación Reactiva

Spring WebFlux permite:
- Manejo eficiente de concurrencia
- Backpressure automático
- APIs no bloqueantes
- Mejor utilización de recursos

### Event Sourcing

MongoDB se utiliza como event store para:
- Auditoría completa de eventos
- Reconstrucción del estado
- Análisis histórico
- Debugging facilitado

## Patrones Implementados

- **CQRS**: Separación entre comandos (crear/cancelar) y queries (consultar)
- **Event Sourcing**: Almacenamiento de eventos en MongoDB
- **Saga Pattern**: Orquestación de transacciones distribuidas mediante eventos
- **Repository Pattern**: Abstracción de persistencia
- **Factory/Builder**: Construcción de entidades complejas

## Mejoras Futuras

### Funcionalidades Pendientes

1. **Spring Cloud Gateway**: API Gateway centralizado
2. **Kafka Streams**: Procesamiento de eventos complejos
3. **Outbox Pattern**: Garantizar consistencia eventual
4. **Circuit Breaker**: Implementar Resilience4j
5. **Cache Reactivo**: Integración con Redis
6. **Autenticación**: Spring Security con OAuth2/JWT
7. **Rate Limiting**: Control de tasa por cliente/endpoint
8. **Migraciones**: Flyway o Liquibase para versionado de schema

### Optimizaciones

- Implementar paginación reactiva más eficiente
- Agregar índices adicionales en MongoDB
- Optimizar queries de eventos
- Implementar compresión de mensajes Kafka
- Agregar métricas personalizadas con Micrometer

## Estructura del Proyecto

```
proyecto-root/
├── docs/
│   ├── ADRs/
│   ├── architecture/
│   └── api/
├── order-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── payment-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── notification-service/
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── docker-compose.yml
├── .env.example
└── README.md
```

## Troubleshooting

### Los servicios no inician

1. Verificar que Docker esté corriendo
2. Verificar puertos disponibles (8080, 8081, 8082, 9092, 5432, 27017)
3. Revisar logs: `docker-compose logs <service-name>`

### Errores de conexión a Kafka

1. Verificar que Zookeeper esté corriendo
2. Verificar configuración de bootstrap servers
3. Revisar logs de Kafka: `docker-compose logs kafka`

### Errores de base de datos

1. Verificar que PostgreSQL/MongoDB estén corriendo
2. Verificar credenciales en variables de entorno
3. Revisar logs: `docker-compose logs postgres` o `docker-compose logs mongodb`

## Contribución

Este es un proyecto de prueba técnica. Para mejoras o sugerencias, por favor crear un issue o pull request.

## Licencia

Este proyecto es parte de una prueba técnica y está destinado únicamente para evaluación.

---

**Desarrollado por**: Alexis Mendoza  
**Fecha**: 2025

