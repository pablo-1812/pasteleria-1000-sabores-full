import { useCallback, useEffect, useState } from 'react';
import AdminLayout from '../../components/AdminLayout.jsx';
import useTitulo from '../../utils/useTitulo.js';
import {
  listarUsuarios,
  crearUsuario,
  actualizarUsuario,
  eliminarUsuario
} from '../../api/usuariosApi.js';
import { mensajeError } from '../../api/errores.js';
import { listarBoletas, codigoBoleta } from '../../api/boletasApi.js';
import { formatoFecha, formatoPrecio } from '../../utils/formato.js';
import { useAuth } from '../../context/AuthContext.jsx';
import { validarRut } from '../../utils/validarRut.js';

const formVacio = {
  rut: '',
  nombre: '',
  apellido: '',
  email: '',
  password: '',
  rol: 'CLIENTE',
  activo: true
};

const ROLES = [
  { valor: 'CLIENTE', texto: 'Cliente' },
  { valor: 'VENDEDOR', texto: 'Vendedor' },
  { valor: 'ADMIN', texto: 'Administrador' }
];

export default function UsuariosAdmin() {
  useTitulo('Usuarios - Panel de administrador');

  const { usuario: sesion } = useAuth();
  const [usuarios, setUsuarios] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [form, setForm] = useState(formVacio);
  const [editandoId, setEditandoId] = useState(null);
  const [historialDe, setHistorialDe] = useState(null);
  const [guardando, setGuardando] = useState(false);
  const [boletas, setBoletas] = useState([]);

  const handleChange = campo => e => setForm({ ...form, [campo]: e.target.value });

  const limpiar = () => {
    setForm(formVacio);
    setEditandoId(null);
  };

  const cargar = useCallback(async () => {
    try {
      const [lista, todas] = await Promise.all([listarUsuarios(), listarBoletas()]);
      setUsuarios(lista);
      setBoletas(todas);
      setError('');
    } catch (e) {
      setError(mensajeError(e, 'No se pudo cargar la lista de usuarios.'));
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => {
    cargar();
  }, [cargar]);

  const handleSubmit = async e => {
    e.preventDefault();
    setError('');

    if (form.rut.trim() !== '' && !validarRut(form.rut)) {
      setError('El RUT ingresado no es válido.');
      return;
    }
    const datos = {
      rut: form.rut.trim() === '' ? null : form.rut.trim(),
      nombre: form.nombre.trim(),
      apellido: form.apellido.trim(),
      email: form.email.trim(),
      rol: form.rol,
      activo: form.activo
    };

    if (form.password !== '') datos.password = form.password;

    setGuardando(true);
    try {
      if (editandoId === null) {
        await crearUsuario(datos);
      } else {
        await actualizarUsuario(editandoId, datos);
      }
      await cargar();
      limpiar();
    } catch (err) {
      setError(mensajeError(err, 'No se pudo guardar el usuario.')); 
    } finally {
      setGuardando(false);
    }
  };

  const handleEditar = u => {
    setForm({
      rut: u.rut || '',
      nombre: u.nombre,
      apellido: u.apellido,
      email: u.email,
      password: '',
      rol: u.rol,
      activo: u.activo
    });
    setEditandoId(u.id);
    setError('');
  };

  const handleEliminar = async u => {
    if (sesion && sesion.id === u.id) {
      setError('No puedes eliminar tu propio usuario.');
      return;
    }
    if (!confirm(`¿Eliminar al usuario "${u.email}"?`)) return;
    try {
      await eliminarUsuario(u.id);
      if (editandoId === u.id) limpiar();
      if (historialDe && historialDe.id === u.id) setHistorialDe(null);
      await cargar();
    } catch (err) {
      setError(mensajeError(err, 'No se pudo eliminar el usuario.')); // 409 = tiene boletas
    }
  };

  // Historial: boletas del usuario seleccionado (vienen de GET /api/v1/boletas)
  const ordenes = historialDe ? boletas.filter(b => b.usuarioId === historialDe.id) : [];

  return (
    <AdminLayout titulo="Usuarios">
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      <div className="row g-4">
        <div className="col-lg-4">
          <div className="card">
            <div className="card-body">
              <h3 className="h5">{editandoId === null ? 'Nuevo usuario' : 'Editar usuario'}</h3>
              <form onSubmit={handleSubmit}>
                <div className="mb-2">
                  <label className="form-label" htmlFor="rutUsuario">RUT (opcional)</label>
                  <input
                    className="form-control"
                    id="rutUsuario"
                    type="text"
                    placeholder="12345678-5"
                    value={form.rut}
                    onChange={handleChange('rut')}
                  />
                </div>
                <div className="mb-2">
                  <label className="form-label" htmlFor="nombreUsuario">Nombre</label>
                  <input
                    className="form-control"
                    id="nombreUsuario"
                    type="text"
                    required
                    value={form.nombre}
                    onChange={handleChange('nombre')}
                  />
                </div>
                <div className="mb-2">
                  <label className="form-label" htmlFor="apellidoUsuario">Apellido</label>
                  <input
                    className="form-control"
                    id="apellidoUsuario"
                    type="text"
                    required
                    value={form.apellido}
                    onChange={handleChange('apellido')}
                  />
                </div>
                <div className="mb-2">
                  <label className="form-label" htmlFor="correoUsuario">Correo</label>
                  <input
                    className="form-control"
                    id="correoUsuario"
                    type="email"
                    required
                    value={form.email}
                    onChange={handleChange('email')}
                  />
                </div>
                <div className="mb-2">
                  <label className="form-label" htmlFor="contrasenaUsuario">
                    {editandoId === null ? 'Contraseña' : 'Nueva contraseña (opcional)'}
                  </label>
                  <input
                    className="form-control"
                    id="contrasenaUsuario"
                    type="password"
                    minLength={8}
                    autoComplete="new-password"
                    required={editandoId === null}
                    placeholder={editandoId === null ? 'Mínimo 8 caracteres' : 'Dejar vacío para no cambiarla'}
                    value={form.password}
                    onChange={handleChange('password')}
                  />
                </div>
                <div className="mb-2">
                  <label className="form-label" htmlFor="rolUsuario">Rol</label>
                  <select
                    className="form-select"
                    id="rolUsuario"
                    value={form.rol}
                    onChange={handleChange('rol')}
                  >
                    {ROLES.map(r => (
                      <option key={r.valor} value={r.valor}>{r.texto}</option>
                    ))}
                  </select>
                </div>
                <div className="form-check mb-3">
                  <input
                    className="form-check-input"
                    id="activoUsuario"
                    type="checkbox"
                    checked={form.activo}
                    onChange={e => setForm({ ...form, activo: e.target.checked })}
                  />
                  <label className="form-check-label" htmlFor="activoUsuario">Usuario activo</label>
                </div>
                <button type="submit" className="btn btn-dark me-2" disabled={guardando}>
                  {editandoId === null ? 'Guardar' : 'Actualizar'}
                </button>
                {editandoId !== null && (
                  <button type="button" className="btn btn-outline-secondary" onClick={limpiar}>
                    Cancelar
                  </button>
                )}
              </form>
            </div>
          </div>
        </div>

        <div className="col-lg-8">
          <div className="table-responsive bg-white rounded">
            <table className="table align-middle mb-0">
              <thead>
                <tr>
                  <th>RUT</th>
                  <th>Nombre</th>
                  <th>Correo</th>
                  <th>Rol</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {cargando && (
                  <tr>
                    <td colSpan="6" className="text-center">Cargando usuarios…</td>
                  </tr>
                )}
                {!cargando && usuarios.length === 0 && (
                  <tr>
                    <td colSpan="6" className="text-center">No hay usuarios.</td>
                  </tr>
                )}
                {usuarios.map(u => (
                  <tr key={u.id}>
                    <td>{u.rut || '—'}</td>
                    <td>{u.nombre} {u.apellido}</td>
                    <td>{u.email}</td>
                    <td>{u.rol}</td>
                    <td>
                      <span className={`badge ${u.activo ? 'text-bg-success' : 'text-bg-secondary'}`}>
                        {u.activo ? 'Activo' : 'Inactivo'}
                      </span>
                    </td>
                    <td className="text-nowrap">
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-dark me-2"
                        onClick={() => handleEditar(u)}
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-secondary me-2"
                        onClick={() => setHistorialDe(u)}
                      >
                        Historial
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleEliminar(u)}
                      >
                        Eliminar
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {historialDe && (
            <div className="card mt-3">
              <div className="card-body">
                <h3 className="h5">Historial de compras de {historialDe.nombre} {historialDe.apellido}</h3>
                {ordenes.length === 0 ? (
                  <p className="mb-0">Este usuario todavía no tiene compras.</p>
                ) : (
                  <ul className="mb-0">
                    {ordenes.map(o => (
                      <li key={o.id}>
                        {codigoBoleta(o.id)} - {formatoFecha(o.fecha)} - {formatoPrecio(o.total)} ({o.estado})
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            </div>
          )}
        </div>
      </div>
    </AdminLayout>
  );
}
