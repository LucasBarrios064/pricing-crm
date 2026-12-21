import { Fragment, useState } from 'react'
import { api } from '../api.js'
import EstadoBadge from '../components/EstadoBadge.jsx'
import Mensaje from '../components/Mensaje.jsx'
import { dinero, fechaHora, porcentaje } from '../format.js'
import { useCarga } from '../hooks/useCarga.js'

const FILTROS = [
  ['', 'Todas'],
  ['PENDIENTE_APROBACION', 'Pendientes de aprobación'],
  ['APROBADA', 'Aprobadas'],
  ['RECHAZADA', 'Rechazadas'],
]

export default function Cotizaciones() {
  const [estado, setEstado] = useState('')
  const { datos, cargando, error, recargar } = useCarga(() => api.cotizaciones.listar(estado), estado)
  const [abierta, setAbierta] = useState(null)
  const [procesando, setProcesando] = useState(null)
  const [mensaje, setMensaje] = useState('')
  const [errorAccion, setErrorAccion] = useState('')

  async function resolver(id, accion) {
    setProcesando(id)
    setMensaje('')
    setErrorAccion('')
    try {
      await api.cotizaciones[accion](id)
      setMensaje(`Cotización #${id} ${accion === 'aprobar' ? 'aprobada' : 'rechazada'}.`)
      await recargar()
    } catch (e) {
      setErrorAccion(e.message)
    } finally {
      setProcesando(null)
    }
  }

  return (
    <>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <h1 className="h3 mb-0">Cotizaciones</h1>
        <select
          className="form-select w-auto"
          aria-label="Filtrar por estado"
          value={estado}
          onChange={(e) => setEstado(e.target.value)}
        >
          {FILTROS.map(([valor, texto]) => (
            <option key={valor} value={valor}>
              {texto}
            </option>
          ))}
        </select>
      </div>

      <Mensaje tipo="success" onCerrar={() => setMensaje('')}>
        {mensaje}
      </Mensaje>
      <Mensaje tipo="danger" onCerrar={() => setErrorAccion('')}>
        {errorAccion}
      </Mensaje>
      <Mensaje tipo="danger">{error}</Mensaje>

      {cargando && !datos && <p>Cargando…</p>}
      {datos && datos.length === 0 && <p className="text-muted">No hay cotizaciones para mostrar.</p>}

      {datos && datos.length > 0 && (
        <div className="table-responsive card shadow-sm">
          <table className="table align-middle mb-0 tabla-compacta">
            <thead>
              <tr>
                <th>#</th>
                <th>Fecha</th>
                <th>Cliente</th>
                <th className="text-end">Subtotal</th>
                <th className="text-end">Descuento</th>
                <th className="text-end">Total</th>
                <th>Estado</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {datos.map((c) => (
                <Fragment key={c.id}>
                  <tr>
                    <td>{c.id}</td>
                    <td>{fechaHora(c.fecha)}</td>
                    <td>{c.clienteNombre}</td>
                    <td className="text-end">{dinero(c.subtotal)}</td>
                    <td className="text-end">{dinero(c.descuentoTotal)}</td>
                    <td className="text-end">{dinero(c.total)}</td>
                    <td>
                      <EstadoBadge estado={c.estado} />
                    </td>
                    <td className="text-end text-nowrap">
                      <button
                        type="button"
                        className="btn btn-sm btn-outline-secondary me-1"
                        onClick={() => setAbierta(abierta === c.id ? null : c.id)}
                      >
                        {abierta === c.id ? 'Ocultar' : 'Detalle'}
                      </button>
                      {c.estado === 'PENDIENTE_APROBACION' && (
                        <>
                          <button
                            type="button"
                            className="btn btn-sm btn-success me-1"
                            disabled={procesando === c.id}
                            onClick={() => resolver(c.id, 'aprobar')}
                          >
                            Aprobar
                          </button>
                          <button
                            type="button"
                            className="btn btn-sm btn-outline-danger"
                            disabled={procesando === c.id}
                            onClick={() => resolver(c.id, 'rechazar')}
                          >
                            Rechazar
                          </button>
                        </>
                      )}
                    </td>
                  </tr>
                  {abierta === c.id && (
                    <tr>
                      <td colSpan={8} className="bg-light">
                        <table className="table table-sm mb-0">
                          <thead>
                            <tr>
                              <th>Producto</th>
                              <th className="text-end">Cant.</th>
                              <th className="text-end">Precio</th>
                              <th className="text-end">Descuento</th>
                              <th className="text-end">Total</th>
                              <th>Reglas aplicadas</th>
                            </tr>
                          </thead>
                          <tbody>
                            {c.items.map((item, i) => (
                              <tr key={`${item.productoId}-${i}`}>
                                <td>{item.productoNombre}</td>
                                <td className="text-end">{item.cantidad}</td>
                                <td className="text-end">{dinero(item.precioUnitario)}</td>
                                <td className="text-end">{dinero(item.descuento)}</td>
                                <td className="text-end">{dinero(item.total)}</td>
                                <td>
                                  {item.reglas.length === 0
                                    ? '—'
                                    : item.reglas.map((r) => `${r.nombre} ${porcentaje(r.porcentaje)}`).join(' · ')}
                                </td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </td>
                    </tr>
                  )}
                </Fragment>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}
