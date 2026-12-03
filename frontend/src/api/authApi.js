// Llamadas de autenticación (backend 8080). Contrato: /api/v1/auth/*
import { api } from './client.js';

/** Devuelve { accessToken, refreshToken, tokenType, expiraEnMinutos, usuario }. */
export async function loginRequest(email, password) {
  const { data } = await api.post('/api/v1/auth/login', { email, password });
  return data;
}

/** Siempre crea un CLIENTE. Datos: { rut?, nombre, apellido, email, password }. */
export async function registerRequest(datos) {
  const { data } = await api.post('/api/v1/auth/register', datos);
  return data;
}
