import { formatearCLP, formatoFecha } from '../utils/formato.js';
import { codigoBoleta } from '../api/boletasApi.js';

/** Muestra una boleta completa (GET /api/v1/boletas/{id}) con sus detalles. */
export default function DetalleBoleta({ boleta }) {
  return (
    <div className="detalle-boleta">
      <p className="mb-1">
        <strong>{codigoBoleta(boleta.id)}</strong> · {formatoFecha(boleta.fecha)} · {boleta.usuarioNombre}{' '}
        ({boleta.usuarioEmail})
      </p>
      <div className="table-responsive">
        <table className="table table-sm mb-2">
          <thead>
            <tr>
              <th>Producto</th>
              <th>Mensaje</th>
              <th>Cantidad</th>
              <th>Precio</th>
              <th>Subtotal</th>
            </tr>
          </thead>
          <tbody>
            {boleta.detalles.map(d => (
              <tr key={d.id}>
                <td>{d.productoNombre}</td>
                <td>{d.mensaje ? `"${d.mensaje}"` : '-'}</td>
                <td>{d.cantidad}</td>
                <td>{formatearCLP(d.precioUnitario)}</td>
                <td>{formatearCLP(d.subtotal)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <p className="mb-0 detalle-boleta-totales">
        <span>Subtotal: {formatearCLP(boleta.subtotal)}</span>
        <span>
          Descuento: {formatearCLP(boleta.descuento)}
          {boleta.cupon ? ` (${boleta.cupon})` : ''}
        </span>
        <strong>Total: {formatearCLP(boleta.total)}</strong>
      </p>
    </div>
  );
}
