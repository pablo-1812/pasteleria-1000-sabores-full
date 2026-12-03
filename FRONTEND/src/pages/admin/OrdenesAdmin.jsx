import { useCallback, useEffect, useState, Fragment } from 'react';
import AdminLayout from '../../components/AdminLayout.jsx';
import DetalleBoleta from '../../components/DetalleBoleta.jsx';
import useTitulo from '../../utils/useTitulo.js';
import { useAuth } from '../../context/AuthContext.jsx';
import { listarBoletas, obtenerBoleta, cambiarEstadoBoleta, codigoBoleta } from '../../api/boletasApi.js';
import { mensajeError } from '../../api/errores.js';
import { formatoPrecio, formatoFecha } from '../../utils/formato.js';

/** Boletas de todos los clientes. ADMIN y VENDEDOR las ven; solo ADMIN cambia el estado. */
export default function OrdenesAdmin() {
  useTitulo('Órdenes - Panel de administrador');

  const { tieneRol } = useAuth();
  const puedeEditar = tieneRol('ADMIN');

  const [boletas, setBoletas] = useState([]);
  const [abierta, setAbierta] = useState(null); // boleta completa con detalles
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');

  const refrescar = useCallback(async () => {
    try {
      setBoletas(await listarBoletas()); // GET /api/v1/boletas
    } catch (e) {
      setError(mensajeError(e, 'No se pudieron cargar las boletas.'));
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => {
    refrescar();
  }, [refrescar]);

  const handleEstado = async (id, estado) => {
    setError('');
    try {
      await cambiarEstadoBoleta(id, estado); // PUT /api/v1/boletas/{id}
      await refrescar();
    } catch (e) {
      setError(mensajeError(e, 'No se pudo cambiar el estado.'));
    }
  };

  const verDetalle = async id => {
    if (abierta && abierta.id === id) {
      setAbierta(null);
      return;
    }
    try {
      setAbierta(await obtenerBoleta(id)); // GET /api/v1/boletas/{id}
    } catch (e) {
      setError(mensajeError(e, 'No se pudo cargar la boleta.'));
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
            {boletas.length === 0 && (
              <tr>
                <td colSpan="6" className="text-center py-3">
                  {cargando ? 'Cargando…' : 'Todavía no hay órdenes.'}
                </td>
              </tr>
            )}
            {boletas.map(b => (
              <Fragment key={b.id}>
                <tr>
                  <td className="fw-bold">{codigoBoleta(b.id)}</td>
                  <td>{formatoFecha(b.fecha)}</td>
                  <td>{b.usuarioNombre}</td>
                  <td>{formatoPrecio(b.total)}</td>
                  <td>
                    {puedeEditar ? (
                      <select
                        className="form-select form-select-sm"
                        value={b.estado}
                        onChange={e => handleEstado(b.id, e.target.value)}
                      >
                        <option value="PAGADA">Pagada</option>
                        <option value="ANULADA">Anulada</option>
                      </select>
                    ) : (
                      <span className={`estado estado-${b.estado.toLowerCase()}`}>{b.estado}</span>
                    )}
                  </td>
                  <td>
                    <button type="button" className="btn btn-sm btn-outline-dark" onClick={() => verDetalle(b.id)}>
                      {abierta && abierta.id === b.id ? 'Ocultar' : 'Ver detalle'}
                    </button>
                  </td>
                </tr>
                {abierta && abierta.id === b.id && (
                  <tr>
                    <td colSpan="6">
                      <DetalleBoleta boleta={abierta} />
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
