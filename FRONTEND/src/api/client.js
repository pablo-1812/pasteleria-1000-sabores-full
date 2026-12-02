
import axios from 'axios';
import { leerAuth, guardarAuth, borrarAuth } from './tokenStorage.js';

// Un solo backend Spring Boot en el puerto 8080 (usuarios, categorías, productos y boletas).
export const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export const EVENTO_LOGOUT = 'auth:logout';


let refrescando = null;


export function renovarTokens() {
  if (!refrescando) {
    const auth = leerAuth();
    if (!auth || !auth.refreshToken) {
      return Promise.reject(new Error('Sin refreshToken'));
    }
    refrescando = axios
      .post(`${API_URL}/api/v1/auth/refresh`, { refreshToken: auth.refreshToken })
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
  window.dispatchEvent(new Event(EVENTO_LOGOUT)); 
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
          return cliente(original); 
        } catch (e) {
          forzarLogout(); 
        }
      }
      return Promise.reject(error);
    }
  );
  return cliente;
}

export const api = crearCliente(API_URL);
