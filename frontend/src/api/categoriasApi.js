import { api } from './client.js';

// Categorías: GET es público; crear/editar/eliminar requiere ADMIN.
export const listarCategorias = () => api.get('/api/v1/categorias').then(r => r.data);
export const crearCategoria = datos => api.post('/api/v1/categorias', datos).then(r => r.data);
export const actualizarCategoria = (id, datos) => api.put(`/api/v1/categorias/${id}`, datos).then(r => r.data);
export const eliminarCategoria = id => api.delete(`/api/v1/categorias/${id}`);
