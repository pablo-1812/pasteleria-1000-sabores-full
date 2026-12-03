# 🍰 Pastelería 1000 Sabores

## 📋 Descripción del proyecto

Este proyecto corresponde a un trabajo desarrollado para el ramo **Fullstack II**, cursado en **Duoc UC**, sede San Joaquín, bajo la dirección del docente **Guillermo Villacura**.

*Pastelería 1000 Sabores* es una reconocida pastelería chilena que celebra su *50.º aniversario* como referente en la repostería nacional. La pastelería es conocida por su participación en un *récord Guinness en 1995*, cuando colaboró en la creación de la torta más grande del mundo.

El proyecto busca renovar su sistema de ventas online para ofrecer a sus clientes una experiencia de compra *moderna, accesible y personalizada*.

## 🎯 Objetivo

Desarrollar una plataforma de comercio electrónico para *Pastelería 1000 Sabores*, permitiendo modernizar su sistema de ventas y entregar a sus clientes una experiencia de compra sencilla, accesible y personalizada.

Entre las principales funcionalidades se encuentran:

- Registro y autenticación de usuarios.
- Visualización de catálogo de productos.
- Gestión del carrito de compras.

## 🍰 Categorías de productos

El catálogo de la pastelería contempla las siguientes categorías:

- Tortas Cuadradas
- Tortas Circulares
- Postres Individuales
- Productos Sin Azúcar
- Pastelería Tradicional
- Productos Sin Gluten
- Productos Veganos
- Tortas Especiales

## 👥 Integrantes / Grupo 5

- Pablo Miranda
- Esteban Ramirez
- Benjamin Tapia

## 🛠️ Tecnologías

- **Frontend:** React 18 + Vite, React Router, Axios, Bootstrap
- **Backend:** Java 17 + Spring Boot (Web, Data JPA, Security, Validation), JWT (jjwt), Swagger (springdoc)
- **Base de datos:** MySQL 8 (local)

## 📁 Estructura

```
pasteleria-1000-sabores-full/
├── backend/                       # API REST Spring Boot (puerto 8080)
│   ├── pom.xml
│   ├── solicitudes.rest           # pruebas rápidas de los endpoints (REST Client)
│   ├── src/test/...               # pruebas unitarias + de integración (H2 en memoria)
│   └── src/main/java/com/duoc/pasteleria/
│       ├── controller/            # endpoints REST + ManejadorErrores
│       ├── exception/             # excepciones (404, 400, 401, 403, 409)
│       ├── models/dto/            # lo que entra y sale por la API
│       ├── models/entities/       # las 5 tablas (JPA)
│       ├── repository/            # acceso a datos
│       ├── security/              # JWT + reglas por rol
│       └── services/              # lógica de negocio
├── frontend/                      # React + Vite (puerto 5173)
│   └── src/api/                   # una función por endpoint (axios + token JWT)
└── GUIA-SWAGGER-PROYECTO.md       # guía de pruebas y presentación con Swagger
```

## 🔄 Integración frontend ↔ backend

Todos los datos (productos, categorías, usuarios, boletas) se guardan en **MySQL** y el frontend los obtiene por la API REST.
En el navegador solo quedan:
- **La sesión** (tokens JWT), para que no se pierda al recargar la página.
- **El carrito**, hasta que se confirma la compra: al confirmar se envía a `POST /api/v1/boletas` y queda como boleta en MySQL.
  El backend valida el stock, calcula los precios y aplica el cupón (el frontend no decide precios).

## 🗄️ Base de datos (5 tablas)

| Tabla | Para qué sirve | Relación |
|---|---|---|
| `usuario` | Clientes, vendedores y administradores | — |
| `categoria` | Tipos de producto | — |
| `producto` | Catálogo con precio, stock y oferta | N:1 con `categoria` |
| `boleta` | Una compra | N:1 con `usuario` |
| `detalle_boleta` | Líneas de cada compra | N:1 con `boleta` y con `producto` |

Hibernate crea las tablas solo al levantar el backend, y `data.sql` carga los datos de ejemplo.

## 🔐 Usuarios de prueba

| Email | Contraseña | Rol |
|---|---|---|
| admin@milsabores.cl | Admin123! | ADMIN |
| vendedor@milsabores.cl | Vendedor123! | VENDEDOR |
| cliente@milsabores.cl | Cliente123! | CLIENTE |

El **accessToken dura 15 minutos** (`jwt.expiration-minutes=15`) y el **refreshToken 7 días** (`jwt.refresh-expiration-days=7`). El frontend renueva el accessToken solo, antes de que venza.

## ▶️ Cómo ejecutar (local)

**Requisitos:** Java 17 o superior, MySQL 8 corriendo en `localhost:3306`, Node.js 18 o superior.

### 1. Backend (http://localhost:8080)

Revisa usuario y contraseña de MySQL en `backend/src/main/resources/application.properties`
(por defecto `root` / `root`). La base `bd_pasteleria` se crea sola.

```bash
cd backend
./mvnw spring-boot:run          # Windows (PowerShell): .\mvnw.cmd spring-boot:run
```

Swagger: http://localhost:8080/doc/swagger-ui.html · Pruebas automáticas: `./mvnw test` (Windows: `.\mvnw.cmd test`)

### 2. Frontend (http://localhost:5173)

```bash
cd frontend
npm install
npm run dev        # pruebas: npm test
```

### 3. Verificar la base de datos en MySQL

Con el backend levantado al menos una vez, abre MySQL Workbench y ejecuta:

```sql
USE bd_pasteleria;
SELECT COUNT(*) FROM usuario;    -- debe dar 3
SELECT COUNT(*) FROM categoria;  -- debe dar 8
SELECT COUNT(*) FROM producto;   -- debe dar 16
```

Las tablas `boleta` y `detalle_boleta` parten vacías y se llenan al comprar.
Si los conteos son mayores, es porque ya se crearon registros de prueba.

## 🏫 Información académica

*Institución:* Duoc UC  
*Sede:* San Joaquín  
*Ramo:* Fullstack II  
*Docente:* Guillermo Villacura  
*Grupo:* 5
