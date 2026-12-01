import { useEffect, useState } from 'react';
import AdminLayout from '../../components/AdminLayout.jsx';
import useTitulo from '../../utils/useTitulo.js';
import { listarProductos } from '../../api/productosApi.js';
import { listarCategorias } from '../../api/categoriasApi.js';
import { listarUsuarios } from '../../api/usuariosApi.js';
import { listarBoletas } from '../../api/boletasApi.js';

// Si una consulta falla (por ejemplo, un VENDEDOR no puede listar usuarios) se muestra '-'
const intentar = promesa => promesa.then(lista => lista).catch(() => null);

export default function Dashboard() {
  useTitulo('Panel de administrador - Pasteleria mil sabores');

  const [datos, setDatos] = useState({ productos: null, categorias: null, usuarios: null, ordenes: null });
  const [cargando, setCargando] = useState(true);

  useEffect(() => {
    Promise.all([
      intentar(listarProductos()),
      intentar(listarCategorias()),
      intentar(listarUsuarios()),
      intentar(listarBoletas())
    ]).then(([productos, categorias, usuarios, ordenes]) => {
      setDatos({ productos, categorias, usuarios, ordenes });
      setCargando(false);
    });
  }, []);

  const contar = lista => (cargando ? '...' : lista ? lista.length : '-');
  const criticos = datos.productos ? datos.productos.filter(p => p.stock <= p.stockCritico) : null;

  const tarjetas = [
    { titulo: 'Productos', valor: contar(datos.productos) },
    { titulo: 'Productos críticos', valor: contar(criticos) },
    { titulo: 'Categorías', valor: contar(datos.categorias) },
    { titulo: 'Usuarios', valor: contar(datos.usuarios) },
    { titulo: 'Órdenes', valor: contar(datos.ordenes) }
  ];

  return (
    <AdminLayout titulo="Panel de administrador">
      <div className="row g-3">
        {tarjetas.map(t => (
          <div className="col-6 col-md-4 col-lg" key={t.titulo}>
            <div className="card text-center h-100">
              <div className="card-body">
                <h3 className="card-title h6">{t.titulo}</h3>
                <p className="display-6 mb-0">{t.valor}</p>
              </div>
            </div>
          </div>
        ))}
      </div>
    </AdminLayout>
  );
}
