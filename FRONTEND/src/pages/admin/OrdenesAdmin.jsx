import { useCallback, useEffect, useState, Fragment } from 'react';
import AdminLayout from '../../components/AdminLayout.jsx';
import useTitulo from '../../utils/useTitulo.js';
import { listarBoletas, obtenerBoleta, cambiarEstadoBoleta } from '../../api/boletasApi.js';
import { listarProductos } from '../../api/productosApi.js';
import { listarUsuarios } from '../../api/usuariosApi.js';
import { mensajeError } from '../../api/errores.js';
import { useAuth } from '../../context/AuthContext.jsx';

const codigoBoleta = id => 'BOLETA' + String(id).padStart(5, '0');

export default function OrdenesAdmin() {
  useTitulo('Órdenes - Panel de administrador');

  const { tieneRol } = useAuth();
  const [ordenes, setOrdenes] = useState([]);
  const [productos, setProductos] = useState({}); // { id: producto }
  const [usuarios, setUsuarios] = useState({}); // { id: usuario } (solo lo puede leer un ADMIN)
  const [abierta, setAbierta] = useState(null);
  const [detalle, setDetalle] = useState(null); // boleta completa con sus detalles
  const [error, setError] = useState('');

  const cargar = useCallback(async () => {
    try {
      setOrdenes(await listarBoletas());
      setError('');
    } catch (e) {
      setError(mensajeError(e, 'No se pudieron cargar las órdenes.'));
    }
    try {
      const lista = await listarProductos();
      setProductos(Object.fromEntries(lista.map(p => [p.id, p])));
    } catch (e) {
      /* sin nombres de producto: se muestra el id */
    }
    try {
      const lista = await listarUsuarios();
      setUsuarios(Object.fromEntries(lista.map(u => [u.id, u])));
    } catch (e) {
      /* un VENDEDOR no puede listar usuarios: se muestra el id */
    }
  }, []);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const nombreCliente = id => {
    const u = usuarios[id];
    return u ? `${u.nombre} ${u.apellido || ''}`.trim() : `Usuario #${id}`;
  };

  const handleEstado = async (id, estado) => {
    try {
      await cambiarEstadoBoleta(id, estado);
      await cargar();
    } catch (e) {
      setError(mensajeError(e, 'No se pudo cambiar el estado.'));
    }
  };

  const handleDetalle = async id => {
    if (abierta === id) {
      setAbierta(null);
      setDetalle(null);
      return;
    }
    setAbierta(id);
    setDetalle(null);
    try {
      setDetalle(await obtenerBoleta(id));
    } catch (e) {
      setError(mensajeError(e, 'No se pudo cargar el detalle de la boleta.'));
    }
  };

  return (
    <AdminLayout titulo="Órdenes y boletas">
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      <div className="table-responsive bg-white rounded">
        <table className="table align-middle mb-0">
          <thead>
            <tr>
              <th>Código</th>
              <th>Fecha</th>
              <th>Cliente</th>
              <th>Total</th>
              <th>Estado</th>
              <th>Boleta</th>
            </tr>
          </thead>
          <tbody>
            {ordenes.length === 0 && (
              <tr>
                <td colSpan="6" className="text-center py-3">Todavía no hay órdenes.</td>
              </tr>
            )}
            {ordenes.map(o => (
              <Fragment key={o.id}>
                <tr>
                  <td>{codigoBoleta(o.id)}</td>
                  <td>{new Date(o.fecha).toLocaleDateString('es-CL')}</td>
                  <td>{nombreCliente(o.usuarioId)}</td>
                  <td>${o.total.toLocaleString('es-CL')}</td>
                  <td>
                    <select
                      className="form-select form-select-sm"
                      value={o.estado}
                      disabled={!tieneRol('ADMIN')}
                      onChange={e => handleEstado(o.id, e.target.value)}
                    >
                      <option value="PAGADA">Pagada</option>
                      <option value="ANULADA">Anulada</option>
                    </select>
                  </td>
                  <td>
                    <button
                      type="button"
                      className="btn btn-sm btn-outline-dark"
                      onClick={() => handleDetalle(o.id)}
                    >
                      {abierta === o.id ? 'Ocultar' : 'Ver detalle'}
                    </button>
                  </td>
                </tr>
                {abierta === o.id && (
                  <tr>
                    <td colSpan="6">
                      {!detalle ? (
                        <p className="mb-0">Cargando detalle...</p>
                      ) : (
                        <>
                          <ul className="mb-1">
                            {detalle.detalles.map(d => (
                              <li key={d.id}>
                                {d.cantidad} x{' '}
                                {productos[d.productoId]
                                  ? productos[d.productoId].nombre
                                  : `Producto #${d.productoId}`}{' '}
                                (${d.precioUnitario.toLocaleString('es-CL')}) = $
                                {d.subtotal.toLocaleString('es-CL')}
                              </li>
                            ))}
                          </ul>
                          <p className="mb-0">
                            <strong>Total:</strong> ${detalle.total.toLocaleString('es-CL')}
                          </p>
                        </>
                      )}
                    </td>
                  </tr>
                )}
              </Fragment>
            ))}
          </tbody>
        </table>
      </div>
    </AdminLayout>
  );
}
