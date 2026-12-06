# Microservicio de Agendas

Microservicio encargado de administrar las instalaciones deportivas, sus disponibilidades, agendas y turnos, coordinando la ocupación de los espacios del club.

## Funcionalidades

- Alta, consulta, modificación y baja de instalaciones deportivas.
- Administración de definiciones de agenda y su vigencia.
- Consulta de disponibilidad de instalaciones.
- Generación de agendas mensuales.
- Consulta y administración de turnos.
- Registro de ocupaciones por entrenamientos y partidos.
- Cancelación y liberación de espacios ocupados.
- Consulta del historial de estados de los turnos.
- Validación de condiciones climáticas para actividades deportivas.
- Integración con el microservicio de equipos.

## Tecnologías

- Java 21
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- PostgreSQL
- OAuth 2.0 y JWT
- Keycloak
- Maven

## Persistencia

Utiliza PostgreSQL como sistema de gestión de bases de datos, con persistencia independiente para este microservicio.

## Seguridad

Implementa validación de tokens JWT mediante Keycloak y Spring Security, protegiendo el acceso a los recursos del microservicio.