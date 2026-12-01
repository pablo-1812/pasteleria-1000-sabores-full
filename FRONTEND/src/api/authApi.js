// Llamadas de autenticación (usuario-service). Contrato: /api/v1/auth/*
import { usuarioApi } from './clients.js';

/** Devuelve { accessToken, refreshToken, tokenType, expiresIn, usuario }. */
export async function loginRequest(email, password) {
  const { data } = await usuarioApi.post('/api/v1/auth/login', { email, password });
  return data;
}

/** Siempre crea un CLIENTE. Datos: { rut?, nombre, apellido, email, password }. */
export async function registerRequest(datos) {
  const { data } = await usuarioApi.post('/api/v1/auth/register', datos);
  return data;
}
