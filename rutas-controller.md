# Llamadas al API Gateway (para Bruno / Postman)

Todas las llamadas al gateway se hacen con **POST**. El método real (GET, POST, PUT, etc.) va dentro del body.

## Configuración común

- **URL base:** `http://localhost:8762`
- **Header obligatorio:** `X-Gateway-Request: true`
- **Content-Type:** `application/json`
- **Body:** siempre JSON con esta estructura:

```json
{
  "targetMethod": "GET",
  "queryParams": {},
  "body": null
}
```

- `targetMethod`: `GET`, `POST`, `PUT`, `PATCH` o `DELETE`
- `queryParams`: objeto con query params (ej. `{ "title": ["soledad"] }`). Vacío `{}` si no hay.
- `body`: para GET/DELETE usar `null`. Para POST/PUT/PATCH, el objeto que espera el microservicio.

---

## Catálogo (ms-books-catalogue)

### Listar todos los libros (GET)

- **URL:** `POST http://localhost:8762/ms-books-catalogue/books`
- **Headers:** `X-Gateway-Request: true`, `Content-Type: application/json`
- **Body:**

```json
{
  "targetMethod": "GET",
  "queryParams": {},
  "body": null
}
```

### Listar libros con filtros (GET con query params)

- **URL:** `POST http://localhost:8762/ms-books-catalogue/books`
- **Body (ej. filtrar por título):**

```json
{
  "targetMethod": "GET",
  "queryParams": {
    "title": ["soledad"]
  },
  "body": null
}
```

### Obtener un libro por ID (GET)

- **URL:** `POST http://localhost:8762/ms-books-catalogue/books/1`
- **Body:**

```json
{
  "targetMethod": "GET",
  "queryParams": {},
  "body": null
}
```

### Crear libro (POST)

- **URL:** `POST http://localhost:8762/ms-books-catalogue/books`
- **Body:**

```json
{
  "targetMethod": "POST",
  "queryParams": {},
  "body": {
    "title": "Cien años de soledad",
    "author": "Gabriel García Márquez",
    "publicationDate": "1967-05-30",
    "category": "Ficción",
    "isbn": "978-3-16-148410-0",
    "rating": 5,
    "price": 19.99,
    "description": "Una de las obras más importantes del realismo mágico.",
    "imgUrl": "https://ejemplo.com/portada.jpg",
    "visible": true,
    "stock": 10
  }
}
```

### Categorías (GET)

- **URL:** `POST http://localhost:8762/ms-books-catalogue/books/categories`
- **Body:**

```json
{
  "targetMethod": "GET",
  "queryParams": {},
  "body": null
}
```

---

## Búsqueda (ms-books-search)

### Buscar libros (GET)

- **URL:** `POST http://localhost:8762/ms-books-search/books`
- **Body (sin filtros):**

```json
{
  "targetMethod": "GET",
  "queryParams": {},
  "body": null
}
```

- **Body (con filtros, ej. título y agregación):**

```json
{
  "targetMethod": "GET",
  "queryParams": {
    "title": ["harry"],
    "aggregate": ["true"]
  },
  "body": null
}
```

### Un libro por ID (GET)

- **URL:** `POST http://localhost:8762/ms-books-search/books/1`
- **Body:**

```json
{
  "targetMethod": "GET",
  "queryParams": {},
  "body": null
}
```

### Rellenar el índice (libros para que la búsqueda encuentre algo)

El search usa Bonsai/OpenSearch; si el índice está vacío, la búsqueda no devuelve resultados. Para rellenarlo:

1. **Obtén los libros del catálogo:** llamada GET al catálogo (ver arriba), que devuelve la lista de libros.
2. **Indexa en el search:** por cada libro, o en bloque:

**Indexar un libro (POST):**

- **URL:** `POST http://localhost:8762/ms-books-search/books`
- **Headers:** `X-Gateway-Request: true`, `Content-Type: application/json`
- **Body:** (método real POST, el libro va en `body`)

```json
{
  "targetMethod": "POST",
  "queryParams": {},
  "body": {
    "id": 1,
    "title": "Cien años de soledad",
    "author": "Gabriel García Márquez",
    "publicationDate": "1967-05-30",
    "category": "Ficción",
    "rating": 5,
    "price": 19.99
  }
}


## Pagos (ms-books-payments)

Las llamadas a pagos siguen el mismo patrón: **POST** al gateway, header `X-Gateway-Request: true`, body con `targetMethod`, `queryParams` y `body` según el endpoint.
