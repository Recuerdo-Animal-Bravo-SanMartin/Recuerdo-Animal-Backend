# Recuerdo Animal — Backend V2

Proyecto académico DSY1104. Base: backend Workbench del compañero; ampliaciones de Backend V1. Java 21, Maven, Spring Boot 3.5.7, JPA, MySQL 8, Lombok, JJWT y Swagger.

## Inicio en VS Code (Windows PowerShell)
1. Instalar JDK 21, Maven 3.9+, MySQL Server 8 y Workbench. En VS Code instalar Extension Pack for Java y Spring Boot Extension Pack.
2. Ejecutar `database/01_crear_bd_y_datos.sql` en Workbench como root **una sola vez** sobre una BD nueva. Crea `recuerdo_animal_v2` y `recuerdo_v2`; no modifica las bases anteriores. Reemplazar TU_CLAVE_DE_MYSQL por una contraseña personal antes de ejecutar el script. El script 99 elimina exclusivamente la BD V2: no usar salvo que se quiera perder sus datos.
3. Abrir la carpeta del backend y ejecutar:

```powershell
$env:DB_USER='recuerdo_v2'
$env:DB_NAME='recuerdo_animal_v2'
$env:DB_PASSWORD='TU_CLAVE_DE_MYSQL'
$env:ADMIN_PASSWORD='REEMPLAZAR_POR_CLAVE_PRIVADA'

$bytes=New-Object byte[] 48
$rng=[System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$env:JWT_SECRET=[Convert]::ToBase64String($bytes)

mvn test
mvn spring-boot:run
```

Guardar el secreto fuera del repositorio y reutilizarlo entre reinicios si se quiere conservar la validez de JWT. `.env.example` es solo referencia: Spring no carga automáticamente ese archivo. Puerto 8080. Hibernate update para desarrollo local. No desplegar con credenciales demo ni sin HTTPS.

Swagger: http://localhost:8080/swagger-ui/index.html. API: http://localhost:8080/api/productos.

El administrador usa ADMIN_PASSWORD. Los clientes se registran mediante POST /api/auth/register.

## Contrato REST
- GET /api/productos y /api/categorias (también /{id}): público. POST, PUT /{id}, DELETE /{id}: ADMIN. Producto recibe nombre, categoria (nombre), precio, descripcion, imagenUrl; categoría recibe nombre. Relación persistente por categoria_id.
- POST /api/auth/login: {usuario, clave}. Respuesta {accessToken, refreshToken, sesion:{id,usuario,nombre,rol,expira}}; expira en milisegundos Unix.
- POST /api/auth/refresh y /logout: {refreshToken}; renovación rota token y devuelve mismo contrato que login; logout devuelve 204. GET /api/auth/me: Bearer JWT, devuelve sesión con expiración real.
- POST /api/pedidos: USER; nombre, correo, direccion, telefono, comuna, mascota, tipoMascota, fechaServicio (YYYY-MM-DD), plan, peso, zona, items [{id,cantidad}]. El servidor calcula total; no se procesa pago real.
- GET /api/pedidos: ADMIN. GET /api/pedidos/mis-pedidos: USER. Respuesta de pedido: id,nombre,total,plan,mascota,fecha,items [{productoId,nombre,cantidad,precioUnitario}].

## Diseño y límites
Se conserva arquitectura del compañero, roles normalizados, DTO, CORS, manejo centralizado de excepciones y scripts SQL. Se añade PrecioService, PedidoService, pedidos/detalles y refresh tokens opacos almacenados como SHA-256 con bloqueo transaccional y rotación. Detalle guarda una instantánea del producto, no FK al catálogo, para conservar historial tras borrado. El bloqueo de login se mantiene en memoria (se reinicia con el servidor). JWT de acceso dura 30 min por defecto; logout no revoca inmediatamente JWT ya emitidos. Refresh dura 24 h desde cada emisión; no hay limpieza automática de expirados ni detección de reutilización por familia. Solución académica, no producción.

## Verificación pendiente
No se pudo compilar Java: Maven no está instalado en el entorno de generación. Tampoco se ejecutó MySQL. Incluye tres pruebas unitarias de precios, no ejecutadas. Verificar CRUD, 401/403, cuenta inactiva, refresh rotativo, logout, recarga, compra y persistencia. No publicar datos reales de clientes.

## Docker y actualización

Conservar el `.env` local y el volumen existente. Agregar `ADMIN_PASSWORD` (aleatoria, 12 caracteres como mínimo y máximo 72 bytes UTF-8), `FRONTEND_CONTEXT` (ruta relativa al backend), `FRONTEND_BIND=127.0.0.1`. Para carpetas originales anidadas usar `FRONTEND_CONTEXT=../../RECUERDO_ANIMAL_FRONTEND_V13`; para repositorios hermanos usar el valor de `.env.example`. En instalación nueva copiar `.env.example` a `.env` y completar todos los secretos. Mantener DB_NAME=recuerdo_animal_v2 porque los scripts SQL usan ese nombre.

Ejecutar `docker compose config --quiet` y `docker compose up -d --build`. No ejecutar `down -v` sobre datos que se desean conservar. El catálogo se inicializa únicamente mediante SQL en un volumen nuevo (o mediante el script manual); Java no repone productos borrados. La contraseña de admin se sincroniza con ADMIN_PASSWORD al arrancar y se revocan sus refresh tokens si cambia. Las cuentas antiguas que conservan la contraseña de demostración se desactivan sin borrar pedidos. Los JWT de acceso antiguos siguen vigentes hasta expirar si la cuenta está activa: rotar JWT_SECRET antes de publicar.

Registro: POST /api/auth/register con JSON {usuario,nombre,clave}; 201 con {id,usuario}, 400 datos inválidos, 409 duplicado/reservado, 429 límite de Nginx. El rol USER se asigna en el servidor.

AWS: usar secretos nuevos, volumen nuevo sin datos personales, FRONTEND_BIND=0.0.0.0, CORS_ORIGINS con el origen público exacto, SWAGGER_ENABLED=false si no se necesita. Mantener MySQL y backend en loopback, restringir SSH a tu IP y configurar HTTPS antes de ingresar credenciales. El puerto 80 es solo para pruebas locales o redirección a HTTPS. No se incluye infraestructura TLS ni se ha desplegado AWS.
