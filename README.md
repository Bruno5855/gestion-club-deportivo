# Sistema de Gestión de un Club Deportivo

Backend para la administración integral de un club deportivo, desarrollado con **Java 21, Spring Boot y una arquitectura de microservicios**.

El sistema permite administrar socios, cuotas, equipos, entrenadores, actividades deportivas, instalaciones y agendas. Los servicios se encuentran desacoplados por dominio y se integran mediante un API Gateway.

El proyecto incorpora autenticación y autorización centralizadas con Keycloak, persistencia independiente por microservicio y despliegue mediante Docker Compose.

## Arquitectura

La solución está organizada en tres microservicios principales, un API Gateway y una biblioteca compartida.

| Componente | Responsabilidad |
|---|---|
| `ms-socios` | Administración de socios, estados, cuotas y vencimientos. |
| `ms-equipos` | Gestión de deportes, categorías, equipos, entrenadores, participantes, entrenamientos y partidos. |
| `ms-agendas` | Administración de instalaciones, agendas, disponibilidad, turnos y ocupaciones. |
| `api-gateway` | Punto de entrada centralizado y enrutamiento de solicitudes. |
| `club-exceptions` | Biblioteca compartida para el manejo de excepciones del dominio. |

Cada microservicio cuenta con su propia base de datos PostgreSQL, manteniendo la separación de persistencia y responsabilidades entre dominios.

## Funcionalidades

### Socios y cuotas
- Alta, consulta, modificación y baja de socios.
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
- Configuración de agendas y disponibilidad.
- Generación de agendas mensuales.
- Consulta de disponibilidad y ocupaciones.
- Gestión de turnos y sus estados.
- Registro de cancelaciones y liberaciones de instalaciones.
- Validación climática de actividades.

### Integraciones
- Comunicación entre microservicios mediante clientes HTTP.
- Enrutamiento centralizado mediante API Gateway.
- Consulta de información meteorológica mediante Open-Meteo.

## Seguridad

La autenticación y autorización se implementan mediante **Keycloak y Spring Security**.

Características principales:
- OAuth 2.0.
- JSON Web Tokens (JWT).
- Validación de tokens mediante claves públicas JWK.
- Control de acceso basado en roles.
- Autorización de operaciones mediante reglas de seguridad.
- Clientes de servicio para comunicación autenticada entre microservicios.

## Tecnologías

| Categoría | Tecnologías |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot |
| Enrutamiento | Spring Cloud Gateway |
| Persistencia | Spring Data JPA, Hibernate |
| Seguridad | Spring Security, OAuth 2.0, JWT |
| Identidad | Keycloak 24 |
| Base de datos | PostgreSQL 18 |
| Documentación | SpringDoc OpenAPI |
| Validaciones | Spring Validation |
| Construcción | Maven |
| Contenedores | Docker, Docker Compose |
| API externa | Open-Meteo |

## Estructura del proyecto

```text
gestion-club-deportivo/
│
├── api-gateway/
├── club-exceptions/
├── ms-agendas/
├── ms-equipos/
├── ms-socios/
│
├── keycloak/
│   └── import/
│
├── docker-compose.yml
├── .env.example
├── .gitignore
├── .dockerignore
└── README.md
```

Cada microservicio contiene su propio código fuente, configuración de Maven y Dockerfile.

## Ejecución local

### Requisitos previos

- Java 21.
- Docker Desktop.
- Docker Compose.
- Git.

### 1. Clonar el repositorio

```bash
git clone https://github.com/Bruno5855/gestion-club-deportivo.git
cd gestion-club-deportivo
```

### 2. Configurar las variables de entorno

Crear el archivo `.env` a partir de la plantilla:

En PowerShell:

```powershell
Copy-Item .env.example .env
```

Completar las credenciales locales necesarias en `.env`, incluyendo las contraseñas de las bases de datos y los secretos de los clientes de Keycloak.

**Importante:** los valores de `.env.example` son marcadores de ejemplo. Deben reemplazarse por credenciales válidas antes de iniciar los servicios.

### 3. Configurar Keycloak

Keycloak utiliza el realm `tp-backend`, cuya configuración se encuentra en `keycloak/import`.

Docker Compose monta esta carpeta y ejecuta Keycloak con la opción `--import-realm`, permitiendo importar la configuración automáticamente durante el inicio inicial.

Es necesario verificar que los clientes, roles y credenciales estén correctamente configurados. Los secretos de los clientes deben coincidir con las variables correspondientes del archivo `.env`.

La importación inicial requiere una base de datos de Keycloak sin un realm previamente existente con ese nombre.

### 4. Iniciar los servicios

Construir las imágenes e iniciar los contenedores:

```bash
docker compose up --build
```

Para ejecutarlos en segundo plano:

```bash
docker compose up --build -d
```

### 5. Detener los servicios

```bash
docker compose down
```

Para detenerlos y eliminar también los volúmenes de las bases de datos:

```bash
docker compose down -v
```

**Advertencia:** `docker compose down -v` elimina los datos persistidos en los volúmenes de Docker.

## Puertos

| Servicio | Puerto local |
|---|---:|
| API Gateway | 8080 |
| Keycloak | 8084 |
| PostgreSQL - Agendas | 5433 |
| PostgreSQL - Socios | 5434 |
| PostgreSQL - Equipos | 5435 |
| PostgreSQL - Keycloak | 5436 |

Los microservicios se comunican internamente mediante la red de Docker Compose.

## Documentación de APIs

La documentación OpenAPI de los microservicios está centralizada a través del API Gateway:

| Microservicio | Documentación |
|---|---|
| Agendas | `http://localhost:8080/docs/agendas` |
| Equipos | `http://localhost:8080/docs/equipos` |
| Socios | `http://localhost:8080/docs/socios` |

Los endpoints protegidos requieren un token de autenticación válido.

## Pruebas

Los módulos contienen pruebas de contexto de Spring Boot mediante `@SpringBootTest`, orientadas a verificar la carga del contexto de aplicación.

La cobertura de pruebas funcionales y de integración puede ampliarse en futuras iteraciones.

## Contexto del proyecto

Proyecto académico grupal desarrollado en el marco de Ingeniería en Sistemas de Información de la **Universidad Tecnológica Nacional – Facultad Regional Córdoba (UTN FRC)**.

## Arquitectura

El sistema utiliza una arquitectura de microservicios
desplegada mediante Docker Compose.

![Diagrama de arquitectura](docs/diagrama-contenedores.png)