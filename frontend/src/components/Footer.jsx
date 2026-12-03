import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="nav-footer mt-auto py-3">
      <div className="container">
        <div className="row g-4">
          <div className="col-12 col-md-5">
            <p className="footer-marca">Pasteleria mil sabores</p>
            <p className="footer-dato">¡Celebra la dulzura de la vida con Pastelería 1000 Sabores!</p>
          </div>
          <div className="col-6 col-md-4">
            <p className="footer-titulo">Contacto</p>
            <p className="footer-dato">📞 +56 32 1234567</p>
            <p className="footer-dato">📍 La Florida, Región Metropolitana</p>
          </div>
          <div className="col-6 col-md-3">
            <p className="footer-titulo">Horario</p>
            <p className="footer-dato">Lun a Sáb · 11:00 a 20:00</p>
            <p className="footer-dato">Dom · 11:00 a 18:30</p>
          </div>
        </div>
        <hr className="footer-separador" />
        <div className="footer-contenedor d-flex flex-column flex-md-row justify-content-between align-items-center gap-2">
          <p className="footer-texto mb-0">Pasteleria mil sabores &copy; 2026 - Todos los derechos reservados</p>
          <Link className="footer-link" to="/contactanos">Contactanos</Link>
        </div>
      </div>
    </footer>
  );
}
