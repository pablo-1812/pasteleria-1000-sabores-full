import { useCallback, useEffect, useState } from 'react';
import AdminLayout from '../../components/AdminLayout.jsx';
import useTitulo from '../../utils/useTitulo.js';
import {
  listarProductos,
  crearProducto,
  actualizarProducto,
  eliminarProducto,
  esCritico
} from '../../api/productosApi.js';
import { listarCategorias } from '../../api/categoriasApi.js';
import { mensajeError } from '../../api/errores.js';
import { formatoPrecio } from '../../utils/formato.js';

const formVacio = {
  codigo: '',
  nombre: '',
  categoriaId: '',
  descripcion: '',
  precio: '',
  stock: '',
  stockCritico: '5',
  oferta: false,
  precioOferta: '',
  activo: true
};

export default function ProductosAdmin() {
  useTitulo('Productos - Panel de administrador');

  const [productos, setProductos] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [form, setForm] = useState(formVacio);
  const [editando, setEditando] = useState(null); // id del producto en edición
  const [soloCriticos, setSoloCriticos] = useState(false);
  const [error, setError] = useState('');
  const [cargando, setCargando] = useState(true);
  const [guardando, setGuardando] = useState(false);

  const lista = soloCriticos ? productos.filter(esCritico) : productos;
  const cantidadCriticos = productos.filter(esCritico).length;

  const handleChange = campo => e => setForm({ ...form, [campo]: e.target.value });

  const limpiar = () => {
    setForm(formVacio);
    setEditando(null);
  };

  const refrescar = useCallback(async () => {
    try {
      const [prods, cats] = await Promise.all([listarProductos(), listarCategorias()]);
      setProductos(prods);
      setCategorias(cats);
    } catch (e) {
      setError(mensajeError(e, 'No se pudieron cargar los productos.'));
    } finally {
      setCargando(false);
    }
  }, []);

  useEffect(() => {
    refrescar();
  }, [refrescar]);

  const handleSubmit = async e => {
    e.preventDefault();
    setError('');

    const datos = {
      codigo: form.codigo.trim(),
      nombre: form.nombre.trim(),
      categoriaId: Number(form.categoriaId),
      descripcion: form.descripcion.trim(),
      precio: Number(form.precio),
      stock: Number(form.stock),
      stockCritico: Number(form.stockCritico),
      oferta: form.oferta,
      precioOferta: form.oferta ? Number(form.precioOferta) : null,
      activo: form.activo
    };

    if (datos.oferta && datos.precioOferta >= datos.precio) {
      setError('El precio de oferta debe ser menor al precio normal.');
      return;
    }

    setGuardando(true);
    try {
      if (editando === null) {
        await crearProducto(datos);           // POST /api/v1/productos
      } else {
        await actualizarProducto(editando, datos); // PUT /api/v1/productos/{id}
      }
      await refrescar();
      limpiar();
    } catch (err) {
      setError(mensajeError(err, 'No se pudo guardar el producto.')); // 409 = código repetido
    } finally {
      setGuardando(false);
    }
  };

  const handleEditar = p => {
    setForm({
      codigo: p.codigo,
      nombre: p.nombre,
      categoriaId: String(p.categoriaId),
      descripcion: p.descripcion || '',
      precio: String(p.precio),
      stock: String(p.stock),
      stockCritico: String(p.stockCritico),
      oferta: p.oferta,
      precioOferta: p.precioOferta === null ? '' : String(p.precioOferta),
      activo: p.activo
    });
    setEditando(p.id);
    setError('');
  };

  const handleEliminar = async p => {
    if (!confirm(`¿Eliminar el producto "${p.nombre}"?`)) return;
    setError('');
    try {
      await eliminarProducto(p.id); // DELETE /api/v1/productos/{id}
      if (editando === p.id) limpiar();
      await refrescar();
    } catch (err) {
      setError(mensajeError(err, 'No se pudo eliminar el producto.')); // 409 = está en boletas
    }
  };

  return (
    <AdminLayout titulo="Productos">
      {error && (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      )}
      <div className="row g-4">
        <div className="col-lg-4">
          <div className="card">
            <div className="card-body">
              <h3 className="h5">{editando === null ? 'Nuevo producto' : 'Editar producto'}</h3>
              <form onSubmit={handleSubmit}>
                <div className="mb-2">
                  <label className="form-label" htmlFor="codigoProducto">Código</label>
                  <input
                    className="form-control"
                    id="codigoProducto"
                    type="text"
                    required
                    value={form.codigo}
                    onChange={handleChange('codigo')}
                  />
                </div>
                <div className="mb-2">
                  <label className="form-label" htmlFor="nombreProducto">Nombre</label>
                  <input
                    className="form-control"
                    id="nombreProducto"
                    type="text"
                    required
                    value={form.nombre}
                    onChange={handleChange('nombre')}
                  />
                </div>
                <div className="mb-2">
                  <label className="form-label" htmlFor="categoriaProducto">Categoría</label>
                  <select
                    className="form-select"
                    id="categoriaProducto"
                    required
                    value={form.categoriaId}
                    onChange={handleChange('categoriaId')}
                  >
                    <option value="">Selecciona una categoría</option>
                    {categorias.map(c => (
                      <option key={c.id} value={c.id}>{c.nombre}</option>
                    ))}
                  </select>
                </div>
                <div className="mb-2">
                  <label className="form-label" htmlFor="descripcionProducto">Descripción</label>
                  <textarea
                    className="form-control"
                    id="descripcionProducto"
                    rows="3"
                    value={form.descripcion}
                    onChange={handleChange('descripcion')}
                  />
                </div>
                <div className="row g-2 mb-2">
                  <div className="col-4">
                    <label className="form-label" htmlFor="precioProducto">Precio</label>
                    <input
                      className="form-control"
                      id="precioProducto"
                      type="number"
                      min="1"
                      required
                      value={form.precio}
                      onChange={handleChange('precio')}
                    />
                  </div>
                  <div className="col-4">
                    <label className="form-label" htmlFor="stockProducto">Stock</label>
                    <input
                      className="form-control"
                      id="stockProducto"
                      type="number"
                      min="0"
                      required
                      value={form.stock}
                      onChange={handleChange('stock')}
                    />
                  </div>
                  <div className="col-4">
                    <label className="form-label" htmlFor="criticoProducto">Crítico</label>
                    <input
                      className="form-control"
                      id="criticoProducto"
                      type="number"
                      min="0"
                      required
                      value={form.stockCritico}
                      onChange={handleChange('stockCritico')}
                    />
                  </div>
                </div>
                <div className="form-check mb-2">
                  <input
                    className="form-check-input"
                    id="ofertaProducto"
                    type="checkbox"
                    checked={form.oferta}
                    onChange={e => setForm({ ...form, oferta: e.target.checked })}
                  />
                  <label className="form-check-label" htmlFor="ofertaProducto">En oferta</label>
                </div>
                {form.oferta && (
                  <div className="mb-2">
                    <label className="form-label" htmlFor="precioOfertaProducto">Precio de oferta</label>
                    <input
                      className="form-control"
                      id="precioOfertaProducto"
                      type="number"
                      min="0"
                      required
                      value={form.precioOferta}
                      onChange={handleChange('precioOferta')}
                    />
                  </div>
                )}
                <div className="form-check mb-2">
                  <input
                    className="form-check-input"
                    id="activoProducto"
                    type="checkbox"
                    checked={form.activo}
                    onChange={e => setForm({ ...form, activo: e.target.checked })}
                  />
                  <label className="form-check-label" htmlFor="activoProducto">
                    Activo (visible en el catálogo)
                  </label>
                </div>
                <button type="submit" className="btn btn-dark me-2 mt-2" disabled={guardando}>
                  {guardando ? 'Guardando…' : editando === null ? 'Guardar' : 'Actualizar'}
                </button>
                {editando !== null && (
                  <button type="button" className="btn btn-outline-secondary mt-2" onClick={limpiar}>
                    Cancelar
                  </button>
                )}
              </form>
            </div>
          </div>
        </div>

        <div className="col-lg-8">
          <div className="form-check mb-2">
            <input
              className="form-check-input"
              id="soloCriticos"
              type="checkbox"
              checked={soloCriticos}
              onChange={e => setSoloCriticos(e.target.checked)}
            />
            <label className="form-check-label" htmlFor="soloCriticos">
              Mostrar solo productos críticos ({cantidadCriticos})
            </label>
          </div>

          <div className="table-responsive bg-white rounded">
            <table className="table align-middle mb-0">
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Nombre</th>
                  <th>Categoría</th>
                  <th>Precio</th>
                  <th>Stock</th>
                  <th>Oferta</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {lista.length === 0 && (
                  <tr>
                    <td colSpan="7" className="text-center py-3">
                      {cargando ? 'Cargando…' : 'No hay productos para mostrar.'}
                    </td>
                  </tr>
                )}
                {lista.map(p => (
                  <tr key={p.id} className={p.activo ? '' : 'text-muted'}>
                    <td>{p.codigo}</td>
                    <td>
                      {p.nombre}
                      {!p.activo && <span className="badge text-bg-secondary ms-1">Inactivo</span>}
                    </td>
                    <td>{p.categoriaNombre}</td>
                    <td>{formatoPrecio(p.precio)}</td>
                    <td>
                      {p.stock}
                      {esCritico(p) && (
                        <span className="badge text-bg-danger ms-1">Crítico</span>
                      )}
                    </td>
                    <td>{p.oferta ? formatoPrecio(p.precioOferta) : '-'}</td>
                    <td className="text-nowrap">
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-dark me-2"
                        onClick={() => handleEditar(p)}
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-danger"
                        onClick={() => handleEliminar(p)}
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
