import { api } from './client.js';

export const listarUsuarios = () => api.get('/api/v1/usuarios').then(r => r.data);
export const obtenerUsuario = id => api.get(`/api/v1/usuarios/${id}`).then(r => r.data);
export const crearUsuario = datos => api.post('/api/v1/usuarios', datos).then(r => r.data);
export const actualizarUsuario = (id, datos) => api.put(`/api/v1/usuarios/${id}`, datos).then(r => r.data);
export const eliminarUsuario = id => api.delete(`/api/v1/usuarios/${id}`);
