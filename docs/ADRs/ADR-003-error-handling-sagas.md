# ADR-003: Estrategia de Manejo de Errores y Compensaciones en Sagas

## Estado
Aceptado

## Contexto

El sistema implementa transacciones distribuidas mediante el patrón Saga, donde múltiples servicios participan en un flujo de negocio:

```
OrderCreated → ValidateInventory → ProcessPayment → 
ConfirmOrder → NotifyCustomer → UpdateInventory
```

Cada paso puede fallar, y se necesita una estrategia para:
- Manejar errores en cada paso
- Compensar transacciones ya completadas
- Garantizar consistencia eventual
- Evitar pérdida de mensajes
- Manejar reintentos

## Decisión

Se implementará una estrategia híbrida de manejo de errores combinando:

1. **Saga Orchestration mediante Eventos**: Cada servicio publica eventos de éxito/fallo
2. **Compensación Explícita**: Servicios implementan lógica de rollback
3. **Dead Letter Queue (DLQ)**: Mensajes fallidos después de N reintentos
4. **Idempotencia**: Todos los consumidores son idempotentes
5. **Retry con Backoff**: Reintentos exponenciales para errores transitorios

### Flujo de Compensación

Cuando un paso falla:
1. El servicio que falla publica un evento de fallo
2. Los servicios anteriores reciben el evento y ejecutan compensación
3. El estado de la orden se actualiza a `FAILED` o `CANCELLED`
4. Se notifica al cliente del fallo

## Consecuencias

### Positivas

- **Consistencia Eventual**: El sistema eventualmente alcanza un estado consistente
- **Trazabilidad**: Todos los eventos quedan registrados para auditoría
- **Resiliencia**: El sistema puede recuperarse de fallos parciales
- **Transparencia**: Los clientes pueden consultar el estado en cualquier momento
- **Debugging**: Los eventos permiten reconstruir qué pasó

### Negativas

- **Complejidad**: Mayor complejidad que transacciones ACID tradicionales
- **Latencia**: Puede tomar tiempo alcanzar consistencia eventual
- **Lógica de Compensación**: Requiere implementar lógica de rollback en cada servicio
- **Posibles Inconsistencias Temporales**: Durante el proceso de compensación

## Alternativas Consideradas

1. **Two-Phase Commit (2PC)**: Rechazada porque es bloqueante, no escala bien, y no es compatible con arquitectura reactiva
2. **Saga Choreography Pura**: Considerada pero rechazada porque la orquestación facilita el manejo de errores
3. **Outbox Pattern**: Considerada para garantizar consistencia, pero se pospuso para una mejora futura
4. **Transacciones Distribuidas (JTA)**: Rechazada porque no es compatible con R2DBC y arquitectura reactiva

## Implementación

### Manejo de Errores por Servicio

#### Order Service

- **Errores de Validación**: Retorna 400 Bad Request inmediatamente
- **Errores de Persistencia**: Reintenta con backoff exponencial
- **Errores de Publicación de Eventos**: Guarda en outbox (futuro) o reintenta

#### Payment Service

- **Pago Fallido**: Publica evento `payment-processed` con status `FAILED`
- **Timeout**: Publica evento de fallo después de timeout
- **Reintento**: Endpoint `/retry` para reintentar pagos fallidos

#### Notification Service

- **Errores de Envío**: Registra como `FAILED` pero no bloquea el flujo
- **Errores de Persistencia**: Reintenta guardar la notificación

### Estados de Orden y Compensación

| Estado Actual | Evento de Fallo | Acción de Compensación |
|--------------|-----------------|------------------------|
| PENDING | Inventory validation failed | Marcar como FAILED, notificar cliente |
| CONFIRMED | Payment failed | Marcar como FAILED, liberar inventario (futuro) |
| PAYMENT_PROCESSING | Payment timeout | Marcar como FAILED, notificar cliente |
| PAID | Shipping failed | Marcar como FAILED, reembolsar (futuro) |

### Idempotencia

Todos los consumidores verifican si el evento ya fue procesado:

```java
paymentRepository.findByOrderId(orderId)
    .switchIfEmpty(processPayment())
    // Si ya existe, no procesa nuevamente
```

### Retry Strategy

- **Reintentos**: 3 intentos por defecto
- **Backoff**: Exponencial (1s, 2s, 4s)
- **Dead Letter Queue**: Después de 3 fallos, enviar a DLQ para análisis manual

## Mejoras Futuras

1. **Outbox Pattern**: Garantizar que eventos se publiquen incluso si falla la transacción
2. **Circuit Breaker**: Implementar Resilience4j para evitar cascadas de fallos
3. **Saga State Machine**: Implementar máquina de estados explícita para el flujo
4. **Compensación Automática**: Automatizar más compensaciones (liberar inventario, reembolsos)

