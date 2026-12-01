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


export function tokenVencido(token, margenSegundos = 0) {
  const payload = token ? decodificarJwt(token) : null;
  if (!payload || !payload.exp) return true;
  return payload.exp * 1000 <= Date.now() + margenSegundos * 1000;
}
