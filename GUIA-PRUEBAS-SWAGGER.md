# Guía de pruebas con Swagger — Pastelería 1000 Sabores

Marca cada prueba con ✅ cuando el resultado sea el esperado. Si algo falla, anota el código HTTP y el mensaje.

## 0. Antes de empezar

1. Enciende MySQL (puerto 3306). Revisa usuario/clave en `backend/src/main/resources/application.properties` (por defecto `root` / `root`).
2. Levanta el backend:
   ```bash
   cd backend
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```
   Debe terminar con `Started PasteleriaApplication ... on port 8080`.
3. Abre http://localhost:8080 → debe responder `{"estado":"OK", ...}`.
4. Abre Swagger: http://localhost:8080/doc/swagger-ui.html
5. (Opcional) Corre las pruebas automáticas: `./mvnw test` → debe decir `BUILD SUCCESS`.

> **Cómo usar el token en Swagger:** haz el login, copia el valor de `accessToken` (sin comillas), presiona el botón **Authorize** (candado arriba a la derecha), pégalo y presiona Authorize. Para cambiar de usuario: Authorize → Logout → pega el token del otro usuario.

Usuarios de prueba:

| Email | Contraseña | Rol |
|---|---|---|
| admin@milsabores.cl | Admin123! | ADMIN |
| vendedor@milsabores.cl | Vendedor123! | VENDEDOR |
| cliente@milsabores.cl | Cliente123! | CLIENTE |

---

## 1. Autenticación (`/api/v1/auth`) — público

| # | Endpoint | Body | Esperado | ✅ |
|---|---|---|---|---|
| 1.1 | POST `/login` | `{"email":"admin@milsabores.cl","password":"Admin123!"}` | **200**, trae `accessToken`, `refreshToken`, `expiraEnMinutos: 15`, `usuario.rol: "ADMIN"` | |
| 1.2 | POST `/login` | misma email, `"password":"mala"` | **401** "Credenciales inválidas" | |
| 1.3 | POST `/login` | vendedor y cliente (guarda los 3 tokens en un bloc de notas) | **200** | |
| 1.4 | POST `/register` | `{"rut":"12345678-5","nombre":"Ana","apellido":"Pérez","email":"ana@duocuc.cl","password":"Clave1234"}` | **201**, `rol: "CLIENTE"` | |
| 1.5 | POST `/register` | el mismo body otra vez | **409** email repetido | |
| 1.6 | POST `/register` | `"password":"123"` | **400** contraseña corta | |
| 1.7 | POST `/refresh` | `{"refreshToken":"<refreshToken del 1.1>"}` | **200**, tokens nuevos | |
| 1.8 | POST `/refresh` | `{"refreshToken":"<accessToken>"}` | **401** (un access no sirve como refresh) | |

> Para comprobar los 15 minutos: copia el `accessToken` en https://jwt.io → `exp - iat = 900` segundos.

## 2. Categorías (`/api/v1/categorias`)

| # | Endpoint | Token | Body | Esperado | ✅ |
|---|---|---|---|---|---|
| 2.1 | GET `/` | ninguno | — | **200**, 8 categorías | |
| 2.2 | GET `/1` | ninguno | — | **200** "Cuadradas" | |
| 2.3 | GET `/999` | ninguno | — | **404** | |
| 2.4 | POST `/` | ninguno | `{"nombre":"Galletas","descripcion":"Caseras"}` | **401** | |
| 2.5 | POST `/` | CLIENTE | igual | **403** | |
| 2.6 | POST `/` | ADMIN | igual | **201**, anota el `id` (debería ser 9) | |
| 2.7 | POST `/` | ADMIN | igual otra vez | **409** nombre repetido | |
| 2.8 | PUT `/9` | ADMIN | `{"nombre":"Galletas y Cookies","descripcion":"Caseras"}` | **200** | |
| 2.9 | DELETE `/1` | ADMIN | — | **409** tiene productos | |
| 2.10 | DELETE `/9` | ADMIN | — | **204** | |

## 3. Productos (`/api/v1/productos`)

