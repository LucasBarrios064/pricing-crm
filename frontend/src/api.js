// Cliente de la API. Todas las llamadas al backend pasan por acá.
const BASE_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.name = 'ApiError'
    this.status = status
  }
}

async function pedir(ruta, { method = 'GET', body } = {}) {
  let respuesta
  try {
    respuesta = await fetch(`${BASE_URL}${ruta}`, {
      method,
      headers: body ? { 'Content-Type': 'application/json' } : undefined,
      body: body ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError('No se pudo conectar con el servidor. ¿Está encendido el backend?', 0)
  }

  if (!respuesta.ok) {
    let problema = null
    try {
      problema = await respuesta.json()
    } catch {
      // la respuesta no tenía cuerpo JSON
    }
    const detalle = problema?.detail ?? `Error ${respuesta.status}`
    const errores = problema?.errores ? Object.values(problema.errores).join('. ') : ''
    throw new ApiError(errores ? `${detalle}: ${errores}` : detalle, respuesta.status)
  }

  return respuesta.status === 204 ? null : respuesta.json()
}

export const api = {
  productos: {
    listar: (soloActivos = false) => pedir(`/api/productos?soloActivos=${soloActivos}`),
    crear: (datos) => pedir('/api/productos', { method: 'POST', body: datos }),
    actualizar: (id, datos) => pedir(`/api/productos/${id}`, { method: 'PUT', body: datos }),
    desactivar: (id) => pedir(`/api/productos/${id}`, { method: 'DELETE' }),
  },
  clientes: {
    listar: () => pedir('/api/clientes'),
    crear: (datos) => pedir('/api/clientes', { method: 'POST', body: datos }),
    actualizar: (id, datos) => pedir(`/api/clientes/${id}`, { method: 'PUT', body: datos }),
    eliminar: (id) => pedir(`/api/clientes/${id}`, { method: 'DELETE' }),
  },
  reglas: {
    listar: (soloActivas = false) => pedir(`/api/reglas?soloActivas=${soloActivas}`),
    crear: (datos) => pedir('/api/reglas', { method: 'POST', body: datos }),
    actualizar: (id, datos) => pedir(`/api/reglas/${id}`, { method: 'PUT', body: datos }),
    desactivar: (id) => pedir(`/api/reglas/${id}`, { method: 'DELETE' }),
  },
  cotizaciones: {
    listar: (estado = '') => pedir(`/api/cotizaciones${estado ? `?estado=${estado}` : ''}`),
    simular: (datos) => pedir('/api/cotizaciones/simular', { method: 'POST', body: datos }),
    crear: (datos) => pedir('/api/cotizaciones', { method: 'POST', body: datos }),
    aprobar: (id) => pedir(`/api/cotizaciones/${id}/aprobar`, { method: 'POST' }),
    rechazar: (id) => pedir(`/api/cotizaciones/${id}/rechazar`, { method: 'POST' }),
  },
}
