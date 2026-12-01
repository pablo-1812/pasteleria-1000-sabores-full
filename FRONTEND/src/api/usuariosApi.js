// CRUD de usuarios (solo ADMIN). Contrato: /api/v1/usuarios
import { usuarioApi } from './clients.js';

export const listarUsuarios = () => usuarioApi.get('/api/v1/usuarios').then(r => r.data);
export const obtenerUsuario = id => usuarioApi.get(`/api/v1/usuarios/${id}`).then(r => r.data);
export const crearUsuario = datos => usuarioApi.post('/api/v1/usuarios', datos).then(r => r.data);
export const actualizarUsuario = (id, datos) => usuarioApi.put(`/api/v1/usuarios/${id}`, datos).then(r => r.data);
export const eliminarUsuario = id => usuarioApi.delete(`/api/v1/usuarios/${id}`);
