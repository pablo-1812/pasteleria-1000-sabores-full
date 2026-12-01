// Llamadas a boleta-service (puerto 8084). Contrato: /api/v1/boletas
import { boletaApi } from './clients.js';

/** items: [{ productoId, cantidad }]. Requiere sesión (CLIENTE o ADMIN). */
export const comprar = items => boletaApi.post('/api/v1/boletas', { items }).then(r => r.data);
export const listarBoletas = () => boletaApi.get('/api/v1/boletas').then(r => r.data); // ADMIN, VENDEDOR
export const misBoletas = () => boletaApi.get('/api/v1/boletas/mias').then(r => r.data);
export const obtenerBoleta = id => boletaApi.get(`/api/v1/boletas/${id}`).then(r => r.data);
/** estado: 'PAGADA' | 'ANULADA' (solo ADMIN). */
export const cambiarEstadoBoleta = (id, estado) =>
  boletaApi.put(`/api/v1/boletas/${id}`, { estado }).then(r => r.data);
