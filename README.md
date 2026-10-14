# clientes-service

Microservicio REST para gestionar clientes. Preparado para pruebas locales con Java 21, Spring Boot 4.1.1, PostgreSQL y Docker Compose.

> **Seguridad:** esta primera versión de desarrollo no incorpora autenticación. Úsala solo en local. Antes de conectarla a un entorno compartido o productivo, hay que proteger los endpoints con el JWT de tu servicio de autenticación y la configuración de seguridad de tu arquitectura.

## Requisitos

- Docker Engine con Docker Compose v2 (`docker compose`)
- No necesitas instalar Java ni Maven para la prueba con Docker.

## Arrancar con Docker

Desde el directorio `clientes-service`:

```bash
docker compose up --build -d
```

Ver logs:

```bash
docker compose logs -f clientes-service
```

Comprobar salud:

```bash
curl http://localhost:8083/actuator/health
```

Debe responder con un JSON que incluya `"status":"UP"`.

API base: `http://localhost:8083/clientes`

## Probar el CRUD con curl

### 1. Crear cliente

```bash
curl -i -X POST http://localhost:8083/clientes \
  -H 'Content-Type: application/json' \
  -d '{
    "nombre": "Ana",
    "apellidos": "García López",
    "email": "ana.garcia@example.com",
    "telefono": "600123123",
    "direccion": "Calle Mayor 10, Madrid"
  }'
```

La respuesta debe ser `201 Created` y contener el `id` generado.

### 2. Listar clientes

```bash
curl -i http://localhost:8083/clientes
```

### 3. Consultar uno

Sustituye `1` por el id devuelto al crear:

```bash
curl -i http://localhost:8083/clientes/1
```

### 4. Actualizar

```bash
curl -i -X PUT http://localhost:8083/clientes/1 \
  -H 'Content-Type: application/json' \
  -d '{
    "nombre": "Ana María",
    "apellidos": "García López",
    "email": "ana.garcia@example.com",
    "telefono": "600456456",
    "direccion": "Avenida de Europa 20, Pozuelo"
  }'
```

### 5. Eliminar

```bash
curl -i -X DELETE http://localhost:8083/clientes/1
```

Debe responder `204 No Content`.

## Parar y borrar datos

Parar los contenedores conservando los datos:

```bash
docker compose down
```

Borrar también el volumen de PostgreSQL (elimina los datos de prueba):

```bash
docker compose down -v
```

## Ejecutar sin Docker (opcional)

Necesitas Java 21, Maven y PostgreSQL. Crea la base de datos y usuario que aparecen en `src/main/resources/application.yml`, o define estas variables de entorno:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

Después:

```bash
mvn spring-boot:run
```

## Integración posterior con el gateway

Si el gateway se ejecuta directamente en tu equipo, puedes añadir una ruta `/clientes/**` hacia `http://localhost:8083`. Si también ejecutas el gateway en Docker, ambos contenedores deben compartir una red Docker y la URI de destino será `http://clientes-service:8083`.

No conectes todavía este servicio a una red compartida ni expongas sus endpoints fuera de tu máquina: primero añade la validación JWT.
