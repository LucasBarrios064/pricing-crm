import { useState } from 'react'
import { api } from '../api.js'
import Campo from '../components/Campo.jsx'
import Mensaje from '../components/Mensaje.jsx'
import { fecha, porcentaje } from '../format.js'
import { useCarga } from '../hooks/useCarga.js'

const TIPOS_REGLA = [
  ['VOLUMEN', 'Por volumen'],
  ['TIPO_CLIENTE', 'Por tipo de cliente'],
  ['PROMOCION', 'Promoción'],
]
const TIPOS_CLIENTE = ['MINORISTA', 'MAYORISTA', 'VIP']

const VACIO = {
  nombre: '',
  tipo: 'VOLUMEN',
  porcentajeDescuento: '',
  cantidadMinima: '',
  tipoCliente: 'MAYORISTA',
  productoId: '',
  fechaInicio: '',
  fechaFin: '',
  prioridad: '1',
  acumulable: false,
  activa: true,
}

const numeroONulo = (valor) => (valor === '' ? null : Number(valor))
const textoONulo = (valor) => (valor === '' ? null : valor)

function condicion(regla) {
  if (regla.tipo === 'VOLUMEN') return `Desde ${regla.cantidadMinima} unidades`
  if (regla.tipo === 'TIPO_CLIENTE') return `Clientes ${regla.tipoCliente.toLowerCase()}`
  return `Del ${fecha(regla.fechaInicio)} al ${fecha(regla.fechaFin)}`
}

