import { afterEach, describe, expect, it, vi } from 'vitest'
import { api } from './api.js'
import { simularApi } from './test/utilidades.js'

afterEach(() => vi.unstubAllGlobals())

describe('api', () => {
  it('devuelve el JSON de una respuesta exitosa', async () => {
    simularApi({ 'GET /api/clientes': { cuerpo: [{ id: 1, nombre: 'Ana' }] } })

    await expect(api.clientes.listar()).resolves.toEqual([{ id: 1, nombre: 'Ana' }])
  })

  it('devuelve null cuando la respuesta es 204', async () => {
    simularApi({ 'DELETE /api/productos/3': { estado: 204 } })

    await expect(api.productos.desactivar(3)).resolves.toBeNull()
  })

  it('usa el detalle del servidor como mensaje de error', async () => {
    simularApi({
      'POST /api/cotizaciones/9/aprobar': {
        estado: 404,
        cuerpo: { detail: 'Cotización con id 9 no encontrado' },
      },
    })

    await expect(api.cotizaciones.aprobar(9)).rejects.toMatchObject({
      status: 404,
      message: 'Cotización con id 9 no encontrado',
    })
  })

  it('une los errores de validación de cada campo', async () => {
    simularApi({
      'POST /api/productos': {
        estado: 400,
        cuerpo: {
          detail: 'Hay datos inválidos en la solicitud',
          errores: { nombre: 'El nombre es obligatorio', sku: 'El SKU es obligatorio' },
        },
      },
    })

    await expect(api.productos.crear({})).rejects.toMatchObject({
      status: 400,
      message: 'Hay datos inválidos en la solicitud: El nombre es obligatorio. El SKU es obligatorio',
    })
  })

  it('avisa con un mensaje claro si no hay conexión con el backend', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')))

    await expect(api.clientes.listar()).rejects.toMatchObject({
      status: 0,
      message: expect.stringContaining('No se pudo conectar'),
    })
  })
})
