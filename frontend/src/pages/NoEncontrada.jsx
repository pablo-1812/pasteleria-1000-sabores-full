import { Link } from 'react-router-dom';
import Header from '../components/Header.jsx';
import Footer from '../components/Footer.jsx';
import useTitulo from '../utils/useTitulo.js';

// Se muestra cuando la URL no corresponde a ninguna ruta de App.jsx
export default function NoEncontrada() {
  useTitulo('Página no encontrada - Pastelería 1000 Sabores');

  return (
    <>
      <Header />
      <main className="container text-center py-5">
        <div className="pagina-estado">
          <div className="pagina-estado-icono">
            <img src="/multimedia/logo pasteleria.png" alt="" />
          </div>
          <h2 className="display-6">404 · Página no encontrada</h2>
          <p className="lead">La dirección que ingresaste no existe.</p>
          <Link className="btn btn-dark" to="/">
            Volver al inicio
          </Link>
        </div>
      </main>
      <Footer />
    </>
  );
}
