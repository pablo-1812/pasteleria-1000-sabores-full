import { NavLink } from 'react-router-dom';
import Header from './Header.jsx';
import Footer from './Footer.jsx';
import { useAuth } from '../context/AuthContext.jsx';

// roles: quién ve cada opción del menú (debe coincidir con las rutas protegidas de App.jsx)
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

      <main className="flex-grow-1 py-4" style={{ backgroundColor: '#d8c2ad' }}>
        <div className="container">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <div>
              <h2 className="mb-0">{titulo}</h2>
              <p className="mb-0">Bienvenido, {sesion ? sesion.nombre : ''}</p>
            </div>
            <button type="button" className="btn btn-outline-dark" onClick={handleCerrarSesion}>
              Cerrar sesión
            </button>
          </div>

          <ul className="nav nav-pills mb-4">
            {enlaces.filter(e => tieneRol(...e.roles)).map(e => (
              <li className="nav-item" key={e.ruta}>
                <NavLink
                  end
                  to={e.ruta}
                  className={({ isActive }) => 'nav-link text-dark' + (isActive ? ' active bg-white' : '')}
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
