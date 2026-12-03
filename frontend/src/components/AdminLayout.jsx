import { NavLink } from 'react-router-dom';
import Header from './Header.jsx';
import Footer from './Footer.jsx';
import { useAuth } from '../context/AuthContext.jsx';


const enlaces = [
  { texto: 'Dashboard', ruta: '/admin', roles: ['ADMIN', 'VENDEDOR'] },
  { texto: 'Productos', ruta: '/admin/productos', roles: ['ADMIN'] },
  { texto: 'Categorías', ruta: '/admin/categorias', roles: ['ADMIN'] },
  { texto: 'Usuarios', ruta: '/admin/usuarios', roles: ['ADMIN'] },
  { texto: 'Órdenes', ruta: '/admin/ordenes', roles: ['ADMIN', 'VENDEDOR'] }
];

export default function AdminLayout({ titulo, children }) {
  const { usuario: sesion, tieneRol, logout } = useAuth();

  const handleCerrarSesion = () => {
    logout();
  };

  return (
    <>
      <Header />

      <main className="flex-grow-1 panel-main">
        <div className="container">
          <div className="panel-cabecera d-flex flex-wrap justify-content-between align-items-center gap-3">
            <div>
              <h2 className="mb-0">{titulo}</h2>
              <p className="mb-0">
                Bienvenido, {sesion ? sesion.nombre : ''}
                {sesion && <span className="panel-rol">{sesion.rol}</span>}
              </p>
            </div>
            <button type="button" className="btn btn-crema" onClick={handleCerrarSesion}>
              Cerrar sesión
            </button>
          </div>

          <ul className="nav panel-menu">
            {enlaces.filter(e => tieneRol(...e.roles)).map(e => (
              <li className="nav-item" key={e.ruta}>
                <NavLink
                  end
                  to={e.ruta}
                  className={({ isActive }) => 'nav-link' + (isActive ? ' active' : '')}
                >
                  {e.texto}
                </NavLink>
              </li>
            ))}
          </ul>

          {children}
        </div>
      </main>

      <Footer />
    </>
  );
}
