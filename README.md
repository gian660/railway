# Relatos de Papel (Act 2)

Proyecto de microservicios: catalogo de libros, pagos, busqueda, API Gateway y frontend.

## Desarrollo local con Docker Compose

Requisitos:

- [Docker](https://docs.docker.com/get-docker/)
- [Docker Compose](https://docs.docker.com/compose/install/)

Desde la raiz del proyecto:

```bash
docker compose up --build
```

Servicios esperados en local:

| Servicio | URL |
|---|---|
| Eureka | http://localhost:8761 |
| Catalogo | http://localhost:8082 |
| Pagos | http://localhost:8083 |
| Busqueda | http://localhost:8086 |
| API Gateway | http://localhost:8762 |
| Frontend | http://localhost:3000 |

Comandos utiles:

```bash
docker compose up --build -d
docker compose logs -f
docker compose down
docker compose build --no-cache
docker compose up -d
```

## Deploy en Railway (monorepo)

Crea un servicio por carpeta y configura el `Root Directory`:

- `eureka-server`
- `ms-books-catalogue`
- `ms-books-payments`
- `ms-books-search`
- `api-gateway`
- `front-end-relatos`

Railway inyecta `PORT` automaticamente, y los servicios ya estan configurados para usarlo.

### Variables recomendadas por servicio

`eureka-server`

- Sin variables obligatorias adicionales.

`ms-books-catalogue`

- `EUREKA_URL=http://<PRIVATE_DOMAIN_EUREKA>/eureka`

`ms-books-payments`

- `EUREKA_URL=http://<PRIVATE_DOMAIN_EUREKA>/eureka`
- `CATALOGUE_URL=http://<PRIVATE_DOMAIN_GATEWAY>/ms-books-catalogue`
- `CATALOGUE_URL_FALLBACK=http://<PRIVATE_DOMAIN_CATALOGUE>`

`ms-books-search`

- `EUREKA_URL=http://<PRIVATE_DOMAIN_EUREKA>/eureka`
- `CATALOGUE_BASE_URL=http://<PRIVATE_DOMAIN_GATEWAY>/ms-books-catalogue`
- `ELASTICSEARCH_HOST=<your-elasticsearch-host>`
- `ELASTICSEARCH_USER=<your-elasticsearch-user>`
- `ELASTICSEARCH_PASSWORD=<your-elasticsearch-password>`

`api-gateway`

- `EUREKA_URL=http://<PRIVATE_DOMAIN_EUREKA>/eureka`
- `ALLOWED_ORIGINS=https://<PUBLIC_DOMAIN_FRONTEND>`

`front-end-relatos`

- Build arg / env: `VITE_API_BASE_URL=https://<PUBLIC_DOMAIN_GATEWAY>`

## Notas

- No dejes secretos en `application.yml`. Usa variables en Railway.
- Si cambias dominios, actualiza `ALLOWED_ORIGINS` y `VITE_API_BASE_URL`.
