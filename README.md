# Relatos de Papel (Act 2)

Proyecto de microservicios: catálogo de libros, pagos, API Gateway y frontend.

## Requisitos

- [Docker](https://docs.docker.com/get-docker/)
- [Docker Compose](https://docs.docker.com/compose/install/)

## Levantar el proyecto con Docker

Desde la **raíz del proyecto** (donde está `docker-compose.yml`):

```bash
docker compose up --build
```

Cuando todos los servicios estén arriba, tendrás:

| Servicio        | URL                      |
|-----------------|--------------------------|
| Eureka          | http://localhost:8761    |
| Catálogo (API)  | http://localhost:8082    |
| Pagos (API)     | http://localhost:8083    |
| API Gateway     | http://localhost:8762    |
| Frontend        | http://localhost:3000    |

## Otros comandos útiles

**Levantar en segundo plano:**
```bash
docker compose up --build -d
```

**Ver logs:**
```bash
docker compose logs -f
```

**Parar los contenedores:**
```bash
docker compose down
```

**Reconstruir sin caché (si cambias código):**
```bash
docker compose build --no-cache
docker compose up -d
```
