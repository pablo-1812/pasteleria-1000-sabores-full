import { api } from './client.js';

// Productos: GET es público; crear/editar/eliminar requiere ADMIN (el token lo pone client.js).
export const listarProductos = (categoriaId) =>
  api.get('/api/v1/productos', { params: categoriaId ? { categoriaId } : {} }).then(r => r.data);
export const obtenerProducto = id => api.get(`/api/v1/productos/${id}`).then(r => r.data);
export const crearProducto = datos => api.post('/api/v1/productos', datos).then(r => r.data);
export const actualizarProducto = (id, datos) => api.put(`/api/v1/productos/${id}`, datos).then(r => r.data);
export const eliminarProducto = id => api.delete(`/api/v1/productos/${id}`);

/** Precio que se cobra: el de oferta si está en oferta. */
export const precioVigente = p => (p.oferta && p.precioOferta ? p.precioOferta : p.precio);

/** Producto con stock igual o menor a su stock crítico. */
export const esCritico = p => p.stock <= p.stockCritico;
