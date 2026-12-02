import { useEffect, useState } from 'react';
import Header from '../components/Header.jsx';
import Footer from '../components/Footer.jsx';
import ProductoCard from '../components/ProductoCard.jsx';
import useTitulo from '../utils/useTitulo.js';
import { listarProductos } from '../api/productosApi.js';
import { listarCategorias } from '../api/categoriasApi.js';
import { mensajeError } from '../api/errores.js';
import estilos from '../styles/catalogo.css?inline';

const TODAS = 'Todas';

export default function Catalogo() {
  useTitulo('Catálogo - Pasteleria mil sabores');

  const [productos, setProductos] = useState([]);
  const [categorias, setCategorias] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [categoriaActual, setCategoriaActual] = useState(TODAS);
  const [busqueda, setBusqueda] = useState('');

  // Productos y categorías vienen del backend (GET públicos, no necesitan login)
  useEffect(() => {
    let activo = true;
    Promise.all([listarProductos(), listarCategorias()])
      .then(([prods, cats]) => {
        if (!activo) return;
        setProductos(prods.filter(p => p.activo));
        setCategorias(cats);
      })
      .catch(e => activo && setError(mensajeError(e, 'No se pudo cargar el catálogo.')))
      .finally(() => activo && setCargando(false));
    return () => {
      activo = false;
    };
  }, []);

  const texto = busqueda.toLowerCase();
  const filtrados = productos.filter(p => {
    const coincideCategoria = categoriaActual === TODAS || p.categoriaNombre === categoriaActual;
    const coincideTexto =
      p.nombre.toLowerCase().includes(texto) || (p.descripcion || '').toLowerCase().includes(texto);
    return coincideCategoria && coincideTexto;
  });

  const botones = [TODAS, ...categorias.map(c => c.nombre)];

  return (
    <>
      <style>{estilos}</style>

      <Header />

      <main>
        <section className="contenedor-principal container py-4">
          <h2 className="portada-titulo">Nuestro Catálogo</h2>
          <p className="portada-baja">
            Explora nuestras variedades, personaliza tus productos y añádelos al carrito.
          </p>

          <div className="panel-busqueda d-flex flex-column gap-3 p-3 mb-4">
            <input
              type="text"
              id="inputBuscar"
              className="campo-buscar form-control"
              placeholder="Buscar por nombre o descripción..."
              value={busqueda}
              onChange={e => setBusqueda(e.target.value)}
            />

            <div className="contenedor-filtros d-flex flex-wrap gap-2">
              {botones.map(cat => (
                <button
                  key={cat}
                  type="button"
                  className={`btn btn-sm rounded-pill btn-filtro${categoriaActual === cat ? ' active' : ''}`}
                  onClick={() => setCategoriaActual(cat)}
                >
                  {cat}
                </button>
              ))}
            </div>
          </div>

          {error && <div className="alert alert-danger" role="alert">{error}</div>}

          <div
            className="grid-productos row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4"
            id="contenedorProductos"
          >
            {cargando ? (
              <div className="col-12">
                <p className="mensaje-vacio">Cargando productos…</p>
              </div>
            ) : filtrados.length === 0 ? (
              <div className="col-12">
                <p className="mensaje-vacio">
                  No se encontraron productos que coincidan con tu búsqueda.
                </p>
              </div>
            ) : (
              filtrados.map(p => (
                <div className="col" key={p.id}>
                  <ProductoCard producto={p} />
                </div>
              ))
            )}
          </div>
        </section>
      </main>

      <Footer />
    </>
  );
}
