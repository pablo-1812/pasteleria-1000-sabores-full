// El carrito vive en el navegador SOLO hasta que se confirma la compra.
// Al comprar se envía al backend (POST /api/v1/boletas) y queda guardado en MySQL como boleta.
// Se guarda el productoId para que el backend sepa qué producto es; el precio lo calcula el servidor.
export const CARRITO_KEY = 'carritoMilSabores';

export function obtenerCarrito() {
  try {
    const lista = JSON.parse(localStorage.getItem(CARRITO_KEY)) || [];
    // Descarta ítems de versiones antiguas que no tenían productoId
    return Array.isArray(lista) ? lista.filter(item => item && item.productoId) : [];
  } catch (e) {
    return [];
  }
}

export function guardarCarrito(carrito) {
  localStorage.setItem(CARRITO_KEY, JSON.stringify(carrito));
}

export function vaciarCarritoGuardado() {
  localStorage.removeItem(CARRITO_KEY);
}

/** producto = el que entrega la API: { id, codigo, nombre, precio, oferta, precioOferta } */
export function agregarAlCarrito(producto, mensaje) {
  const carrito = obtenerCarrito();
  const texto = mensaje || '';
  const existente = carrito.find(item => item.productoId === producto.id && item.mensaje === texto);
  const precio = producto.oferta && producto.precioOferta ? producto.precioOferta : producto.precio;

  if (existente) {
    existente.cantidad += 1;
  } else {
    carrito.push({
      productoId: producto.id,
      codigo: producto.codigo,
      nombre: producto.nombre,
      precio,
      mensaje: texto,
      cantidad: 1
    });
  }

  guardarCarrito(carrito);
}
