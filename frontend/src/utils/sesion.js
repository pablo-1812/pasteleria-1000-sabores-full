import { borrarAuth, leerAuth, tokenVencido } from '../api/tokenStorage.js';

export function obtenerSesion() {
  const auth = leerAuth();
  if (!auth || !auth.usuario || tokenVencido(auth.refreshToken)) return null;
  return auth.usuario; // { id, nombre, apellido, email, rol, ... }
}

export function cerrarSesion() {
  borrarAuth();
}

export function esAdmin() {
  const sesion = obtenerSesion();
  return sesion !== null && sesion.rol === 'ADMIN';
}
