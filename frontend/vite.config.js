import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // El frontend corre en http://localhost:5173 y llama al backend en http://localhost:8080
  server: { port: 5173 },
  // Configuración de Vitest (las pruebas)
  test: {
    environment: 'jsdom',            // simula un navegador (document, localStorage, etc.)
    setupFiles: './src/test/setup.jsx', // archivo que corre antes de las pruebas
  },
});
