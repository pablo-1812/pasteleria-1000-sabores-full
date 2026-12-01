import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Header from '../components/Header.jsx';
import Footer from '../components/Footer.jsx';
import useTitulo from '../utils/useTitulo.js';
import { validarRut } from '../utils/validarRut.js';
import estilos from '../styles/usuario.css?inline';
import { useAuth } from '../context/AuthContext.jsx';
import { mensajeError } from '../api/errores.js';

export default function Registro() {
  useTitulo('Registro - Pastelería 1000 Sabores');

  const navigate = useNavigate();
  const { registrar } = useAuth();
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);
  const [form, setForm] = useState({
    nombre: '',
    apellido: '',
    rut: '',
    correo: '',
    contrasena: '',
    confirmar: ''
  });

  const handleChange = campo => e => setForm({ ...form, [campo]: e.target.value });

  const handleSubmit = async event => {
    event.preventDefault();
    setError('');

    if (!validarRut(form.rut)) {
      setError('El RUT ingresado no es válido.');
      return;
    }
    if (form.contrasena.length < 8) {
      setError('La contraseña debe tener al menos 8 caracteres.');
      return;
    }
    if (form.contrasena !== form.confirmar) {
      setError('Las contraseñas no coinciden.');
      return;
    }
    setEnviando(true);
    try {
      // El backend siempre crea al usuario con rol CLIENTE
      await registrar({
        nombre: form.nombre.trim(),
        apellido: form.apellido.trim(),
        rut: form.rut.trim(),
        email: form.correo.trim(),
        password: form.contrasena
      });
      navigate('/usuario/inicio-sesion', { state: { registrado: true } });
    } catch (e) {
      // 409 = el email (o RUT) ya está registrado
      setError(mensajeError(e, 'No fue posible completar el registro.'));
    } finally {
      setEnviando(false);
    }
  };

  return (
    <>
      <style>{estilos}</style>

      <Header />

      {/* Contenido principal */}
      <main className="contenido-principal">
        <section className="seccion-registro">
          <h2 className="titulo-seccion">Registro de Usuario</h2>
          <p className="descripcion">Crea una cuenta en Pastelería 1000 Sabores.</p>
          {error && (
            <div className="alert alert-danger" role="alert">
              {error}
            </div>
          )}
          {/* Formulario */}
          <form className="formulario-registro" onSubmit={handleSubmit}>
            <div className="campo-formulario">
              <label className="etiqueta" htmlFor="nombre">Nombre:</label>
              <br />
              <input className="campo" type="text" id="nombre" name="nombre" required
                value={form.nombre} onChange={handleChange('nombre')} />
            </div>

            <div className="campo-formulario">
              <label className="etiqueta" htmlFor="apellido">Apellido:</label>
              <br />
              <input className="campo" type="text" id="apellido" name="apellido" required
                value={form.apellido} onChange={handleChange('apellido')} />
            </div>

            <div className="campo-formulario">
              <label className="etiqueta" htmlFor="rut">Rut:</label>
              <br />
              <input className="campo" type="text" id="rut" name="rut" placeholder="12345678-9" required
                value={form.rut} onChange={handleChange('rut')} />
            </div>

            <div className="campo-formulario">
              <label className="etiqueta" htmlFor="correo">Correo electrónico:</label>
              <br />
              <input className="campo" type="email" id="correo" name="correo" required
                value={form.correo} onChange={handleChange('correo')} />
            </div>

            <div className="campo-formulario">
              <label className="etiqueta" htmlFor="contrasena"> Contraseña:</label>
              <br />
              <input className="campo" type="password" id="contrasena" name="contrasena" required
                value={form.contrasena} onChange={handleChange('contrasena')} />
            </div>

            <div className="campo-formulario">
              <label className="etiqueta" htmlFor="confirmar-contrasena">Confirmar contraseña:</label>
              <br />
              <input className="campo" type="password" id="confirmar-contrasena" name="confirmar-contrasena" required
                value={form.confirmar} onChange={handleChange('confirmar')} />
            </div>

            <button className="boton" type="submit" disabled={enviando}>
              {enviando ? 'Registrando…' : 'Registrarse'}
            </button>
          </form>

          <p className="texto-login">
            ¿Ya tienes una cuenta?{' '}
            <Link className="enlace-login" to="/usuario/inicio-sesion">Inicia sesión aquí</Link>
          </p>
        </section>
      </main>

      <Footer />
    </>
  );
}
