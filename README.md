# GuauMiau - Backend

Backend de la tienda de mascotas GuauMiau. Son tres microservicios hechos con Spring Boot, cada uno con su propia base de datos MySQL. El frontend en React está en el repositorio [pagina-mascotas](https://github.com/punished-dog/pagina-mascotas).

| Microservicio | Puerto | Base de datos | Qué hace |
|---|---|---|---|
| ms-usuarios | 8081 | guaumiau_usuarios | Registro, inicio de sesión con JWT, perfil y usuarios |
| ms-productos | 8082 | guaumiau_productos | Categorías, productos, ofertas y stock |
| ms-ventas | 8083 | guaumiau_ventas | Boletas, estados de despacho y reportes |

Todas las rutas empiezan con `/api/v1`.

## Lo que se necesita

- JDK 21
- MySQL 8 (sirve XAMPP o Laragon)
- Maven, o el que trae IntelliJ
- Node.js para el frontend

## Cómo ejecutarlo

1. Crear las bases de datos ejecutando `bd/crear_bases.sql` en MySQL Workbench. Si no se crean, cada microservicio las crea solo al partir.
2. Copiar `.env.example` como `.env` en la carpeta principal del repositorio y completar la contraseña de MySQL y una clave para el JWT de al menos 32 caracteres. El archivo `.env` no se sube a GitHub.
3. Levantar los tres microservicios, cada uno desde su carpeta. Primero `ms-usuarios` y `ms-productos`, después `ms-ventas`:

```
cd ms-usuarios
./mvnw spring-boot:run
```

En Windows es `mvnw.cmd spring-boot:run`. También se puede abrir cada carpeta en IntelliJ y ejecutar la clase `...Application`.

4. Levantar el frontend con `npm install` y `npm start`.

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
- Los tres microservicios validan el token con la misma clave secreta.
- Sin token se responde 401 y con un rol sin permiso se responde 403.

| Rol | Puede |
|---|---|
| Administrador | Todo |
| Vendedor | Ver productos y su detalle, ver boletas y su detalle |
| Cliente | Comprar, ver su perfil y sus compras |
