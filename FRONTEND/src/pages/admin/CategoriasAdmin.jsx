import { useCallback, useEffect, useState } from 'react';
import AdminLayout from '../../components/AdminLayout.jsx';
import useTitulo from '../../utils/useTitulo.js';
import {
  listarCategorias,
  crearCategoria,
  actualizarCategoria,
  eliminarCategoria
} from '../../api/categoriasApi.js';
import { listarProductos } from '../../api/productosApi.js';
import { mensajeError } from '../../api/errores.js';

const formVacio = { nombre: '', descripcion: '' };

export default function CategoriasAdmin() {
  useTitulo('Categorías - Panel de administrador');

  const [categorias, setCategorias] = useState([]);
  const [productos, setProductos] = useState([]);
  const [form, setForm] = useState(formVacio);
  const [editandoId, setEditandoId] = useState(null);
  const [error, setError] = useState('');
  const [guardando, setGuardando] = useState(false);

  const handleChange = campo => e => setForm({ ...form, [campo]: e.target.value });

  const limpiar = () => {
    setForm(formVacio);
    setEditandoId(null);
  };

  const refrescar = useCallback(async () => {
    try {
      const [cats, prods] = await Promise.all([listarCategorias(), listarProductos()]);
      setCategorias(cats);
      setProductos(prods);
    } catch (e) {
      setError(mensajeError(e, 'No se pudieron cargar las categorías.'));
    }
  }, []);

  useEffect(() => {
    refrescar();
  }, [refrescar]);

  const productosDe = id => productos.filter(p => p.categoriaId === id).length;

  const handleSubmit = async e => {
    e.preventDefault();
    setError('');
    const datos = { nombre: form.nombre.trim(), descripcion: form.descripcion.trim() };

    setGuardando(true);
    try {
      if (editandoId === null) {
        await crearCategoria(datos);               // POST /api/v1/categorias
      } else {
        await actualizarCategoria(editandoId, datos); // PUT /api/v1/categorias/{id}
      }
      await refrescar();
      limpiar();
    } catch (err) {
      setError(mensajeError(err, 'No se pudo guardar la categoría.')); // 409 = nombre repetido
    } finally {
      setGuardando(false);
    }
  };

  const handleEditar = categoria => {
    setForm({ nombre: categoria.nombre, descripcion: categoria.descripcion || '' });
    setEditandoId(categoria.id);
    setError('');
  };

  const handleEliminar = async categoria => {
    if (!confirm(`¿Eliminar la categoría "${categoria.nombre}"?`)) return;
    setError('');
    try {
      await eliminarCategoria(categoria.id); // DELETE /api/v1/categorias/{id}
      if (editandoId === categoria.id) limpiar();
      await refrescar();
    } catch (err) {
      setError(mensajeError(err, 'No se pudo eliminar la categoría.')); // 409 = tiene productos
    }
  };

  return (
    <AdminLayout titulo="Categorías">
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      <div className="row g-4">
        <div className="col-lg-4">
          <div className="card">
            <div className="card-body">
              <h3 className="h5">{editandoId === null ? 'Nueva categoría' : 'Editar categoría'}</h3>
              <form onSubmit={handleSubmit}>
                <div className="mb-3">
                  <label className="form-label" htmlFor="nombreCategoria">Nombre</label>
                  <input
                    className="form-control"
                    id="nombreCategoria"
                    type="text"
                    required
                    value={form.nombre}
                    onChange={handleChange('nombre')}
                  />
                </div>
                <div className="mb-3">
                  <label className="form-label" htmlFor="descripcionCategoria">Descripción</label>
                  <input
                    className="form-control"
                    id="descripcionCategoria"
                    type="text"
                    value={form.descripcion}
                    onChange={handleChange('descripcion')}
                  />
                </div>
                <button type="submit" className="btn btn-dark me-2" disabled={guardando}>
                  {guardando ? 'Guardando…' : editandoId === null ? 'Guardar' : 'Actualizar'}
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
                  <th>ID</th>
                  <th>Nombre</th>
                  <th>Descripción</th>
                  <th>Productos</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {categorias.map(c => (
                  <tr key={c.id}>
                    <td>{c.id}</td>
                    <td>{c.nombre}</td>
                    <td>{c.descripcion}</td>
                    <td>{productosDe(c.id)}</td>
                    <td>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-dark me-2"
                        onClick={() => handleEditar(c)}
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleEliminar(c)}
                      >
                        Eliminar
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </AdminLayout>
  );
}
