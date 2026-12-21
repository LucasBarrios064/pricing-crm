import { useState } from 'react'
import { api } from '../api.js'
import Campo from '../components/Campo.jsx'
import Mensaje from '../components/Mensaje.jsx'
import { dinero } from '../format.js'
import { useCarga } from '../hooks/useCarga.js'

const VACIO = { nombre: '', sku: '', precioBase: '', activo: true }

export default function Productos() {
  const { datos, cargando, error, recargar } = useCarga(() => api.productos.listar(false))
  const [form, setForm] = useState(VACIO)
  const [editandoId, setEditandoId] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const [mensaje, setMensaje] = useState('')
  const [errorForm, setErrorForm] = useState('')

  const cambiar = (campo) => (e) =>
    setForm({ ...form, [campo]: e.target.type === 'checkbox' ? e.target.checked : e.target.value })

  function editar(producto) {
    setEditandoId(producto.id)
    setForm({
      nombre: producto.nombre,
      sku: producto.sku,
      precioBase: String(producto.precioBase),
      activo: producto.activo,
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
      sku: form.sku,
      precioBase: Number(form.precioBase),
      activo: form.activo,
    }
    try {
      if (editandoId) {
        await api.productos.actualizar(editandoId, cuerpo)
        setMensaje('Producto actualizado.')
      } else {
        await api.productos.crear(cuerpo)
        setMensaje('Producto creado.')
      }
      cancelar()
      await recargar()
    } catch (err) {
      setErrorForm(err.message)
    } finally {
      setGuardando(false)
    }
  }

  async function desactivar(producto) {
    if (!window.confirm(`¿Desactivar "${producto.nombre}"? Seguirá en las cotizaciones ya hechas.`)) return
    setMensaje('')
    setErrorForm('')
    try {
      await api.productos.desactivar(producto.id)
      setMensaje('Producto desactivado.')
      await recargar()
    } catch (err) {
      setErrorForm(err.message)
    }
  }

  return (
    <>
      <h1 className="h3 mb-3">Productos</h1>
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
              <h2 className="h5">{editandoId ? 'Editar producto' : 'Nuevo producto'}</h2>
              <Campo etiqueta="Nombre" id="nombre">
                <input id="nombre" className="form-control" required value={form.nombre} onChange={cambiar('nombre')} />
              </Campo>
              <Campo etiqueta="SKU" id="sku" ayuda="Código único del producto.">
                <input id="sku" className="form-control" required maxLength={50} value={form.sku} onChange={cambiar('sku')} />
              </Campo>
              <Campo etiqueta="Precio base" id="precio">
                <input
                  id="precio"
                  type="number"
                  step="0.01"
                  min="0.01"
                  className="form-control"
                  required
                  value={form.precioBase}
                  onChange={cambiar('precioBase')}
                />
              </Campo>
              <div className="form-check mb-3">
                <input id="activo" type="checkbox" className="form-check-input" checked={form.activo} onChange={cambiar('activo')} />
                <label htmlFor="activo" className="form-check-label">
                  Activo
                </label>
              </div>
              <button type="submit" className="btn btn-primary me-2" disabled={guardando}>
                {guardando ? 'Guardando…' : editandoId ? 'Guardar cambios' : 'Crear producto'}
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
                    <th>SKU</th>
                    <th className="text-end">Precio base</th>
                    <th>Estado</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {datos.map((p) => (
                    <tr key={p.id}>
                      <td>{p.nombre}</td>
                      <td>{p.sku}</td>
                      <td className="text-end">{dinero(p.precioBase)}</td>
                      <td>
                        <span className={`badge text-bg-${p.activo ? 'success' : 'secondary'}`}>
                          {p.activo ? 'Activo' : 'Inactivo'}
                        </span>
                      </td>
                      <td className="text-end text-nowrap">
                        <button type="button" className="btn btn-sm btn-outline-primary me-1" onClick={() => editar(p)}>
                          Editar
                        </button>
                        {p.activo && (
                          <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => desactivar(p)}>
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
