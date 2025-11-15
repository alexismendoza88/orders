# ADR-002: Elección de Kafka como Message Broker

## Estado
Aceptado

## Contexto

El sistema requiere comunicación asíncrona entre microservicios para implementar el flujo event-driven:

```
OrderCreated → ValidateInventory → ProcessPayment → 
ConfirmOrder → NotifyCustomer → UpdateInventory
```

Se necesita un message broker que soporte:
- Alta disponibilidad y escalabilidad
- Garantía de entrega de mensajes
- Múltiples consumidores (pub-sub)
- Persistencia de mensajes
- Particionamiento para escalabilidad horizontal

## Decisión

Se utilizará Apache Kafka como message broker principal para la comunicación entre servicios.

### Justificación

1. **Alta Disponibilidad**: Replicación nativa y tolerancia a fallos
2. **Escalabilidad**: Particionamiento permite escalar horizontalmente
3. **Garantía de Entrega**: Mecanismos de acks y retry integrados
4. **Múltiples Consumidores**: Diferentes grupos de consumidores pueden procesar los mismos mensajes
5. **Persistencia**: Mensajes almacenados en disco con retención configurable
6. **Ecosistema**: Amplia integración con Spring Kafka y herramientas de monitoreo
7. **Performance**: Alto throughput para sistemas de alto volumen

## Consecuencias

### Positivas

- **Escalabilidad**: Fácil escalar agregando más brokers o particiones
- **Confiabilidad**: Garantía de entrega de mensajes
- **Desacoplamiento**: Servicios no necesitan conocerse directamente
- **Replay**: Posibilidad de reprocesar mensajes históricos
- **Observabilidad**: Herramientas como Kafka UI para monitoreo

### Negativas

- **Complejidad Operacional**: Requiere Zookeeper (o KRaft en versiones nuevas)
- **Curva de Aprendizaje**: Conceptos de particiones, offsets, consumer groups
- **Overhead**: Mayor uso de recursos que soluciones más simples
- **Configuración**: Requiere configuración cuidadosa de topics, particiones, replicación

## Alternativas Consideradas

1. **RabbitMQ**: Rechazada porque aunque es más simple, no escala tan bien para alto volumen y la gestión de múltiples consumidores es más compleja
2. **Redis Pub/Sub**: Rechazada porque no garantiza persistencia y no es adecuada para sistemas críticos
3. **Amazon SQS/SNS**: Rechazada porque requiere dependencia de AWS y no es open source
4. **Apache Pulsar**: Considerada pero rechazada porque Kafka tiene mayor adopción y ecosistema en Java/Spring

## Configuración

### Topics Principales

- `order-created`: Evento cuando se crea una orden
- `order-confirmed`: Evento cuando se confirma una orden
- `order-cancelled`: Evento cuando se cancela una orden
- `payment-processed`: Evento cuando se procesa un pago
- `inventory-validated`: Evento cuando se valida inventario

### Consumer Groups

- `order-service-group`: Order Service consume eventos de pago e inventario
- `payment-service-group`: Payment Service consume eventos de órdenes confirmadas
- `notification-service-group`: Notification Service consume todos los eventos de órdenes

### Configuración de Producer

- `acks=all`: Garantiza que todos los replicas confirmen antes de considerar el mensaje como enviado
- `retries=3`: Reintentos automáticos en caso de fallo
- Serialización JSON para eventos de dominio

### Configuración de Consumer

- `auto-offset-reset=earliest`: Lee desde el inicio si no hay offset guardado
- `enable-auto-commit=false`: Commit manual para garantizar procesamiento
- `AckMode.MANUAL_IMMEDIATE`: Acknowledge inmediato después de procesar

## Idempotencia

Todos los consumidores implementan idempotencia verificando si el evento ya fue procesado antes de procesarlo nuevamente, utilizando el `aggregateId` como clave.

