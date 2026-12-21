import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { simularApi } from '../test/utilidades.js'
import Cotizaciones from './Cotizaciones.jsx'

const item = {
  productoId: 1,
  productoNombre: 'Teclado mecánico',
  cantidad: 50,
  precioUnitario: 100,
  descuento: 1350,
  total: 3650,
  reglas: [{ nombre: 'Volumen 50+', porcentaje: 10 }],
}
const cotizacion = (id, estado) => ({
  id,
  clienteId: 2,
  clienteNombre: 'Distribuidora Norte',
  fecha: '2026-12-17T21:06:36',
  estado,
  subtotal: 5000,
  descuentoTotal: 1350,
  total: 3650,
  items: [item],
})

afterEach(() => vi.unstubAllGlobals())

describe('Cotizaciones', () => {
  it('lista las cotizaciones y permite aprobar una pendiente', async () => {
    const usuario = userEvent.setup()
    let estadoDeLa3 = 'PENDIENTE_APROBACION'
    const llamadas = simularApi({
      'GET /api/cotizaciones': () => ({
        cuerpo: [cotizacion(3, estadoDeLa3), cotizacion(1, 'APROBADA')],
      }),
      'POST /api/cotizaciones/3/aprobar': () => {
        estadoDeLa3 = 'APROBADA'
        return { cuerpo: cotizacion(3, 'APROBADA') }
      },
    })
    render(<Cotizaciones />)

    expect(await screen.findByText('Pendiente de aprobación')).toBeInTheDocument()
    expect(screen.getAllByRole('button', { name: 'Aprobar' })).toHaveLength(1)

    await usuario.click(screen.getByRole('button', { name: 'Aprobar' }))

    expect(await screen.findByText('Cotización #3 aprobada.')).toBeInTheDocument()
    expect(llamadas.some((l) => l.clave === 'POST /api/cotizaciones/3/aprobar')).toBe(true)
    // Después de aprobar ya no quedan pendientes
    expect(screen.queryByRole('button', { name: 'Aprobar' })).not.toBeInTheDocument()
  })

  it('muestra el detalle con las reglas aplicadas', async () => {
    const usuario = userEvent.setup()
    simularApi({ 'GET /api/cotizaciones': { cuerpo: [cotizacion(1, 'APROBADA')] } })
    render(<Cotizaciones />)

    await usuario.click(await screen.findByRole('button', { name: 'Detalle' }))

    expect(await screen.findByText('Teclado mecánico')).toBeInTheDocument()
    expect(screen.getByText('Volumen 50+ 10%')).toBeInTheDocument()
  })

  it('filtra por estado', async () => {
    const usuario = userEvent.setup()
    const llamadas = simularApi({
      'GET /api/cotizaciones': { cuerpo: [cotizacion(1, 'APROBADA')] },
      'GET /api/cotizaciones?estado=RECHAZADA': { cuerpo: [] },
    })
    render(<Cotizaciones />)

    await screen.findByText('Aprobada')
    await usuario.selectOptions(screen.getByLabelText('Filtrar por estado'), 'RECHAZADA')

    expect(await screen.findByText('No hay cotizaciones para mostrar.')).toBeInTheDocument()
    expect(llamadas.some((l) => l.clave === 'GET /api/cotizaciones?estado=RECHAZADA')).toBe(true)
  })
})
