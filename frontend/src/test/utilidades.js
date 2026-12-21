import { vi } from 'vitest'

// Reemplaza fetch por una versión falsa que responde según "MÉTODO /ruta".
// Devuelve la lista de llamadas hechas, para poder comprobarlas en los tests.
export function simularApi(rutas) {
  const llamadas = []
  vi.stubGlobal(
    'fetch',
    vi.fn(async (url, opciones = {}) => {
      const { pathname, search } = new URL(url)
      const clave = `${opciones.method ?? 'GET'} ${pathname}${search}`
      llamadas.push({ clave, cuerpo: opciones.body ? JSON.parse(opciones.body) : null })

      const ruta = rutas[clave]
      if (!ruta) throw new Error(`Ruta sin simular: ${clave}`)
      const { estado = 200, cuerpo = null } = typeof ruta === 'function' ? ruta(opciones) : ruta
      return { ok: estado < 400, status: estado, json: async () => cuerpo }
    }),
  )
  return llamadas
}
