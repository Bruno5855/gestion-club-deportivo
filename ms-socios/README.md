# Microservicio de Socios

Microservicio encargado de administrar los socios de un club deportivo y gestionar la información relacionada con sus cuotas y estados.

## Funcionalidades

- Alta, consulta, modificación y baja de socios.
- Habilitación e inhabilitación de socios.
- Consulta de socios por DNI, equipo y estado.
- Administración y consulta de cuotas.
- Registro de pagos y consulta de cuotas pendientes y vencidas.
- Generación de cuotas por período y validación de vencimientos.
- Generación de reportes de socios.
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

Implementa autenticación y validación de tokens JWT mediante Keycloak y Spring Security. También utiliza credenciales de servicio para la comunicación entre microservicios.