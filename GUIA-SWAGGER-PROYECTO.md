# Guía de presentación y pruebas — Pastelería 1000 Sabores

Apoyo para la presentación: qué abrir, qué mostrar, qué copiar en Swagger y qué resultado debe salir.
Las secciones 2 a 7 siguen el orden de los indicadores de la pauta.

---

## 0. Antes de presentar (5 minutos antes)

1. **MySQL encendido** (puerto 3306) y **MySQL Workbench** abierto con la conexión a `localhost`.
2. **Backend** (terminal 1, PowerShell):
   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run       #iniciar backend al completo
   .\mvnw.cmd test                  #pruebas unitarias / deben ser 20 pasadas
   ```
   Esperar: `Started PasteleriaApplication ... on port 8080`
3. **Frontend** (terminal 2):
   ```powershell
   cd frontend
   npm run dev
   ```
   Abrir http://localhost:5173
4. **Swagger** abierto en otra pestaña: http://localhost:8080/doc/swagger-ui.html
5. **Bloc de notas** abierto para pegar los tokens de los 3 usuarios.
6. (Opcional) Pruebas automáticas (terminal 3, dentro de `backend`):
   ```powershell
   .\mvnw.cmd test
   ```
   Esperar: `Tests run: 20, Failures: 0` y `BUILD SUCCESS` (6 pruebas unitarias del JWT + 14 de integración).

---

## 1. Datos de apoyo

### Cuentas de prueba

| Rol | Email | Contraseña |
|---|---|---|
| ADMIN | `admin@milsabores.cl` | `Admin123!` |
| VENDEDOR | `vendedor@milsabores.cl` | `Vendedor123!` |
| CLIENTE | `cliente@milsabores.cl` | `Cliente123!` |

### Cupones

| Cupón | Descuento |
|---|---|
| `FELICES50` | 50% |
| `MILSABORES` | 15% |
| `DULCE10` | 10% |

### Productos útiles para la demo (valores iniciales de `data.sql`)

| id | Producto | Precio | Oferta | Stock inicial |
|---|---|---|---|---|
| 1 | Torta Cuadrada de Chocolate | $45.000 | — | 12 |
| 2 | Torta Cuadrada de Frutas | $50.000 | **$45.000** | 8 |
| 5 | Mousse de Chocolate | $5.000 | — | 40 |
| 6 | Tiramisú Clásico | $5.500 | **$4.500** | 3 (crítico) |
| 9 | Empanada de Manzana | $3.000 | — | 50 |
| 16 | Torta Especial de Boda | $60.000 | — | 2 (crítico) |

### Códigos HTTP (para explicar)

| Código | Significa |
|---|---|
| 200 | OK |
| 201 | Creado |
| 204 | Eliminado (sin contenido) |
| 400 | Datos inválidos (validaciones) |
| 401 | Sin token, token vencido o credenciales malas |
| 403 | Token válido, pero el rol no tiene permiso |
| 404 | No existe |
| 409 | Conflicto: repetido, sin stock o tiene registros asociados |

### Cómo usar el token en Swagger

1. Ejecutar el login y copiar el valor de `accessToken` (sin comillas).
2. Botón **Authorize** (candado arriba a la derecha) → pegar → **Authorize** → **Close**.
3. Para cambiar de usuario: **Authorize** → **Logout** → pegar el token del otro usuario.
4. El token dura **15 minutos**. Si empiezan a salir 401, hacer login otra vez.

En cada endpoint: **Try it out** → pegar el body → **Execute**.

---

## 2. Backend y base de datos

**Qué mostrar:** las 5 tablas en Workbench y que el backend las creó solo.

```sql
USE bd_pasteleria;
SHOW TABLES;
SELECT * FROM usuario;
SELECT * FROM categoria;
SELECT id, codigo, nombre, precio, stock, categoria_id FROM producto;
```

**Qué decir:**
- Spring Boot se conecta a MySQL; Hibernate crea las tablas desde las entidades y `data.sql` carga los datos.
- Relaciones: `producto → categoria`, `boleta → usuario`, `detalle_boleta → boleta` y `→ producto`.
- Las contraseñas se guardan cifradas con **BCrypt** (mostrar la columna `password`).

---

## 3. API REST y CRUD en Swagger

**Qué mostrar:** un CRUD completo (categorías) y las validaciones.

**3.1 Listar (público, sin token)** → `GET /api/v1/categorias` → **200**, 8 categorías.

**3.2 Crear sin token** → `POST /api/v1/categorias` → **401**

```json
{"nombre":"Galletas","descripcion":"Caseras"}
```

**3.3 Login como ADMIN** → `POST /api/v1/auth/login` → **200**. Copiar el `accessToken` y ponerlo en **Authorize**.

```json
{"email":"admin@milsabores.cl","password":"Admin123!"}
```

**3.4 Crear como ADMIN** → `POST /api/v1/categorias` (mismo body del 3.2) → **201**. Anotar el `id` (debería ser **9**).

**3.5 Crear repetida** → mismo body otra vez → **409** "Ya existe una categoría con ese nombre".

**3.6 Editar** → `PUT /api/v1/categorias/9` → **200**

```json
{"nombre":"Galletas y Cookies","descripcion":"Caseras"}
```

**3.7 Eliminar una con productos** → `DELETE /api/v1/categorias/1` → **409** (tiene productos asociados).

**3.8 Eliminar la nueva** → `DELETE /api/v1/categorias/9` → **204**

**3.9 Validaciones** → `POST /api/v1/productos` → **400** con los mensajes de error.

```json
{"codigo":"","nombre":"","categoriaId":1,"precio":-5,"stock":1}
```

**Producto válido (si piden crear uno)** → `POST /api/v1/productos` → **201**

```json
{"codigo":"TC003","nombre":"Torta de Lúcuma","descripcion":"Con crema de lúcuma","categoriaId":1,"precio":46000,"stock":10,"stockCritico":3,"oferta":false,"activo":true}
```

---

## 4. Integración frontend ↔ backend

**Qué mostrar:** una compra desde la página que queda guardada en MySQL.

1. En la página: **Catálogo** → agregar *Torta Cuadrada de Chocolate* con el mensaje "Feliz cumpleaños" y 2 *Mousse de Chocolate*.
2. **Carrito** → cupón `DULCE10` → **Aplicar**.
3. **Confirmar Pedido** → pide login → entrar como cliente → volver al carrito → **Confirmar Pedido**.
4. Aparece el código de boleta (ej: `BOL00001`).
5. Mostrar en Workbench que se guardó y que bajó el stock:

```sql
SELECT * FROM boleta;
SELECT * FROM detalle_boleta;
SELECT id, nombre, stock FROM producto WHERE id IN (1, 5);
```

**Qué decir:**
- El front llama a la API con Axios (`frontend/src/api/`); el token va solo en la cabecera `Authorization`.
- El front **no manda precios**: el backend los toma de la BD, valida el stock y aplica el cupón.
- Todo ocurre en una transacción: si falta stock de un producto, no se guarda nada.

### Cuentas de la compra (para explicar el total)

**Compra 1 — sin oferta, cupón 10%**

| Producto | Cantidad | Precio | Subtotal |
|---|---|---|---|
| Torta Cuadrada de Chocolate | 1 | $45.000 | $45.000 |
| Mousse de Chocolate | 2 | $5.000 | $10.000 |
| **Subtotal** | | | **$55.000** |
| Descuento `DULCE10` (10%) | | | − $5.500 |
| **Total** | | | **$49.500** |

Stock después: producto 1 pasa de 12 a **11**, producto 5 de 40 a **38**.

**Compra 2 — producto en oferta, cupón 50%** (muestra que el servidor usa el precio de oferta)

| Producto | Cantidad | Precio | Subtotal |
|---|---|---|---|
| Torta Cuadrada de Frutas (oferta) | 1 | $45.000 (antes $50.000) | $45.000 |
| **Subtotal** | | | **$45.000** |
| Descuento `FELICES50` (50%) | | | − $22.500 |
| **Total** | | | **$22.500** |

Fórmula: `descuento = subtotal × % / 100` (redondeado) y `total = subtotal − descuento`.

**La misma compra 1 desde Swagger** (con token de CLIENTE) → `POST /api/v1/boletas` → **201**

```json
{"items":[{"productoId":1,"cantidad":1,"mensaje":"Feliz cumpleaños"},{"productoId":5,"cantidad":2}],"cupon":"DULCE10"}
```

**Sin stock** → **409** y el stock NO cambia (producto 16 tiene 2):

```json
{"items":[{"productoId":16,"cantidad":50}]}
```

**Cupón inválido** → **400**

```json
{"items":[{"productoId":9,"cantidad":1}],"cupon":"TRUCHO"}
```

---

## 5. Autenticación con JWT y roles

**5.1 Login correcto** → `POST /api/v1/auth/login` → **200**, trae `accessToken`, `refreshToken` y `"expiraEnMinutos": 15`.

**5.2 Login con clave mala** → **401** "Credenciales inválidas"

```json
{"email":"admin@milsabores.cl","password":"mala"}
```

**5.3 Demostrar los 15 minutos:** pegar el `accessToken` en https://jwt.io → `exp − iat = 900` segundos = **15 minutos**.
También se ve el `rol` y el `tipo` ("access") dentro del token.

**5.4 Roles (cambiar el token en Authorize)**

| Prueba | Token | Esperado |
|---|---|---|
| `GET /api/v1/usuarios` | CLIENTE | **403** |
| `GET /api/v1/usuarios` | ADMIN | **200** (sin contraseñas) |
| `GET /api/v1/boletas` | VENDEDOR | **200** |
| `POST /api/v1/boletas` | VENDEDOR | **403** (el vendedor no compra) |
| `PUT /api/v1/boletas/1` con `{"estado":"ANULADA"}` | VENDEDOR | **403** |
| `PUT /api/v1/boletas/1` con `{"estado":"ANULADA"}` | ADMIN | **200** |
| `POST /api/v1/categorias` | sin token | **401** |

Logins para copiar:

```json
{"email":"vendedor@milsabores.cl","password":"Vendedor123!"}
```

```json
{"email":"cliente@milsabores.cl","password":"Cliente123!"}
```

**5.5 Renovar el token** → `POST /api/v1/auth/refresh` → **200**, tokens nuevos.

```json
{"refreshToken":"PEGAR_AQUI_EL_REFRESH_TOKEN"}
```

Si se pega el **accessToken** en vez del refresh → **401** (cada token tiene su tipo).

**5.6 El registro siempre crea CLIENTE** → `POST /api/v1/auth/register` → **201** con `"rol":"CLIENTE"`, aunque se mande otro rol.

```json
{"rut":"12345678-5","nombre":"Ana","apellido":"Perez","email":"ana@duocuc.cl","password":"Clave1234","rol":"ADMIN"}
```

Repetirlo → **409** (email ya registrado).

---

## 6. Sesiones en el frontend

1. Iniciar sesión en la página y recargar con **F5** → la sesión sigue activa.
2. Explicar: los tokens se guardan en `localStorage` y `AuthContext` los recupera al cargar.
3. El token se renueva solo 30 segundos antes de vencer, así no se cierra la sesión mientras se navega.
4. **Cerrar sesión** borra los tokens y vuelve al login.

---

## 7. Restricciones de acceso en el frontend

| Prueba en la página | Esperado |
|---|---|
| Entrar como **vendedor** | Ve Panel admin con solo **Dashboard** y **Órdenes** |
| Vendedor escribe `localhost:5173/admin/productos` en la barra | Página **403 · No autorizado** |
| Vendedor en Órdenes | Ve el estado como etiqueta (no lo puede cambiar) |
| Entrar como **admin** | Ve todo el panel y puede cambiar el estado de las órdenes |
| Entrar como **cliente** | Ve **Mis compras**, no ve Panel admin |
| Sin sesión, ir a `/mis-compras` | Lo manda a iniciar sesión |

**Qué decir:** el front oculta lo que el rol no puede usar, pero la seguridad real está en el backend: aunque alguien escriba la URL o llame a la API directo, el servidor responde 401 o 403.

---

## 8. Referencia rápida: todos los endpoints

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/v1/auth/register`, `/login`, `/refresh` | Público |
| GET | `/api/v1/categorias`, `/categorias/{id}` | Público |
| POST · PUT · DELETE | `/api/v1/categorias`, `/categorias/{id}` | ADMIN |
| GET | `/api/v1/productos`, `/productos/{id}`, `?categoriaId=` | Público |
| POST · PUT · DELETE | `/api/v1/productos`, `/productos/{id}` | ADMIN |
| GET · POST · PUT · DELETE | `/api/v1/usuarios`, `/usuarios/{id}` | ADMIN |
| GET | `/api/v1/cupones/{codigo}` | Público |
| POST | `/api/v1/boletas` | CLIENTE, ADMIN |
| GET | `/api/v1/boletas/mias` | CLIENTE, ADMIN |
| GET | `/api/v1/boletas` | ADMIN, VENDEDOR |
| GET | `/api/v1/boletas/{id}` | Con sesión (CLIENTE solo la suya) |
| PUT · DELETE | `/api/v1/boletas/{id}` | ADMIN |
| GET | `/api/v1/detalles-boleta`, `/detalles-boleta/{id}` | ADMIN, VENDEDOR |
| POST · PUT · DELETE | `/api/v1/detalles-boleta`, `/detalles-boleta/{id}` | ADMIN |

