export const dinero = (valor) =>
  '$ ' +
  Number(valor ?? 0).toLocaleString('es-AR', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })

export const porcentaje = (valor) =>
  `${Number(valor ?? 0).toLocaleString('es-AR', { maximumFractionDigits: 2 })}%`

export const fechaHora = (iso) =>
  iso ? new Date(iso).toLocaleString('es-AR', { dateStyle: 'short', timeStyle: 'short' }) : '—'

// Las fechas sin hora (AAAA-MM-DD) se arman a mano para evitar corrimientos por zona horaria
export const fecha = (iso) => {
  if (!iso) return '—'
  const [anio, mes, dia] = iso.split('-')
  return `${dia}/${mes}/${anio}`
}

// Porcentaje real de descuento de una línea o cotización (ya considera el tope)
export const porcentajeEfectivo = (descuento, base) =>
  Number(base) > 0 ? (Number(descuento) * 100) / Number(base) : 0
