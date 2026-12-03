import { api } from './client.js';

/** Devuelve { codigo, porcentaje } o lanza error 404 si el cupón no existe. */
export const validarCupon = codigo =>
  api.get(`/api/v1/cupones/${encodeURIComponent(codigo)}`).then(r => r.data);