| # | Endpoint | Token | Body | Esperado | ✅ |
|---|---|---|---|---|---|
| 3.1 | GET `/` | ninguno | — | **200**, 16 productos con `categoriaNombre` | |
| 3.2 | GET `/?categoriaId=3` | ninguno | — | **200**, solo Postres | |
| 3.3 | GET `/1` | ninguno | — | **200** | |
| 3.4 | POST `/` | VENDEDOR | (body del 3.5) | **403** | |
| 3.5 | POST `/` | ADMIN | `{"codigo":"TC003","nombre":"Torta de Lúcuma","descripcion":"Con crema de lúcuma","categoriaId":1,"precio":46000,"stock":10,"stockCritico":3,"oferta":false,"activo":true}` | **201**, anota el `id` (17) | |
| 3.6 | POST `/` | ADMIN | el mismo otra vez | **409** código repetido | |
| 3.7 | POST `/` | ADMIN | `{"codigo":"","nombre":"","categoriaId":1,"precio":-5,"stock":1}` | **400** con mensajes de validación | |
| 3.8 | POST `/` | ADMIN | body del 3.5 con `"codigo":"TC004","categoriaId":999` | **404** categoría | |
| 3.9 | PUT `/17` | ADMIN | body del 3.5 con `"oferta":true,"precioOferta":40000` | **200** | |
| 3.10 | PUT `/17` | ADMIN | `"oferta":true,"precioOferta":50000` | **400** oferta mayor al precio | |
| 3.11 | DELETE `/17` | ADMIN | — | **204** | |

## 4. Usuarios (`/api/v1/usuarios`) — solo ADMIN

| # | Endpoint | Token | Body | Esperado | ✅ |
|---|---|---|---|---|---|
| 4.1 | GET `/` | CLIENTE | — | **403** | |
| 4.2 | GET `/` | ADMIN | — | **200**, sin campo `password` | |
| 4.3 | GET `/1` | ADMIN | — | **200** | |
| 4.4 | POST `/` | ADMIN | `{"nombre":"Pedro","apellido":"Soto","email":"pedro@milsabores.cl","password":"Pedro1234","rol":"VENDEDOR","activo":true}` | **201**, anota el `id` | |
| 4.5 | PUT `/{id del 4.4}` | ADMIN | igual con `"rol":"CLIENTE"` y sin password | **200**, rol CLIENTE | |
| 4.6 | PUT `/1` | ADMIN | datos del admin con `"rol":"CLIENTE"` | **409** (no puedes quitarte el rol ADMIN) | |
| 4.7 | DELETE `/1` | ADMIN | — | **409** (no puedes eliminarte) | |
| 4.8 | DELETE `/{id del 4.4}` | ADMIN | — | **204** | |

## 5. Cupones (`/api/v1/cupones`) — público

| # | Endpoint | Esperado | ✅ |
|---|---|---|---|
| 5.1 | GET `/FELICES50` | **200** `{"codigo":"FELICES50","porcentaje":50}` | |
| 5.2 | GET `/dulce10` | **200** porcentaje 10 (no importan mayúsculas) | |
| 5.3 | GET `/NOEXISTE` | **404** | |

## 6. Boletas (`/api/v1/boletas`)

| # | Endpoint | Token | Body | Esperado | ✅ |
|---|---|---|---|---|---|
| 6.1 | POST `/` | ninguno | (body del 6.3) | **401** | |
| 6.2 | POST `/` | VENDEDOR | (body del 6.3) | **403** (el vendedor no compra) | |
| 6.3 | POST `/` | CLIENTE | `{"items":[{"productoId":1,"cantidad":1,"mensaje":"¡Feliz cumpleaños!"},{"productoId":5,"cantidad":2}],"cupon":"DULCE10"}` | **201**: subtotal 55000, descuento 5500, total 49500, 2 detalles | |
| 6.4 | GET `/api/v1/productos/1` | ninguno | — | stock bajó de 12 a 11 | |
| 6.5 | POST `/` | CLIENTE | `{"items":[{"productoId":16,"cantidad":50}]}` | **409** stock insuficiente (y el stock NO cambia) | |
| 6.6 | POST `/` | CLIENTE | `{"items":[{"productoId":9,"cantidad":1}],"cupon":"TRUCHO"}` | **400** cupón inválido | |
| 6.7 | POST `/` | CLIENTE | `{"items":[]}` | **400** | |
| 6.8 | GET `/mias` | CLIENTE | — | **200**, la boleta del 6.3 | |
| 6.9 | GET `/` | CLIENTE | — | **403** | |
| 6.10 | GET `/` | VENDEDOR | — | **200**, todas las boletas | |
| 6.11 | GET `/1` | CLIENTE dueño | — | **200** con detalles y mensajes | |
| 6.12 | GET `/1` | otro CLIENTE (Ana del 1.4, haz login) | — | **403** (no es su boleta) | |
| 6.13 | PUT `/1` | VENDEDOR | `{"estado":"ANULADA"}` | **403** | |
| 6.14 | PUT `/1` | ADMIN | `{"estado":"ANULADA"}` | **200** | |
| 6.15 | PUT `/1` | ADMIN | `{"estado":"OTRA"}` | **400** | |

