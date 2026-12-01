// Clientes axios de cada microservicio. B y C importan el que necesiten:
//   import { productoApi } from '../api/clients.js';
// Todos agregan solo el header Authorization y, ante un 401, intentan renovar el token UNA vez.
import axios from 'axios';
import { leerAuth, guardarAuth, borrarAuth } from './tokenStorage.js';

export const URLS = {
  usuario: import.meta.env.VITE_USUARIO_API_URL || 'http://localhost:8081',
  categoria: import.meta.env.VITE_CATEGORIA_API_URL || 'http://localhost:8082',
  producto: import.meta.env.VITE_PRODUCTO_API_URL || 'http://localhost:8083',
  boleta: import.meta.env.VITE_BOLETA_API_URL || 'http://localhost:8084'
};

export const EVENTO_LOGOUT = 'auth:logout';

// Si varias peticiones fallan a la vez con 401, solo se hace UN refresh y todas esperan el mismo resultado.
let refrescando = null;

/** Pide tokens nuevos con el refreshToken guardado. Usa axios "pelado" para no entrar en los interceptores. */
export function renovarTokens() {
  if (!refrescando) {
    const auth = leerAuth();
    if (!auth || !auth.refreshToken) {
      return Promise.reject(new Error('Sin refreshToken'));
    }
    refrescando = axios
      .post(`${URLS.usuario}/api/v1/auth/refresh`, { refreshToken: auth.refreshToken })
      .then(res => {
        const nueva = {
          accessToken: res.data.accessToken,
          refreshToken: res.data.refreshToken,
          usuario: res.data.usuario
        };
        guardarAuth(nueva);
        return nueva;
      })
      .finally(() => {
        refrescando = null;
      });
  }
  return refrescando;
}

function forzarLogout() {
  borrarAuth();
  window.dispatchEvent(new Event(EVENTO_LOGOUT)); // AuthContext lo escucha y redirige al login
}

function crearCliente(baseURL) {
  const cliente = axios.create({ baseURL, headers: { 'Content-Type': 'application/json' } });

  cliente.interceptors.request.use(config => {
    const auth = leerAuth();
    if (auth && auth.accessToken) {
      config.headers.Authorization = `Bearer ${auth.accessToken}`;
    }
    return config;
  });

  cliente.interceptors.response.use(
    respuesta => respuesta,
    async error => {
      const original = error.config;
      const esAuth = original && original.url && original.url.includes('/api/v1/auth/');
      const huboSesion = !!leerAuth();

      if (error.response && error.response.status === 401 && original && !original._reintento && !esAuth && huboSesion) {
        original._reintento = true;
        try {
          const nueva = await renovarTokens();
          original.headers.Authorization = `Bearer ${nueva.accessToken}`;
          return cliente(original); // repite la petición original con el token nuevo
        } catch (e) {
          forzarLogout(); // el refreshToken también venció o fue rechazado
        }
      }
      return Promise.reject(error);
    }
  );
  return cliente;
}

export const usuarioApi = crearCliente(URLS.usuario);
export const categoriaApi = crearCliente(URLS.categoria);
export const productoApi = crearCliente(URLS.producto);
export const boletaApi = crearCliente(URLS.boleta);
