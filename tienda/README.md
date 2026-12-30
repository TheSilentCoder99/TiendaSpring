# Tienda

Proyecto de clase para practicar el desarrollo de una tienda web con Spring Boot. Permite consultar un catálogo, gestionar productos y tramitar pedidos, con permisos distintos según el tipo de usuario.

## Qué incluye

- Catálogo de productos con búsqueda y filtro por categoría.
- Gestión de productos, categorías, marcas y etiquetas.
- Registro e inicio de sesión.
- Creación y consulta de pedidos; los pedidos descuentan existencias.
- Roles de cliente, gestor y administrador, con acceso a distintas funciones.
- Una API de consulta para marcas y categorías.

## Tecnologías

- Java 17
- Spring Boot 4.2
- Spring MVC y Thymeleaf
- Spring Security
- Spring Data JPA e Hibernate
- MySQL
- Maven (se incluye el wrapper `mvnw`)

## Requisitos

- Java 17 o superior.
- MySQL en ejecución.
- Una base de datos llamada `tiendaLeveling` (o la que se indique en `DB_URL`).

Por defecto, la aplicación se conecta a `jdbc:mysql://localhost:3306/tiendaLeveling` y usa el usuario `sqluser`. La contraseña de MySQL se debe indicar en `DB_PASSWORD`; también se pueden cambiar la URL y el usuario con `DB_URL` y `DB_USERNAME`.

Por ejemplo, crea la base de datos desde MySQL:

```sql
CREATE DATABASE tiendaLeveling;
```

Configura las credenciales en la terminal antes de arrancar la aplicación (cambia los valores por los de tu instalación):

```bash
export DB_USERNAME=sqluser
export DB_PASSWORD=tu_contraseña_de_mysql
```

## Arrancar el proyecto

Desde la carpeta del proyecto, ejecuta:

```bash
./mvnw spring-boot:run
```

Después, abre [http://localhost:8080](http://localhost:8080) en el navegador. En Windows se puede usar `mvnw.cmd` en lugar de `./mvnw`.

Para ejecutar los tests:

```bash
./mvnw test
```

## Cuentas iniciales

Al iniciar, la aplicación crea los roles y puede crear cuentas de ejemplo con estas variables de entorno:

| Cuenta | Rol | Variables de entorno |
| --- | --- | --- |
| `Administrador` | Administrador | `ADMIN_EMAIL`, `ADMIN_PASSWORD` |
| `gestor` | Gestor | `GESTOR_EMAIL`, `GESTOR_PASSWORD` |
| `cliente` | Cliente | `CUSTOMER_PASSWORD` |

Las cinco variables deben estar definidas para que la aplicación arranque y las contraseñas deben tener al menos seis caracteres. El correo de la cuenta `cliente` se establece como `cliente@tienda.local`; también puedes registrarte desde la propia aplicación como cliente.

Por ejemplo, además de las variables de MySQL configuradas antes:

```bash
export ADMIN_EMAIL=admin@tienda.local
export ADMIN_PASSWORD=una_contraseña_segura
export GESTOR_EMAIL=gestor@tienda.local
export GESTOR_PASSWORD=otra_contraseña_segura
export CUSTOMER_PASSWORD=contraseña_cliente
```

La primera vez que se inicia con el catálogo vacío, se cargan algunos productos y datos de ejemplo. Hibernate actualiza el esquema de la base de datos al arrancar (`spring.jpa.hibernate.ddl-auto=update`).

## Rutas de consulta

- `/products`: catálogo de productos.
- `/api/brands`: listado de marcas en formato JSON.
- `/api/categories`: listado de categorías en formato JSON.
- `/api/categories/{id}`: detalle de una categoría en formato JSON.
- `/api/categories/{id}/products`: productos asociados a una categoría en formato JSON.

Las páginas de gestión y pedidos requieren iniciar sesión y los permisos dependen del rol asignado.

## Pruebas de API con Postman

La colección de Postman está en `postman/Tienda API.postman_collection.json`. Incluye pruebas de los endpoints REST bajo `/api`, validaciones de las respuestas JSON, filtros del catálogo y casos de recursos inexistentes. Para importarla y ejecutarla, consulta `postman/README.md`.

## Estructura del proyecto

- `src/main/java`: aplicación Java, configuración, controladores, servicios, modelos y repositorios.
- `src/main/resources/templates`: páginas Thymeleaf.
- `src/main/resources/application.properties`: configuración de la aplicación y conexión a la base de datos.
- `src/test/java`: tests del proyecto.