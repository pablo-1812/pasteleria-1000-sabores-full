import { api } from './client.js';

/** Compra: items = [{ productoId, cantidad, mensaje }], cupon opcional. Devuelve la boleta creada. */
export const comprar = (items, cupon) =>
  api.post('/api/v1/boletas', { items, cupon: cupon || null }).then(r => r.data);
export const listarMisBoletas = () => api.get('/api/v1/boletas/mias').then(r => r.data);   // CLIENTE, ADMIN
export const listarBoletas = () => api.get('/api/v1/boletas').then(r => r.data);           // ADMIN, VENDEDOR
export const obtenerBoleta = id => api.get(`/api/v1/boletas/${id}`).then(r => r.data);
export const cambiarEstadoBoleta = (id, estado) =>
  api.put(`/api/v1/boletas/${id}`, { estado }).then(r => r.data);                          // ADMIN

/** Código visible de la boleta, ej: BOL00012 */
export const codigoBoleta = id => 'BOL' + String(id).padStart(5, '0');