## 7. Detalles de boleta (`/api/v1/detalles-boleta`)

| # | Endpoint | Token | Body | Esperado | ✅ |
|---|---|---|---|---|---|
| 7.1 | GET `/` | VENDEDOR | — | **200** | |
| 7.2 | GET `/1` | ADMIN | — | **200** | |
| 7.3 | POST `/` | VENDEDOR | (body del 7.4) | **403** | |
| 7.4 | POST `/` | ADMIN | `{"boletaId":1,"productoId":9,"cantidad":2,"precioUnitario":3000,"mensaje":"Extra"}` | **201**; luego GET `/api/v1/boletas/1` → total recalculado | |
| 7.5 | PUT `/{id del 7.4}` | ADMIN | igual con `"cantidad":3` | **200**, subtotal 9000 | |
| 7.6 | PUT `/{id del 7.4}` | ADMIN | igual con `"boletaId":2` | **400** (no se mueve a otra boleta) | |
| 7.7 | DELETE `/{id del 7.4}` | ADMIN | — | **204**, el total de la boleta vuelve a recalcularse | |

## 8. Borrar boleta (al final)

| # | Endpoint | Token | Esperado | ✅ |
|---|---|---|---|---|
| 8.1 | DELETE `/api/v1/boletas/1` | ADMIN | **204** (borra también sus detalles) | |
| 8.2 | DELETE `/api/v1/productos/1` | ADMIN | **204** si ya no está en ninguna boleta, **409** si aún lo está | |

---

## 9. Pruebas desde la página (frontend)

Con el backend arriba: `cd frontend`, `npm install`, `npm run dev` → http://localhost:5173

| # | Qué hacer | Esperado | ✅ |
|---|---|---|---|
| 9.1 | Abrir Catálogo | Productos y filtros vienen del backend (si apagas el backend, sale un error) | |
| 9.2 | Agregar 2 productos con mensaje, ir al Carrito, cupón `FELICES50` | Descuento 50% en el resumen | |
| 9.3 | Confirmar pedido sin sesión | Te manda a iniciar sesión y luego vuelve al carrito | |
| 9.4 | Confirmar como cliente | Mensaje con código `BOL000XX`, carrito vacío | |
| 9.5 | Menú → Mis compras → Ver detalle | Aparece la boleta con sus mensajes | |
| 9.6 | Recargar la página (F5) | La sesión sigue activa | |
| 9.7 | Login como vendedor | Ve Dashboard y Órdenes; NO ve Productos, Categorías ni Usuarios | |
| 9.8 | Vendedor escribe a mano `/admin/productos` | Lo manda a "No autorizado" | |
| 9.9 | Login como admin → Productos: crear, editar, eliminar | Los cambios se ven en el Catálogo y en MySQL | |
| 9.10 | Admin → Categorías: eliminar una con productos | Mensaje "tiene productos asociados" | |
| 9.11 | Admin → Órdenes: cambiar a Anulada | Se guarda (revisa en MySQL: `SELECT * FROM boleta;`) | |
| 9.12 | Admin → Usuarios → Historial de un cliente | Muestra sus boletas | |
| 9.13 | Dejar la página abierta más de 15 minutos y seguir navegando | No te saca: el token se renueva solo | |
