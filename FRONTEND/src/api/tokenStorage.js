// Guarda y lee la sesión (tokens + datos del usuario) en localStorage.
// Es el ÚNICO archivo que toca localStorage para la sesión.
const CLAVE = 'ms_auth';

export function leerAuth() {
  try {
    return JSON.parse(localStorage.getItem(CLAVE)) || null;
  } catch (e) {
    return null;
  }
}

export function guardarAuth(auth) {
  localStorage.setItem(CLAVE, JSON.stringify(auth));
}

export function borrarAuth() {
  localStorage.removeItem(CLAVE);
}

/** Lee el contenido (payload) de un JWT sin verificar la firma: solo sirve para ver "exp". */
export function decodificarJwt(token) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(json);
  } catch (e) {
    return null;
  }
}

/** true si el token ya venció (o está a menos de `margenSegundos` de vencer, o es ilegible). */
export function tokenVencido(token, margenSegundos = 0) {
  const payload = token ? decodificarJwt(token) : null;
  if (!payload || !payload.exp) return true;
  return payload.exp * 1000 <= Date.now() + margenSegundos * 1000;
}
