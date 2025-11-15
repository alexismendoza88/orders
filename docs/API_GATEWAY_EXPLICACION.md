# ¿Qué es un API Gateway?

## API Gateway vs Zookeeper

Son cosas **completamente diferentes**:

- **Zookeeper**: Coordinación interna de servicios (Kafka)
- **API Gateway**: Punto de entrada único para APIs HTTP

## ¿Qué es un API Gateway?

Un **API Gateway** es un servidor que actúa como **punto de entrada único** para todas las peticiones de clientes a los microservicios.

## Funciones de un API Gateway

### 1. **Enrutamiento (Routing)**
```
Cliente → API Gateway → Order Service
                      → Payment Service
                      → Notification Service
```

### 2. **Autenticación y Autorización**
- Valida tokens JWT
- Verifica permisos antes de enrutar

### 3. **Rate Limiting**
- Limita peticiones por cliente
- Previene abuso

### 4. **Load Balancing**
- Distribuye carga entre instancias

### 5. **Transformación de Requests/Responses**
- Convierte formatos
- Agrega headers

### 6. **Caché**
- Cachea respuestas frecuentes

### 7. **Logging y Monitoreo**
- Centraliza logs
- Métricas de todas las APIs

## Ejemplo de Arquitectura con API Gateway

### Sin API Gateway (Actual en nuestro proyecto):
```
Cliente → Order Service (8080)
Cliente → Payment Service (8081)
Cliente → Notification Service (8082)
```

**Problemas**:
- Cliente necesita conocer múltiples URLs
- Cada servicio maneja su propia autenticación
- Difícil de monitorear centralmente

### Con API Gateway:
```
Cliente → API Gateway (8080)
           ├─→ /api/orders → Order Service
           ├─→ /api/payments → Payment Service
           └─→ /api/notifications → Notification Service
```

**Ventajas**:
- Cliente solo conoce una URL
- Autenticación centralizada
- Monitoreo centralizado

## API Gateways Comunes

### 1. **Spring Cloud Gateway** (Recomendado para Spring Boot)
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: order-service
          uri: http://order-service:8080
          predicates:
            - Path=/api/orders/**
```

### 2. **Kong**
- Open source
- Muy popular
- Plugin ecosystem

### 3. **AWS API Gateway**
- Servicio gestionado de AWS
- Serverless

### 4. **Nginx**
- También puede funcionar como API Gateway
- Muy performante

## ¿Necesitamos API Gateway en nuestro Proyecto?

### Actualmente: NO (pero sería una mejora)

**Razones para agregarlo**:
1. ✅ Centralizar autenticación
2. ✅ Unificar URLs para el cliente
3. ✅ Rate limiting centralizado
4. ✅ Monitoreo centralizado
5. ✅ Facilita versionado de APIs

**Razones para NO agregarlo ahora**:
1. Añade complejidad
2. Otro servicio que mantener
3. Para esta prueba técnica, no es obligatorio

## Implementación Futura: Spring Cloud Gateway

Si quisiéramos agregarlo, sería así:

```java
@SpringBootApplication
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
```

```yaml
# application.yml
spring:
  cloud:
    gateway:
      routes:
        - id: order-service
          uri: http://order-service:8080
          predicates:
            - Path=/api/v1/orders/**
          
        - id: payment-service
          uri: http://payment-service:8081
          predicates:
            - Path=/api/v1/payments/**
          
        - id: notification-service
          uri: http://notification-service:8082
          predicates:
            - Path=/api/v1/notifications/**
```

## Comparación Final

| Característica | Zookeeper | API Gateway |
|----------------|-----------|-------------|
| **Propósito** | Coordinación Kafka | Punto de entrada HTTP |
| **Protocolo** | Zookeeper | HTTP/HTTPS |
| **Visibilidad** | Interno | Externo (cliente) |
| **Necesario para** | Kafka | Microservicios HTTP |
| **En nuestro proyecto** | ✅ Sí (para Kafka) | ⚠️ Opcional (mejora) |

## Conclusión

- **Zookeeper**: Necesario para Kafka, coordinación interna
- **API Gateway**: Opcional, mejora la arquitectura pero añade complejidad
- **Son diferentes**: Zookeeper NO es un gateway

