/** $45.000 */
export const formatoPrecio = n => `$${Number(n || 0).toLocaleString('es-CL')}`;

/** $45.000 CLP */
export const formatearCLP = n => `${formatoPrecio(n)} CLP`;

/** 02-12-2026 */
export const formatoFecha = f => (f ? new Date(f).toLocaleDateString('es-CL') : '-');
