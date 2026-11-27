# GuauMiau - Backend

Backend de la tienda de mascotas GuauMiau. Son tres microservicios hechos con Spring Boot, cada uno con su propia base de datos MySQL. El frontend en React está en el repositorio [pagina-mascotas](https://github.com/punished-dog/pagina-mascotas).

| Microservicio | Puerto | Base de datos | Qué hace |
|---|---|---|---|
| ms-usuarios | 8081 | guaumiau_usuarios | Registro, inicio de sesión con JWT, perfil y usuarios |
| ms-productos | 8082 | guaumiau_productos | Categorías, productos, ofertas y stock |
| ms-ventas | 8083 | guaumiau_ventas | Boletas, estados de despacho y reportes |

Todas las rutas empiezan con `/api/v1`.

## Lo que se necesita

- Docker Desktop (para la opción 1)
- O bien JDK 21, MySQL 8 e IntelliJ IDEA (para la opción 2)
- Node.js para el frontend

## Opción 1: ejecutar con Docker

Con Docker Desktop encendido, desde la carpeta principal del repositorio:

```
docker compose up -d --build
```

Se levantan cuatro contenedores:

| Contenedor | Qué es | Puerto en tu PC |
|---|---|---|
| guaumiau-mysql | MySQL 8.4 con las tres bases de datos | 3307 (para no chocar con un MySQL local) |
| guaumiau-ms-usuarios | ms-usuarios | 8081 |
| guaumiau-ms-productos | ms-productos | 8082 |
| guaumiau-ms-ventas | ms-ventas | 8083 |

Los microservicios esperan a que MySQL esté listo antes de partir. Dentro de Docker, ms-ventas encuentra a ms-productos por su nombre (`http://ms-productos:8082`).

| Acción | Comando |
|---|---|
| Ver los logs de un servicio | `docker compose logs -f ms-ventas` |
| Detener todo | `docker compose down` |
| Detener y borrar los datos | `docker compose down -v` |
| Recompilar después de cambiar código | `docker compose up -d --build` |

Para ver la base desde MySQL Workbench: `localhost`, puerto `3307`, usuario `root`, contraseña `root`.

## Opción 2: ejecutar desde IntelliJ

1. Encender MySQL (por ejemplo con XAMPP). Las bases se crean solas; también se puede ejecutar `bd/crear_bases.sql`.
2. Si MySQL tiene contraseña, copiar `.env.example` como `.env` en la carpeta principal y escribirla en `DB_PASSWORD`. El archivo `.env` no se sube a GitHub.
3. Abrir cada carpeta (`ms-usuarios`, `ms-productos`, `ms-ventas`) y ejecutar su clase `...Application`, o desde la terminal:

```
cd ms-usuarios
./mvnw spring-boot:run
```

En Windows es `mvnw.cmd spring-boot:run`. Conviene levantar `ms-ventas` al final.

## Frontend

En la carpeta del frontend: `npm install` y `npm start`. Se abre en http://localhost:3000.

Al partir por primera vez, cada microservicio carga datos de ejemplo: las categorías y productos de la tienda, algunas boletas y estos usuarios:

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@duoc.cl | admin123 |
| Vendedor | vendedor@duoc.cl | vende123 |
| Cliente | camila@gmail.com | cami2024 |

## Documentación de la API

Con los microservicios encendidos, Swagger queda en:

- http://localhost:8081/swagger-ui.html
- http://localhost:8082/swagger-ui.html
- http://localhost:8083/swagger-ui.html

Para probar un endpoint protegido, primero se hace login en `/api/v1/auth/login`, se copia el `accessToken` y se pega en el botón **Authorize**.

En la carpeta `postman` está la colección con las pruebas de la API. Se importa en Postman y se ejecuta completa con el Runner.

## Pruebas unitarias

Cada microservicio tiene pruebas con JUnit y Mockito de su lógica de negocio:

```
cd ms-ventas
./mvnw test
```

## Seguridad

- Las contraseñas se guardan encriptadas con BCrypt.
- Al iniciar sesión se entregan dos tokens: un access token que dura 15 minutos y un refresh token que dura 7 días.
- Los tres microservicios validan el token con la misma clave secreta. La clave que viene en `application.properties` es solo para desarrollo; en producción se define con la variable `JWT_SECRETO`.
- Sin token se responde 401 y con un rol sin permiso se responde 403.

| Rol | Puede |
|---|---|
| Administrador | Todo |
| Vendedor | Ver productos y su detalle, ver boletas y su detalle |
| Cliente | Comprar, ver su perfil y sus compras |
