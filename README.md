# Sistema de Gestión de un Club Deportivo

Backend para la administración de un club deportivo, desarrollado mediante una arquitectura de microservicios con Java y Spring Boot.

El sistema permite gestionar socios, cuotas, equipos, entrenadores, actividades deportivas, entrenamientos, partidos, agendas e instalaciones. Los distintos servicios se comunican mediante APIs REST y están integrados a través de un API Gateway.

## Arquitectura

El proyecto utiliza una arquitectura distribuida compuesta por tres microservicios principales, un API Gateway y una biblioteca compartida de excepciones.

### Componentes

| Componente | Responsabilidad |
|---|---|
| `ms-socios` | Administración de socios, estados, cuotas y vencimientos. |
| `ms-equipos` | Gestión de equipos, deportes, entrenadores, participantes, entrenamientos, partidos y convocatorias. |
| `ms-agendas` | Administración de instalaciones deportivas, agendas, turnos, disponibilidad y ocupaciones. |
| `api-gateway` | Punto de entrada centralizado y enrutamiento de solicitudes hacia los microservicios. |
| `club-exceptions` | Biblioteca compartida para el manejo de excepciones del dominio. |

Cada microservicio dispone de su propia base de datos PostgreSQL, manteniendo separada la persistencia de cada dominio.

## Funcionalidades principales

### Gestión de socios y cuotas
- Registro, consulta, modificación y baja de socios.
- Administración de estados de socios.
- Gestión de cuotas y sus estados.
- Consulta de cuotas pendientes y vencidas.
- Generación de cuotas por período y validación de vencimientos.
- Consulta de información de socios y su relación con equipos.

### Gestión deportiva
- Administración de deportes y categorías de edad.
- Gestión de equipos y entrenadores.
- Administración de participantes.
- Definición de entrenamientos y generación de entrenamientos concretos.
- Gestión de partidos, resultados y convocatorias.
- Suspensión, cancelación y reprogramación de actividades.
- Consulta de reportes de equipos y actividades.

### Agendas e instalaciones
- Administración de instalaciones deportivas.
- Configuración de agendas y definiciones de disponibilidad.
- Generación de agendas mensuales.
- Consulta de disponibilidad y ocupaciones.
- Gestión de turnos y sus estados.
- Registro de cancelaciones y liberaciones de instalaciones.
- Validación climática de actividades.

### Integración con servicios externos
- Consulta de información meteorológica mediante la API de Open-Meteo.
- Integración entre microservicios mediante clientes HTTP.
- Comunicación centralizada a través del API Gateway.

## Seguridad

La autenticación y autorización están implementadas mediante Keycloak y Spring Security.

El sistema utiliza:
- OAuth 2.0.
- JSON Web Tokens (JWT).
- Validación de tokens mediante los endpoints JWK de Keycloak.
- Roles y permisos para controlar el acceso a los recursos.
- Clientes de servicio para la comunicación autenticada entre microservicios.

## Tecnologías utilizadas

**Lenguaje y plataforma**
- Java 21
- Spring Boot
- Maven

**Backend**
- Spring Web MVC
- Spring Cloud Gateway
- Spring Data JPA
- Spring Security
- Spring Validation
- Spring OAuth2 Resource Server
- SpringDoc OpenAPI

**Bases de datos**
- PostgreSQL 18

**Autenticación**
- Keycloak 24
- OAuth 2.0
- JWT

**Infraestructura**
- Docker
- Docker Compose

**Servicios externos**
- Open-Meteo API

## Estructura del proyecto

```text
gestion-club-deportivo/
│
├── api-gateway/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── club-exceptions/
│   ├── src/
│   └── pom.xml
│
├── ms-agendas/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── ms-equipos/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── ms-socios/
│   ├── src/
│   ├── Dockerfile
│   └── pom.xml
│
├── keycloak/
│   └── Configuración local del realm
│
└── docker-compose.yml
```

## Ejecución local

### Requisitos

- Java 21.
- Docker Desktop.
- Docker Compose.
- Git.

### Configuración

El proyecto utiliza variables de entorno para configurar las conexiones a las bases de datos y los clientes de Keycloak.

1. Crear un archivo `.env` a partir de `.env.example`.
2. Completar las credenciales locales necesarias.
3. Configurar el realm `tp-backend` en Keycloak.
4. Crear y configurar los clientes y roles requeridos por los microservicios.
5. Verificar que las credenciales de los clientes coincidan con las variables de entorno.
6. Disponer del archivo de importación local del realm en la carpeta `keycloak`, sin publicarlo.

La configuración de Docker Compose debe estar preparada para leer las credenciales desde las variables de entorno.

### Iniciar los servicios

Una vez completada la configuración:

```bash
docker compose up --build
```

Para ejecutar los servicios en segundo plano:

```bash
docker compose up --build -d
```

Para detener los contenedores:

```bash
docker compose down
```

Para detenerlos y eliminar también los volúmenes de las bases de datos:

```bash
docker compose down -v
```

**Advertencia:** el último comando elimina los datos persistidos en los volúmenes de Docker.

## Puertos utilizados

| Servicio | Puerto local |
|---|---:|
| API Gateway | 8080 |
| Keycloak | 8084 |
| PostgreSQL - Agendas | 5433 |
| PostgreSQL - Socios | 5434 |
| PostgreSQL - Equipos | 5435 |
| PostgreSQL - Keycloak | 5436 |

Los microservicios se comunican internamente dentro de la red de Docker Compose.

## Documentación de APIs

La documentación OpenAPI de los microservicios está centralizada a través del API Gateway:

- Agendas: `http://localhost:8080/docs/agendas`
- Equipos: `http://localhost:8080/docs/equipos`
- Socios: `http://localhost:8080/docs/socios`

Los endpoints de negocio requieren autenticación mediante un token válido, según la configuración de seguridad.

## Pruebas

Los módulos contienen pruebas de contexto de Spring Boot (`@SpringBootTest`) para verificar la carga del contexto de aplicación.

La cobertura de pruebas funcionales y de integración puede ampliarse en futuras iteraciones.

## Estado del proyecto

Proyecto académico grupal desarrollado en el marco de Ingeniería en Sistemas de Información de la Universidad Tecnológica Nacional, Facultad Regional Córdoba.