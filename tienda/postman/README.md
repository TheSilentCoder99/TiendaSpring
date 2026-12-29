# Pruebas de API con Postman

## Preparación

1. Arranca la aplicación y asegúrate de que está conectada a MySQL:

   ```bash
   ./mvnw spring-boot:run
   ```

2. Usa una base de datos con datos de catálogo. Si las tablas del catálogo están vacías, el inicializador crea categorías, marcas, etiquetas y productos de ejemplo.
3. En Postman, importa `Tienda API.postman_collection.json`.
4. Comprueba que la variable de colección `baseUrl` vale `http://localhost:8080` (o cámbiala si la aplicación escucha en otra dirección).
5. Ejecuta la colección completa en el orden definido. Las pruebas guardan los IDs y el nombre del primer producto para solicitar detalles y probar filtros sin depender de IDs fijos.

## Cobertura

- Listado de marcas, categorías, etiquetas y productos.
- Detalle de categoría y producto, además de productos asociados a una categoría.
- Filtros de productos por categoría, marca y texto, tanto individualmente como en las tres combinaciones por parejas y con los tres parámetros juntos.
- Respuestas de recurso inexistente y parámetro de filtro inválido.
- Código HTTP, tipo de contenido, estructura JSON y consistencia de las relaciones devueltas.

La colección cubre las operaciones REST de consulta declaradas en `controller/api`; no incluye las rutas web Thymeleaf. La consulta de productos de una categoría usa la ruta declarada actualmente por el controlador: `GET /api/categories/categories/{id}/products`.

Las solicitudes de detalle y filtros dependen de los valores capturados por las solicitudes de listado, por lo que conviene ejecutar la colección completa en orden. Si falla una prueba, revisa el resultado HTTP y el cuerpo de respuesta en Postman; un error al arrancar la aplicación debe resolverse antes de ejecutar la colección.