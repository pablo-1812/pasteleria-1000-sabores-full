import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

/**
 * Protege una ruta por sesión y, opcionalmente, por rol.
 *   <ProtectedRoute><MisCompras /></ProtectedRoute>                      -> cualquier usuario con sesión
 *   <ProtectedRoute roles={['ADMIN']}><UsuariosAdmin /></ProtectedRoute>  -> solo ADMIN
 * Sin sesión -> /usuario/inicio-sesion. Con sesión pero rol incorrecto -> /no-autorizado.
 */
export default function ProtectedRoute({ roles, children }) {
  const { autenticado, cargando, tieneRol } = useAuth();
  const ubicacion = useLocation();

  if (cargando) {
    return <div className="text-center p-5">Cargando…</div>;
  }
  if (!autenticado) {
    return <Navigate to="/usuario/inicio-sesion" replace state={{ desde: ubicacion }} />;
  }
  if (roles && roles.length > 0 && !tieneRol(...roles)) {
    return <Navigate to="/no-autorizado" replace />;
  }
  return children;
}
