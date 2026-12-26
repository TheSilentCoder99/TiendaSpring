# Pruebas de API con Postman

## Preparación

1. Arranca la aplicación y asegúrate de que está conectada a MySQL:

   ```bash
   ./mvnw spring-boot:run
   ```

2. Usa una base de datos con datos de catálogo. En una base vacía, el inicializador carga categorías, marcas, etiquetas y productos de ejemplo.
3. En Postman, importa `Tienda API.postman_collection.json`.
4. Comprueba que la variable de colección `baseUrl` vale `http://localhost:8080` (o cámbiala si la aplicación escucha en otra dirección).
5. Ejecuta la colección completa en el orden definido. Las pruebas guardan los IDs de las respuestas para solicitar detalles y probar filtros sin depender de IDs fijos.

## Cobertura

- Listado de marcas, categorías, etiquetas y productos.
- Detalle de categoría y producto, además de productos asociados a una categoría.
- Filtros de productos por categoría, marca, texto y la combinación de los tres.
- Respuestas de recurso inexistente y parámetro de filtro inválido.
- Código HTTP, tipo de contenido, estructura JSON y consistencia de las relaciones devueltas.

La colección cubre las operaciones REST declaradas en `controller/api`; no incluye las rutas web Thymeleaf que usan formularios, redirecciones y permisos de sesión.

## Observaciones sobre el estado actual

Las pruebas expresan el contrato esperado y pueden detectar problemas de implementación existentes:

- `ApiTagController` comparte `GET /api/brands` con `ApiBrandController`, mientras que la colección espera que las etiquetas estén disponibles en `GET /api/tags`.
- `ApiProductController` acepta parámetros de filtro, pero actualmente devuelve siempre `findAll()`.
- El detalle de productos/categorías inexistentes debería responder con `404`; no hay un manejador específico de excepciones para la API.

Si una prueba falla, revisa el resultado HTTP y el cuerpo de respuesta en Postman; un error al arrancar la aplicación debe resolverse antes de ejecutar la colección.