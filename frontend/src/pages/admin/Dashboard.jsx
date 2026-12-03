import { useEffect, useState } from 'react';
import AdminLayout from '../../components/AdminLayout.jsx';
import useTitulo from '../../utils/useTitulo.js';
import { useAuth } from '../../context/AuthContext.jsx';
import { listarProductos, esCritico } from '../../api/productosApi.js';
import { listarCategorias } from '../../api/categoriasApi.js';
import { listarUsuarios } from '../../api/usuariosApi.js';
import { listarBoletas } from '../../api/boletasApi.js';
import { mensajeError } from '../../api/errores.js';
import { formatoPrecio } from '../../utils/formato.js';

export default function Dashboard() {
  useTitulo('Panel de administrador - Pasteleria mil sabores');

  const { tieneRol } = useAuth();
  const esAdmin = tieneRol('ADMIN');
  const [datos, setDatos] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    // El VENDEDOR no tiene permiso para listar usuarios (403), así que solo se piden si es ADMIN
    Promise.all([
      listarProductos(),
      listarCategorias(),
      esAdmin ? listarUsuarios() : Promise.resolve(null),
      listarBoletas()
    ])
      .then(([productos, categorias, usuarios, boletas]) => setDatos({ productos, categorias, usuarios, boletas }))
      .catch(e => setError(mensajeError(e, 'No se pudo cargar el resumen.')));
  }, [esAdmin]);

  const ventas = datos
    ? datos.boletas.filter(b => b.estado === 'PAGADA').reduce((acc, b) => acc + b.total, 0)
    : 0;

  const tarjetas = datos
    ? [
        { titulo: 'Productos', valor: datos.productos.length, icono: '/multimedia/iconos/dashboard-productos.png', color: '#D8829D', fondo: '#f7dfe7' },
        { titulo: 'Productos críticos', valor: datos.productos.filter(esCritico).length, icono: '/multimedia/iconos/dashboard-criticos.png', color: '#d9534f', fondo: '#fbe3e3' },
        { titulo: 'Categorías', valor: datos.categorias.length, icono: '/multimedia/iconos/dashboard-categorias.png', color: '#c27c1a', fondo: '#f8ead3' },
        ...(datos.usuarios ? [{ titulo: 'Usuarios', valor: datos.usuarios.length, icono: '/multimedia/iconos/dashboard-usuarios.png', color: '#7a5547', fondo: '#efe3dc' }] : []),
        { titulo: 'Órdenes', valor: datos.boletas.length, icono: '/multimedia/iconos/dashboard-ordenes.png', color: '#5b7fa6', fondo: '#e2ebf4' },
        { titulo: 'Ventas', valor: formatoPrecio(ventas), icono: '/multimedia/iconos/dashboard-ventas.png', color: '#4e9a6b', fondo: '#dcefe3' }
      ]
    : [];

  return (
    <AdminLayout titulo="Panel de administrador">
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {!datos && !error && <p>Cargando…</p>}
      <div className="row g-3">
        {tarjetas.map(t => (
          <div className="col-6 col-md-4 col-lg" key={t.titulo}>
            <div className="card tarjeta-dato text-center h-100" style={{ '--acento': t.color, '--fondo-icono': t.fondo }}>
              <div className="card-body">
                <span className="tarjeta-dato-icono">
                  <img src={t.icono} alt="" />
                </span>
                <h3 className="card-title h6">{t.titulo}</h3>
                <p className="display-6 mb-0">{t.valor}</p>
              </div>
            </div>
          </div>
        ))}
      </div>
    </AdminLayout>
  );
}
