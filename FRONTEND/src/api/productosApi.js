// Llamadas a producto-service (puerto 8083). Contrato: /api/v1/productos
import { productoApi } from './clients.js';
import { listarCategorias } from './categoriasApi.js';

export const listarProductos = categoriaId =>
  productoApi
    .get('/api/v1/productos', { params: categoriaId ? { categoriaId } : {} })
    .then(r => r.data);
export const obtenerProducto = id => productoApi.get(`/api/v1/productos/${id}`).then(r => r.data);
export const crearProducto = datos => productoApi.post('/api/v1/productos', datos).then(r => r.data);
export const actualizarProducto = (id, datos) =>
  productoApi.put(`/api/v1/productos/${id}`, datos).then(r => r.data);
export const eliminarProducto = id => productoApi.delete(`/api/v1/productos/${id}`);

/**
 * Devuelve { productos, categorias }. A cada producto se le agrega `categoria`
 * (el nombre) porque la API solo entrega `categoriaId` y la interfaz muestra el nombre.
 */
export async function cargarCatalogo() {
  const [productos, categorias] = await Promise.all([listarProductos(), listarCategorias()]);
  const nombres = new Map(categorias.map(c => [c.id, c.nombre]));
  return {
    categorias,
    productos: productos.map(p => ({ ...p, categoria: nombres.get(p.categoriaId) || '' }))
  };
}
