import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import Header from '../components/Header.jsx';
import Footer from '../components/Footer.jsx';
import useTitulo from '../utils/useTitulo.js';
import { useAuth } from '../context/AuthContext.jsx';
import { mensajeError } from '../api/errores.js';
import estilos from '../styles/usuario.css?inline';

// ADMIN y VENDEDOR aterrizan en el panel; el CLIENTE en el inicio.
const destinoPorRol = rol => (rol === 'ADMIN' || rol === 'VENDEDOR' ? '/admin' : '/');

export default function InicioSesion() {
  useTitulo('Inicio de Sesión - Pastelería 1000 Sabores');

  const navigate = useNavigate();
  const ubicacion = useLocation();
  const { autenticado, rol, login } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  // Si ya hay sesión, no tiene sentido mostrar el login
  if (autenticado) {
    return <Navigate to={destinoPorRol(rol)} replace />;
  }

  const handleSubmit = async event => {
    event.preventDefault();
    setError('');
    setEnviando(true);
    try {
      const usuario = await login(email.trim(), password);
      const volverA = ubicacion.state && ubicacion.state.desde ? ubicacion.state.desde.pathname : null;
      navigate(volverA || destinoPorRol(usuario.rol), { replace: true });
    } catch (e) {
      // 401 = credenciales inválidas (mensaje genérico del backend, también para usuarios inactivos)
      setError(mensajeError(e, 'No fue posible iniciar sesión.'));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <>
      <style>{estilos}</style>

      <Header />

      {/* Principal */}
      <main className="contenido-principal">
        <section className="seccion-login">
          <h2 className="titulo-seccion">Inicio de Sesión </h2>
          <p className="descripcion">Ingresa a tu cuenta.</p>

          {ubicacion.state && ubicacion.state.registrado && (
            <div className="alert alert-success" role="status">
              Registro realizado correctamente. Ya puedes iniciar sesión.
            </div>
          )}
          {error && (
            <div className="alert alert-danger" role="alert">
              {error}
            </div>
          )}

          {/* Formulario */}
          <form className="formulario-login" onSubmit={handleSubmit}>
            <div className="campo-formulario">
              <label className="etiqueta" htmlFor="correo">Correo electrónico:</label>
              <br />
              <input
                className="campo"
                type="email"
                id="correo"
                name="correo"
                required
                value={email}
                onChange={e => setEmail(e.target.value)}
              />
            </div>

            <div className="campo-formulario">
              <label className="etiqueta" htmlFor="contrasena">Contraseña:</label>
              <br />
              <input
                className="campo"
                type="password"
                id="contrasena"
                name="contrasena"
                required
                value={password}
                onChange={e => setPassword(e.target.value)}
              />
            </div>
            <button className="boton" type="submit" disabled={enviando}>
              {enviando ? 'Ingresando…' : 'Iniciar Sesión'}
            </button>
          </form>
          <p className="texto-registro">
            ¿Todavia no tienes cuenta?{' '}
            <Link className="enlace-registro" to="/usuario/registro">Regístrate aqui</Link>
          </p>
        </section>
      </main>

      <Footer />
    </>
  );
}
