import ProtectedRoute from './ProtectedRoute.jsx';

// Panel de administración. Por defecto entran ADMIN y VENDEDOR; cada ruta puede acotar con roles={['ADMIN']}.
export default function RutaAdmin({ roles = ['ADMIN', 'VENDEDOR'], children }) {
  return <ProtectedRoute roles={roles}>{children}</ProtectedRoute>;
}
