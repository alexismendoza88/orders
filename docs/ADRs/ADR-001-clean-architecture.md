# ADR-001: Implementación de Clean Architecture

## Estado
Aceptado

## Contexto

El sistema de gestión de órdenes requiere una arquitectura que garantice:
- Independencia del dominio de frameworks y tecnologías externas
- Testabilidad mejorada de la lógica de negocio
- Facilidad de mantenimiento y evolución
- Escalabilidad y separación clara de responsabilidades

Se evaluaron diferentes enfoques arquitectónicos: arquitectura en capas tradicional, arquitectura hexagonal, y Clean Architecture.

## Decisión

Se implementará Clean Architecture (también conocida como arquitectura hexagonal) con las siguientes capas:

1. **Domain Layer**: Entidades, value objects, eventos de dominio, interfaces de repositorios
2. **Application Layer**: Casos de uso, servicios de aplicación, DTOs, puertos (interfaces)
3. **Infrastructure Layer**: Implementaciones concretas (repositorios, adaptadores, Kafka, MongoDB)
4. **Presentation Layer**: Controllers REST, mappers, configuración

### Reglas de Dependencia

- Las capas externas dependen de las internas
- El dominio no tiene dependencias externas
- La infraestructura implementa interfaces definidas en la capa de aplicación
- Los controladores dependen de los casos de uso (puertos de entrada)

## Consecuencias

### Positivas

- **Testabilidad**: La lógica de negocio puede ser testeada sin dependencias externas
- **Mantenibilidad**: Cambios en frameworks no afectan el dominio
- **Escalabilidad**: Fácil agregar nuevos adaptadores o cambiar implementaciones
- **Claridad**: Separación clara de responsabilidades facilita el entendimiento
- **Independencia**: El dominio puede evolucionar independientemente de la infraestructura

### Negativas

- **Complejidad inicial**: Mayor cantidad de código y capas que una arquitectura simple
- **Curva de aprendizaje**: Requiere entendimiento de los principios de Clean Architecture
- **Overhead**: Más archivos y clases que una implementación monolítica simple
- **Tiempo de desarrollo**: Inicialmente toma más tiempo establecer la estructura

## Alternativas Consideradas

1. **Arquitectura en Capas Tradicional**: Rechazada porque acopla el dominio a frameworks y dificulta el testing
2. **Arquitectura MVC Simple**: Rechazada porque no proporciona suficiente separación para un sistema distribuido
3. **Microservicios sin Clean Architecture**: Rechazada porque dificultaría el mantenimiento y evolución a largo plazo

## Implementación

La estructura de cada servicio sigue este patrón:

```
service/
├── domain/
│   ├── model/          # Entidades y value objects
│   ├── event/          # Eventos de dominio
│   └── repository/     # Interfaces de repositorios
├── application/
│   ├── port/
│   │   ├── in/         # Puertos de entrada (use cases)
│   │   └── out/        # Puertos de salida (repositorios, event publishers)
│   ├── service/        # Implementación de casos de uso
│   ├── dto/            # Data Transfer Objects
│   └── mapper/         # Mappers entre capas
└── infrastructure/
    ├── persistence/    # Implementaciones de repositorios
    ├── messaging/      # Kafka producers/consumers
    ├── eventstore/     # MongoDB event store
    ├── web/            # Controllers REST
    └── config/         # Configuración de Spring
```

