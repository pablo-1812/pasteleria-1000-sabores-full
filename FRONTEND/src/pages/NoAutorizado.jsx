import { Link } from 'react-router-dom';
import Header from '../components/Header.jsx';
import Footer from '../components/Footer.jsx';
import useTitulo from '../utils/useTitulo.js';
import { useAuth } from '../context/AuthContext.jsx';

export default function NoAutorizado() {
  useTitulo('No autorizado - Pastelería 1000 Sabores');
  const { tieneRol } = useAuth();

  return (
    <>
      <Header />
      <main className="container text-center py-5">
        <div className="pagina-estado">
          <div className="pagina-estado-icono">
            <img src="/multimedia/iconos/bloqueo.png" alt="" />
          </div>
          <h2 className="display-6">403 · No autorizado</h2>
          <p className="lead">Tu cuenta no tiene permisos para ver esta página.</p>
          <Link className="btn btn-dark" to={tieneRol('ADMIN', 'VENDEDOR') ? '/admin' : '/'}>
            Volver
          </Link>
        </div>
      </main>
      <Footer />
    </>
  );
}
