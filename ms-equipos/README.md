# Microservicio de Equipos

Microservicio responsable de la gestión deportiva del club, incluyendo equipos, deportes, entrenadores, participantes, entrenamientos, partidos y convocatorias.

## Funcionalidades

- Administración de deportes y categorías de edad.
- Alta, modificación y baja de equipos.
- Gestión de entrenadores y participantes.
- Asignación de socios a equipos.
- Creación y administración de entrenamientos.
- Generación de entrenamientos concretos.
- Gestión de partidos, resultados y convocatorias.
- Suspensión, cancelación y reprogramación de actividades.
- Consulta de reportes deportivos.
- Integración con los microservicios de socios y agendas.
- Consulta de información meteorológica para validar actividades.

## Tecnologías

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- PostgreSQL
- OAuth 2.0 y JWT
- Keycloak
- Open-Meteo API
- Maven

## Persistencia

Utiliza PostgreSQL como sistema de gestión de bases de datos, con persistencia independiente para este microservicio.

## Seguridad

Implementa autenticación y autorización mediante Keycloak, OAuth 2.0, JWT y Spring Security. También utiliza clientes de servicio para realizar operaciones autenticadas entre microservicios.