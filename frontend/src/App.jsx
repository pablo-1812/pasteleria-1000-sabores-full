import { Routes, Route } from 'react-router-dom';
import Inicio from './pages/Inicio.jsx';
import Catalogo from './pages/Catalogo.jsx';
import Carrito from './pages/Carrito.jsx';
import InicioSesion from './pages/InicioSesion.jsx';
import Registro from './pages/Registro.jsx';
import Contactanos from './pages/Contactanos.jsx';
import Dashboard from './pages/admin/Dashboard.jsx';
import RutaAdmin from './components/RutaAdmin.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import NoAutorizado from './pages/NoAutorizado.jsx';
import ProductosAdmin from './pages/admin/ProductosAdmin.jsx';
import CategoriasAdmin from './pages/admin/CategoriasAdmin.jsx';
import UsuariosAdmin from './pages/admin/UsuariosAdmin.jsx';
import OrdenesAdmin from './pages/admin/OrdenesAdmin.jsx';
import MisCompras from './pages/MisCompras.jsx';
import NoEncontrada from './pages/NoEncontrada.jsx';

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Inicio />} />
      <Route path="/catalogo" element={<Catalogo />} />
      <Route path="/carrito" element={<Carrito />} />
      <Route path="/usuario/inicio-sesion" element={<InicioSesion />} />
      <Route path="/usuario/registro" element={<Registro />} />
      <Route path="/contactanos" element={<Contactanos />} />
      <Route path="/no-autorizado" element={<NoAutorizado />} />
      <Route path="/mis-compras" element={<ProtectedRoute roles={['CLIENTE', 'ADMIN']}><MisCompras /></ProtectedRoute>} />
      <Route path="/admin" element={<RutaAdmin><Dashboard /></RutaAdmin>} />
      <Route path="/admin/productos" element={<RutaAdmin roles={['ADMIN']}><ProductosAdmin /></RutaAdmin>} />
      <Route path="/admin/categorias" element={<RutaAdmin roles={['ADMIN']}><CategoriasAdmin /></RutaAdmin>} />
      <Route path="/admin/usuarios" element={<ProtectedRoute roles={['ADMIN']}><UsuariosAdmin /></ProtectedRoute>} />
      <Route path="/admin/ordenes" element={<RutaAdmin><OrdenesAdmin /></RutaAdmin>} />
      <Route path="*" element={<NoEncontrada />} />
    </Routes>
  );
}
