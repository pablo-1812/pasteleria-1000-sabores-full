import { Fragment, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Header from '../components/Header.jsx';
import Footer from '../components/Footer.jsx';
import DetalleBoleta from '../components/DetalleBoleta.jsx';
import useTitulo from '../utils/useTitulo.js';
import { listarMisBoletas, obtenerBoleta, codigoBoleta } from '../api/boletasApi.js';
import { mensajeError } from '../api/errores.js';
import { formatearCLP, formatoFecha } from '../utils/formato.js';
import estiloInicio from '../styles/inicio.css?inline';

/** Historial de compras del usuario logueado (GET /api/v1/boletas/mias). */
export default function MisCompras() {
  useTitulo('Mis compras - Pasteleria mil sabores');

  const [boletas, setBoletas] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [abierta, setAbierta] = useState(null); // boleta completa con detalles

  useEffect(() => {
    listarMisBoletas()
      .then(setBoletas)
      .catch(e => setError(mensajeError(e, 'No se pudieron cargar tus compras.')))
      .finally(() => setCargando(false));
  }, []);

  const verDetalle = async id => {
    if (abierta && abierta.id === id) {
      setAbierta(null);
      return;
    }
    try {
      setAbierta(await obtenerBoleta(id));
    } catch (e) {
      setError(mensajeError(e, 'No se pudo cargar la boleta.'));
    }
  };

  return (
    <>
      <style>{estiloInicio}</style>
      <Header />
      <main>
        <section className="contenedor-principal container py-4 pagina-compras">
          <h2 className="portada-titulo">Mis compras</h2>
          <p className="portada-baja">Revisa el historial y el detalle de cada una de tus boletas.</p>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}

          {cargando ? (
            <p>Cargando…</p>
          ) : boletas.length === 0 ? (
            <div className="pagina-estado text-center">
              <div className="pagina-estado-icono">
                <img src="/multimedia/logo pasteleria.png" alt="" />
              </div>
              <p className="mb-3">Todavía no tienes compras.</p>
              <Link className="btn btn-rosa" to="/catalogo">Ir al catálogo</Link>
            </div>
          ) : (
            <div className="table-responsive bg-white rounded">
              <table className="table align-middle mb-0">
                <thead>
                  <tr>
                    <th>Boleta</th>
                    <th>Fecha</th>
                    <th>Total</th>
                    <th>Estado</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {boletas.map(b => (
                    <Fragment key={b.id}>
                      <tr>
                        <td className="fw-bold">{codigoBoleta(b.id)}</td>
                        <td>{formatoFecha(b.fecha)}</td>
                        <td>{formatearCLP(b.total)}</td>
                        <td>
                          <span className={`estado estado-${b.estado.toLowerCase()}`}>{b.estado}</span>
                        </td>
                        <td>
                          <button type="button" className="btn btn-sm btn-outline-dark" onClick={() => verDetalle(b.id)}>
                            {abierta && abierta.id === b.id ? 'Ocultar' : 'Ver detalle'}
                          </button>
                        </td>
                      </tr>
                      {abierta && abierta.id === b.id && (
                        <tr>
                          <td colSpan="5">
                            <DetalleBoleta boleta={abierta} />
                          </td>
                        </tr>
                      )}
                    </Fragment>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </main>
      <Footer />
    </>
  );
}
