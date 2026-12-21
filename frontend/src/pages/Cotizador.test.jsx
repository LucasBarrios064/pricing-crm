import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { simularApi } from '../test/utilidades.js'
import Cotizador from './Cotizador.jsx'

const clientes = [
  { id: 1, nombre: 'Juan Pérez', email: 'juan@ejemplo.com', tipo: 'MINORISTA' },
  { id: 2, nombre: 'Distribuidora Norte', email: 'ventas@norte.com', tipo: 'MAYORISTA' },
]
const productos = [
  { id: 1, nombre: 'Teclado mecánico', sku: 'TEC-001', precioBase: 100, activo: true },
  { id: 2, nombre: 'Mouse inalámbrico', sku: 'MOU-001', precioBase: 40, activo: true },
]
const calculo = {
  id: null,
  clienteId: 2,
  clienteNombre: 'Distribuidora Norte',
  fecha: null,
  estado: 'PENDIENTE_APROBACION',
  subtotal: 5000,
  descuentoTotal: 1350,
  total: 3650,
  items: [
    {
      productoId: 1,
      productoNombre: 'Teclado mecánico',
      cantidad: 50,
      precioUnitario: 100,
      descuento: 1350,
      total: 3650,
      reglas: [
        { nombre: 'Volumen 50+', porcentaje: 10 },
        { nombre: 'Cliente mayorista', porcentaje: 5 },
        { nombre: 'Promo de fin de año', porcentaje: 12 },
      ],
    },
  ],
}

const rutasBase = {
  'GET /api/clientes': { cuerpo: clientes },
  'GET /api/productos?soloActivos=true': { cuerpo: productos },
}

afterEach(() => vi.unstubAllGlobals())

const mostrar = () =>
  render(
    <MemoryRouter>
      <Cotizador />
    </MemoryRouter>,
  )

describe('Cotizador', () => {
  it('no calcula nada hasta que hay cliente y producto', async () => {
    const llamadas = simularApi(rutasBase)
    mostrar()

    expect(await screen.findByText(/Elegí un cliente y al menos un producto/)).toBeInTheDocument()
    expect(llamadas.some((l) => l.clave.includes('simular'))).toBe(false)
  })

  it('calcula el precio al elegir cliente y producto, y guarda la cotización', async () => {
    const usuario = userEvent.setup()
    const llamadas = simularApi({
      ...rutasBase,
      'POST /api/cotizaciones/simular': { cuerpo: calculo },
      'POST /api/cotizaciones': { estado: 201, cuerpo: { ...calculo, id: 7 } },
    })
    mostrar()

    await usuario.selectOptions(await screen.findByLabelText('Cliente'), '2')
    await usuario.selectOptions(screen.getByLabelText('Producto 1'), '1')
    await usuario.clear(screen.getByLabelText('Cantidad 1'))
    await usuario.type(screen.getByLabelText('Cantidad 1'), '50')

    // Muestra el resultado calculado por el backend
    expect(await screen.findByText('Pendiente de aprobación')).toBeInTheDocument()
    expect((await screen.findAllByText(/3\.650,00/)).length).toBeGreaterThan(0)
    expect(screen.getByText(/Volumen 50\+ 10%/)).toBeInTheDocument()
    expect(screen.getByText(/Promo de fin de año 12%/)).toBeInTheDocument()

    // La simulación se pidió con los datos del formulario
    const simulaciones = llamadas.filter((l) => l.clave === 'POST /api/cotizaciones/simular')
    expect(simulaciones.at(-1).cuerpo).toEqual({
      clienteId: 2,
      items: [{ productoId: 1, cantidad: 50 }],
    })

    // Guardar
    await usuario.click(screen.getByRole('button', { name: 'Guardar cotización' }))
    expect(await screen.findByText(/Cotización #7 guardada/)).toBeInTheDocument()
    expect(llamadas.filter((l) => l.clave === 'POST /api/cotizaciones')).toHaveLength(1)
  })

  it('muestra el mensaje de error del backend si no se puede calcular', async () => {
    const usuario = userEvent.setup()
    simularApi({
      ...rutasBase,
      'POST /api/cotizaciones/simular': { estado: 404, cuerpo: { detail: 'Cliente con id 1 no encontrado' } },
    })
    mostrar()

    await usuario.selectOptions(await screen.findByLabelText('Cliente'), '1')
    await usuario.selectOptions(screen.getByLabelText('Producto 1'), '2')

    expect(await screen.findByText('Cliente con id 1 no encontrado')).toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Guardar cotización' })).not.toBeInTheDocument()
  })
})
