// Llamadas a categoria-service (puerto 8082). Contrato: /api/v1/categorias
import { categoriaApi } from './clients.js';

export const listarCategorias = () => categoriaApi.get('/api/v1/categorias').then(r => r.data);
export const crearCategoria = datos => categoriaApi.post('/api/v1/categorias', datos).then(r => r.data);
export const actualizarCategoria = (id, datos) =>
  categoriaApi.put(`/api/v1/categorias/${id}`, datos).then(r => r.data);
export const eliminarCategoria = id => categoriaApi.delete(`/api/v1/categorias/${id}`);
