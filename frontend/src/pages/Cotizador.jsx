import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import EstadoBadge from '../components/EstadoBadge.jsx'
import Mensaje from '../components/Mensaje.jsx'
import { dinero, porcentaje, porcentajeEfectivo } from '../format.js'
import { useCarga } from '../hooks/useCarga.js'

let contador = 0
const nuevaLinea = () => ({ clave: ++contador, productoId: '', cantidad: '1' })

export default function Cotizador() {
  const { datos, cargando, error } = useCarga(async () => {
    const [clientes, productos] = await Promise.all([api.clientes.listar(), api.productos.listar(true)])
    return { clientes, productos }
  })

  const [clienteId, setClienteId] = useState('')
  const [lineas, setLineas] = useState(() => [nuevaLinea()])
  const [calculo, setCalculo] = useState({ firma: '', resultado: null, error: '' })
  const [guardando, setGuardando] = useState(false)
  const [errorGuardar, setErrorGuardar] = useState('')
  const [creada, setCreada] = useState(null)

  // Solo se cotizan las líneas completas y con cantidad válida
  const items = lineas
    .filter((l) => l.productoId !== '' && Number(l.cantidad) >= 1)
    .map((l) => ({ productoId: Number(l.productoId), cantidad: Number(l.cantidad) }))
  const hayDatos = clienteId !== '' && items.length > 0
  const firma = JSON.stringify({ clienteId, items })

  // Lo que se muestra se deriva del último cálculo recibido y de lo que hay en el formulario
  const calculando = hayDatos && calculo.firma !== firma
  const resultado = hayDatos ? calculo.resultado : null
  const errorCalculo = hayDatos && calculo.firma === firma ? calculo.error : ''

  // Cada vez que cambia el cliente o las líneas se recalcula el precio, con una pequeña espera
  useEffect(() => {
    if (!hayDatos) return undefined
    let cancelado = false
    const temporizador = setTimeout(async () => {
      try {
        const respuesta = await api.cotizaciones.simular({ clienteId: Number(clienteId), items })
        if (!cancelado) setCalculo({ firma, resultado: respuesta, error: '' })
      } catch (e) {
        if (!cancelado) setCalculo({ firma, resultado: null, error: e.message })
      }
    }, 300)
    return () => {
      cancelado = true
      clearTimeout(temporizador)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [firma])

  const cambiarLinea = (clave, campo, valor) =>
    setLineas((actuales) => actuales.map((l) => (l.clave === clave ? { ...l, [campo]: valor } : l)))
  const agregarLinea = () => setLineas((actuales) => [...actuales, nuevaLinea()])
  const quitarLinea = (clave) => setLineas((actuales) => actuales.filter((l) => l.clave !== clave))

  async function guardar() {
    setGuardando(true)
    setErrorGuardar('')
    try {
      const cotizacion = await api.cotizaciones.crear({ clienteId: Number(clienteId), items })
      setCreada(cotizacion)
      setLineas([nuevaLinea()])
      setCalculo({ firma: '', resultado: null, error: '' })
    } catch (e) {
      setErrorGuardar(e.message)
    } finally {
      setGuardando(false)
    }
  }

  if (cargando) return <p>Cargando…</p>
  if (error) return <Mensaje tipo="danger">{error}</Mensaje>

  return (
    <>
      <h1 className="h3 mb-3">Cotizador</h1>

      {creada && (
        <Mensaje tipo="success" onCerrar={() => setCreada(null)}>
          Cotización #{creada.id} guardada: <EstadoBadge estado={creada.estado} /> —{' '}
          <Link to="/cotizaciones">ver cotizaciones</Link>
        </Mensaje>
      )}

      <div className="row g-4">
        <div className="col-lg-5">
          <div className="card shadow-sm">
            <div className="card-body">
              <div className="mb-3">
                <label htmlFor="cliente" className="form-label">
                  Cliente
                </label>
                <select
                  id="cliente"
                  className="form-select"
                  value={clienteId}
                  onChange={(e) => setClienteId(e.target.value)}
                >
                  <option value="">Elegí un cliente…</option>
                  {datos.clientes.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.nombre} ({c.tipo.toLowerCase()})
                    </option>
                  ))}
                </select>
              </div>

              <h2 className="h6">Productos</h2>
              {lineas.map((linea, indice) => (
                <div className="row g-2 mb-2 align-items-center" key={linea.clave}>
                  <div className="col-7">
                    <select
                      className="form-select"
                      aria-label={`Producto ${indice + 1}`}
                      value={linea.productoId}
                      onChange={(e) => cambiarLinea(linea.clave, 'productoId', e.target.value)}
                    >
                      <option value="">Elegí un producto…</option>
                      {datos.productos.map((p) => (
                        <option key={p.id} value={p.id}>
                          {p.nombre} — {dinero(p.precioBase)}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div className="col-3">
                    <input
                      type="number"
                      min="1"
                      className="form-control"
                      aria-label={`Cantidad ${indice + 1}`}
                      value={linea.cantidad}
                      onChange={(e) => cambiarLinea(linea.clave, 'cantidad', e.target.value)}
                    />
                  </div>
                  <div className="col-2">
                    <button
                      type="button"
                      className="btn btn-outline-secondary w-100"
                      aria-label={`Quitar producto ${indice + 1}`}
                      disabled={lineas.length === 1}
                      onClick={() => quitarLinea(linea.clave)}
                    >
                      ×
                    </button>
                  </div>
                </div>
              ))}
              <button type="button" className="btn btn-outline-primary btn-sm mt-2" onClick={agregarLinea}>
                + Agregar producto
              </button>
            </div>
          </div>
        </div>

        <div className="col-lg-7">
          <div className="card shadow-sm">
            <div className="card-body">
              <h2 className="h5">Resumen</h2>
              {errorCalculo && <Mensaje tipo="danger">{errorCalculo}</Mensaje>}
              {!resultado && !errorCalculo && (
                <p className="text-muted mb-0">
                  {calculando
                    ? 'Calculando…'
                    : 'Elegí un cliente y al menos un producto para ver el precio con sus descuentos.'}
                </p>
              )}

              {resultado && (
                <div className={calculando ? 'opacity-50' : ''}>
                  <div className="table-responsive">
                    <table className="table table-sm align-middle tabla-compacta">
                      <thead>
                        <tr>
                          <th>Producto</th>
                          <th className="text-end">Cant.</th>
                          <th className="text-end">Precio</th>
                          <th className="text-end">Descuento</th>
                          <th className="text-end">Total</th>
                        </tr>
                      </thead>
                      <tbody>
                        {resultado.items.map((item, i) => (
                          <tr key={`${item.productoId}-${i}`}>
                            <td>
                              {item.productoNombre}
                              <div className="d-flex flex-wrap gap-1 mt-1">
                                {item.reglas.map((r) => (
                                  <span key={r.nombre} className="badge text-bg-light border">
                                    {r.nombre} {porcentaje(r.porcentaje)}
                                  </span>
                                ))}
                              </div>
                            </td>
                            <td className="text-end">{item.cantidad}</td>
                            <td className="text-end">{dinero(item.precioUnitario)}</td>
                            <td className="text-end">
                              {dinero(item.descuento)}
                              <div className="small text-muted">
                                {porcentaje(porcentajeEfectivo(item.descuento, item.precioUnitario * item.cantidad))}
                              </div>
                            </td>
                            <td className="text-end">{dinero(item.total)}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>

                  <dl className="row mb-3">
                    <dt className="col-6">Subtotal</dt>
                    <dd className="col-6 text-end">{dinero(resultado.subtotal)}</dd>
                    <dt className="col-6">
                      Descuentos ({porcentaje(porcentajeEfectivo(resultado.descuentoTotal, resultado.subtotal))})
                    </dt>
                    <dd className="col-6 text-end">- {dinero(resultado.descuentoTotal)}</dd>
                    <dt className="col-6 fs-5">Total</dt>
                    <dd className="col-6 text-end fs-5 fw-bold">{dinero(resultado.total)}</dd>
                  </dl>

                  <p className="mb-3">
                    Estado al guardar: <EstadoBadge estado={resultado.estado} />{' '}
                    <span className="text-muted small">
                      {resultado.estado === 'PENDIENTE_APROBACION'
                        ? 'Por el nivel de descuento, necesita aprobación.'
                        : 'Se aprueba automáticamente.'}
                    </span>
                  </p>

                  {errorGuardar && <Mensaje tipo="danger">{errorGuardar}</Mensaje>}
                  <button
                    type="button"
                    className="btn btn-primary"
                    disabled={guardando || calculando}
                    onClick={guardar}
                  >
                    {guardando ? 'Guardando…' : 'Guardar cotización'}
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </>
  )
}
