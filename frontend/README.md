# Pastelería 1000 Sabores · Frontend

Aplicación web en **React 18 + Vite** (React Router, Axios, Bootstrap) que consume la API REST del backend.

## Ejecutar

Con el backend levantado en `http://localhost:8080`:

```bash
npm install
npm run dev        # http://localhost:5173
npm test           # pruebas (Vitest)
```

La URL del backend se puede cambiar con `VITE_API_URL` (ver `.env.example`).

## Estructura

```
src/
├── api/          # una función por endpoint (axios + token JWT)
├── components/   # Header, Footer, tarjetas, rutas protegidas
├── context/      # sesión del usuario (AuthContext)
├── pages/        # páginas públicas, cliente y panel de administración
├── styles/       # estilos (tema.css es el tema general)
└── utils/        # carrito, formatos y validaciones
```

El proyecto completo, los usuarios de prueba y la guía de pruebas están en el `README.md` de la raíz.
