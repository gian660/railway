# Instrucciones: bulk de libros y peticiones

## Cómo hacer el bulk (indexar todos los libros en el search)

1. **Ruta del body:** en este mismo microservicio está el JSON con todos los libros listos para bulk:
   - **Archivo:** `ms-books-search/index-books-direct-body.json`
   - (Ruta absoluta desde la raíz del repo: `relatos-de-papel-completo-act2/ms-books-search/index-books-direct-body.json`)

2. **Ejecutar el bulk:** envía una petición **POST** con ese archivo como body:
   - **Directo al microservicio (puerto 8086):**
     - **URL:** `POST http://localhost:8086/books/bulk`
     - **Body:** contenido de `index-books-direct-body.json` (array de libros con `id`, `title`, `author`, `publicationDate`, `category`, `rating`, `price`).
   - **O bien a través del API Gateway (puerto 8762):**
     - **URL:** `POST http://localhost:8762/ms-books-search/books/bulk`
     - **Headers:** `X-Gateway-Request: true`, `Content-Type: application/json`
     - **Body:** el mismo array de libros (o el formato gateway con `targetMethod`, `queryParams` y `body` según cómo esté configurado el gateway).

3. Asegúrate de que el ms-books-search esté levantado (y Bonsai/OpenSearch accesible) antes de lanzar el bulk.

---

## Dónde están todas las peticiones del proyecto

Todas las peticiones (búsqueda, bulk, catálogo, pagos, etc.) están documentadas en:

- **Archivo:** `rutas-controller.md` en la **raíz del proyecto**
- **Ruta desde aquí:** `../rutas-controller.md`

Ahí encontrarás URLs, ejemplos de body y el uso del gateway para GET/POST de búsqueda, bulk y resto de microservicios.

