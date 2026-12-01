
export function mensajeError(error, porDefecto = 'Ocurrió un error inesperado.') {
  if (error && error.response) {
    return (error.response.data && error.response.data.message) || porDefecto;
  }
  if (error && error.request) {
    return 'No se pudo conectar con el servidor. Revisa que el servicio esté encendido.';
  }
  return porDefecto;
}
