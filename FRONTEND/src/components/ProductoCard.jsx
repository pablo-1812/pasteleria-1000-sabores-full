import { useState, useRef, useEffect } from 'react';
import { agregarAlCarrito } from '../utils/carritoStorage.js';
import { formatearCLP } from '../utils/formato.js';

/** producto = el que entrega la API (GET /api/v1/productos) */
export default function ProductoCard({ producto }) {
  const [mensaje, setMensaje] = useState('');
  const [anadido, setAnadido] = useState(false);
  const temporizador = useRef(null);

  useEffect(() => () => clearTimeout(temporizador.current), []);

  const sinStock = producto.stock <= 0;
  const enOferta = producto.oferta && producto.precioOferta;
  const pocasUnidades = !sinStock && producto.stock <= producto.stockCritico; // stock igual o menor al crítico

  const handleAnadir = () => {
    agregarAlCarrito(producto, mensaje.trim());

    setAnadido(true);
    temporizador.current = setTimeout(() => setAnadido(false), 900);
  };

  return (
    <article className="tarjeta-producto card h-100" data-codigo={producto.codigo}>
      <div className={`tarjeta-franja franja-${producto.categoriaId % 8}`}>
        {enOferta && <span className="tarjeta-oferta">Oferta</span>}
      </div>
      <div className="card-body d-flex flex-column gap-2">
        <span className="badge-categoria badge align-self-start">{producto.categoriaNombre}</span>
        <h3 className="tarjeta-titulo card-title">{producto.nombre}</h3>
        <p className="tarjeta-descripcion card-text">{producto.descripcion}</p>
        <p className="tarjeta-precio">
          {enOferta ? (
            <>
              <del className="text-muted me-2">{formatearCLP(producto.precio)}</del>
              <strong>{formatearCLP(producto.precioOferta)}</strong>
            </>
          ) : (
            <strong>{formatearCLP(producto.precio)}</strong>
          )}
        </p>
        <p className={`tarjeta-stock small mb-0${sinStock ? ' agotado' : pocasUnidades ? ' pocas' : ''}`}>
          {sinStock ? 'Sin stock' : `Stock disponible: ${producto.stock}`}
          {pocasUnidades && <span className="ms-1">· ¡Últimas unidades!</span>}
        </p>

        <div className="campo-personalizacion">
          <label htmlFor={`msj-${producto.codigo}`} className="form-label small">
            Mensaje personalizado:
          </label>
          <input
            type="text"
            id={`msj-${producto.codigo}`}
            className="form-control form-control-sm"
            placeholder="Ej: ¡Feliz Cumpleaños!"
            maxLength={100}
            value={mensaje}
            onChange={e => setMensaje(e.target.value)}
          />
        </div>

        <button
          type="button"
          className="btn-anadir btn w-100 mt-auto"
          onClick={handleAnadir}
          disabled={anadido || sinStock}
        >
          {sinStock ? 'Sin stock' : anadido ? '¡Añadido! ✓' : 'Añadir al Carrito'}
        </button>
      </div>
    </article>
  );
}