Usuario nuevo como ADMIN → `POST /api/v1/usuarios` → **201**

```json
{"nombre":"Pedro","apellido":"Soto","email":"pedro@milsabores.cl","password":"Pedro1234","rol":"VENDEDOR","activo":true}
```

Agregar detalle a una boleta como ADMIN → `POST /api/v1/detalles-boleta` → **201** (el total de la boleta se recalcula)

```json
{"boletaId":1,"productoId":9,"cantidad":2,"precioUnitario":3000,"mensaje":"Extra"}
```

---

## 9. Si algo falla durante la presentación

| Problema | Solución |
|---|---|
| En Swagger empiezan a salir **401** | El token venció (15 min): hacer login de nuevo y volver a pegarlo en Authorize |
| `mvnw.cmd` no se reconoce | En PowerShell va con punto y barra: `.\mvnw.cmd spring-boot:run` |
| `Communications link failure` al levantar | MySQL está apagado: encenderlo (`services.msc` → MySQL → Iniciar) |
| `Access denied for user 'root'` | Revisar usuario y clave en `backend/src/main/resources/application.properties` |
| `Port 8080 was already in use` | Ya hay un backend corriendo: cerrar la otra terminal |
| La página dice "No se pudo cargar el catálogo" | El backend no está levantado |
| Los ids no coinciden con la guía (ya se hicieron pruebas antes) | Usar el `id` que devuelve la respuesta, o reiniciar los datos (abajo) |

**Reiniciar los datos para que la demo parta de cero** (borra compras y cambios de prueba):

```sql
DROP DATABASE bd_pasteleria;
```

Después, reiniciar el backend: vuelve a crear la base, las 5 tablas y los datos de ejemplo.