export default function Reglas() {
  const { datos, cargando, error, recargar } = useCarga(async () => {
    const [reglas, productos] = await Promise.all([api.reglas.listar(false), api.productos.listar(false)])
    return { reglas, productos }
  })
  const [form, setForm] = useState(VACIO)
  const [editandoId, setEditandoId] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const [mensaje, setMensaje] = useState('')
  const [errorForm, setErrorForm] = useState('')

  const cambiar = (campo) => (e) =>
    setForm({ ...form, [campo]: e.target.type === 'checkbox' ? e.target.checked : e.target.value })

  function editar(regla) {
    setEditandoId(regla.id)
    setForm({
      nombre: regla.nombre,
      tipo: regla.tipo,
      porcentajeDescuento: String(regla.porcentajeDescuento),
      cantidadMinima: regla.cantidadMinima ?? '',
      tipoCliente: regla.tipoCliente ?? 'MAYORISTA',
      productoId: regla.productoId ?? '',
      fechaInicio: regla.fechaInicio ?? '',
      fechaFin: regla.fechaFin ?? '',
      prioridad: String(regla.prioridad),
      acumulable: regla.acumulable,
      activa: regla.activa,
    })
    setMensaje('')
    setErrorForm('')
  }

  function cancelar() {
    setEditandoId(null)
    setForm(VACIO)
  }

  async function guardar(e) {
    e.preventDefault()
    setGuardando(true)
    setMensaje('')
    setErrorForm('')
    const cuerpo = {
      nombre: form.nombre,
      tipo: form.tipo,
      porcentajeDescuento: Number(form.porcentajeDescuento),
      cantidadMinima: form.tipo === 'VOLUMEN' ? numeroONulo(form.cantidadMinima) : null,
      tipoCliente: form.tipo === 'TIPO_CLIENTE' ? textoONulo(form.tipoCliente) : null,
      productoId: numeroONulo(form.productoId),
      fechaInicio: textoONulo(form.fechaInicio),
      fechaFin: textoONulo(form.fechaFin),
      prioridad: numeroONulo(form.prioridad) ?? 1,
      acumulable: form.acumulable,
      activa: form.activa,
    }
    try {
      if (editandoId) {
        await api.reglas.actualizar(editandoId, cuerpo)
        setMensaje('Regla actualizada. Los cambios valen para las cotizaciones nuevas.')
      } else {
        await api.reglas.crear(cuerpo)
        setMensaje('Regla creada.')
      }
      cancelar()
      await recargar()
    } catch (err) {
      setErrorForm(err.message)
    } finally {
      setGuardando(false)
    }
  }

  async function desactivar(regla) {
    if (!window.confirm(`¿Desactivar la regla "${regla.nombre}"? Las cotizaciones ya hechas conservan su historial.`)) return
    setMensaje('')
    setErrorForm('')
    try {
      await api.reglas.desactivar(regla.id)
      setMensaje('Regla desactivada.')
      await recargar()
    } catch (err) {
      setErrorForm(err.message)
    }
  }

  return (
    <>
      <h1 className="h3 mb-3">Reglas de precio</h1>
      <Mensaje tipo="success" onCerrar={() => setMensaje('')}>
        {mensaje}
      </Mensaje>
      <Mensaje tipo="danger" onCerrar={() => setErrorForm('')}>
        {errorForm}
      </Mensaje>
      <Mensaje tipo="danger">{error}</Mensaje>

      <div className="row g-4">
        <div className="col-lg-4">
          <form className="card shadow-sm" onSubmit={guardar}>
            <div className="card-body">
              <h2 className="h5">{editandoId ? 'Editar regla' : 'Nueva regla'}</h2>
              <Campo etiqueta="Nombre" id="nombre">
                <input id="nombre" className="form-control" required value={form.nombre} onChange={cambiar('nombre')} />
              </Campo>
              <Campo etiqueta="Tipo de regla" id="tipo">
                <select id="tipo" className="form-select" value={form.tipo} onChange={cambiar('tipo')}>
                  {TIPOS_REGLA.map(([valor, texto]) => (
                    <option key={valor} value={valor}>
                      {texto}
                    </option>
                  ))}
                </select>
              </Campo>
              <Campo etiqueta="Descuento (%)" id="porcentaje">
                <input
                  id="porcentaje"
                  type="number"
                  step="0.01"
                  min="0.01"
                  max="100"
                  className="form-control"
                  required
                  value={form.porcentajeDescuento}
                  onChange={cambiar('porcentajeDescuento')}
                />
              </Campo>

              {form.tipo === 'VOLUMEN' && (
                <Campo etiqueta="Cantidad mínima" id="cantidad">
                  <input
                    id="cantidad"
                    type="number"
                    min="1"
                    className="form-control"
                    required
                    value={form.cantidadMinima}
                    onChange={cambiar('cantidadMinima')}
                  />
                </Campo>
              )}
              {form.tipo === 'TIPO_CLIENTE' && (
                <Campo etiqueta="Tipo de cliente" id="tipoCliente">
                  <select id="tipoCliente" className="form-select" value={form.tipoCliente} onChange={cambiar('tipoCliente')}>
                    {TIPOS_CLIENTE.map((t) => (
                      <option key={t} value={t}>
                        {t.charAt(0) + t.slice(1).toLowerCase()}
                      </option>
                    ))}
                  </select>
                </Campo>
              )}

              <Campo etiqueta="Producto" id="producto" ayuda="Si no elegís uno, aplica a todos los productos.">
                <select id="producto" className="form-select" value={form.productoId} onChange={cambiar('productoId')}>
                  <option value="">Todos los productos</option>
                  {datos?.productos.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.nombre}
                    </option>
                  ))}
                </select>
              </Campo>

              <div className="row">
                <div className="col-6">
                  <Campo etiqueta={form.tipo === 'PROMOCION' ? 'Desde (obligatorio)' : 'Desde'} id="inicio">
                    <input
                      id="inicio"
                      type="date"
                      className="form-control"
                      required={form.tipo === 'PROMOCION'}
                      value={form.fechaInicio}
                      onChange={cambiar('fechaInicio')}
                    />
                  </Campo>
                </div>
                <div className="col-6">
                  <Campo etiqueta={form.tipo === 'PROMOCION' ? 'Hasta (obligatorio)' : 'Hasta'} id="fin">
                    <input
                      id="fin"
                      type="date"
                      className="form-control"
                      required={form.tipo === 'PROMOCION'}
                      value={form.fechaFin}
                      onChange={cambiar('fechaFin')}
                    />
                  </Campo>
                </div>
              </div>

              <Campo etiqueta="Prioridad" id="prioridad" ayuda="Entre reglas no acumulables gana la de mayor prioridad.">
                <input id="prioridad" type="number" className="form-control" value={form.prioridad} onChange={cambiar('prioridad')} />
              </Campo>

              <div className="form-check mb-2">
                <input id="acumulable" type="checkbox" className="form-check-input" checked={form.acumulable} onChange={cambiar('acumulable')} />
                <label htmlFor="acumulable" className="form-check-label">
                  Acumulable con otros descuentos
                </label>
              </div>
              <div className="form-check mb-3">
                <input id="activa" type="checkbox" className="form-check-input" checked={form.activa} onChange={cambiar('activa')} />
                <label htmlFor="activa" className="form-check-label">
                  Activa
                </label>
              </div>

              <button type="submit" className="btn btn-primary me-2" disabled={guardando}>
                {guardando ? 'Guardando…' : editandoId ? 'Guardar cambios' : 'Crear regla'}
              </button>
              {editandoId && (
                <button type="button" className="btn btn-outline-secondary" onClick={cancelar}>
                  Cancelar
                </button>
              )}
            </div>
          </form>
        </div>

        <div className="col-lg-8">
          {cargando && !datos && <p>Cargando…</p>}
          {datos && (
            <div className="table-responsive card shadow-sm">
              <table className="table align-middle mb-0 tabla-compacta">
                <thead>
                  <tr>
                    <th>Nombre</th>
                    <th className="text-end">Descuento</th>
                    <th>Condición</th>
                    <th>Producto</th>
                    <th className="text-end">Prioridad</th>
                    <th>Acumulable</th>
                    <th>Estado</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {datos.reglas.map((r) => (
                    <tr key={r.id} className={r.activa ? '' : 'text-muted'}>
                      <td>{r.nombre}</td>
                      <td className="text-end">{porcentaje(r.porcentajeDescuento)}</td>
                      <td>{condicion(r)}</td>
                      <td>{r.productoNombre ?? 'Todos'}</td>
                      <td className="text-end">{r.prioridad}</td>
                      <td>{r.acumulable ? 'Sí' : 'No'}</td>
                      <td>
                        <span className={`badge text-bg-${r.activa ? 'success' : 'secondary'}`}>
                          {r.activa ? 'Activa' : 'Inactiva'}
                        </span>
                      </td>
                      <td className="text-end text-nowrap">
                        <button type="button" className="btn btn-sm btn-outline-primary me-1" onClick={() => editar(r)}>
                          Editar
                        </button>
                        {r.activa && (
                          <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => desactivar(r)}>
                            Desactivar
                          </button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </>
  )
}
