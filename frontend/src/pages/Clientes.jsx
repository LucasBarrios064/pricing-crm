import { useState } from 'react'
import { api } from '../api.js'
import Campo from '../components/Campo.jsx'
import Mensaje from '../components/Mensaje.jsx'
import { useCarga } from '../hooks/useCarga.js'

const TIPOS = ['MINORISTA', 'MAYORISTA', 'VIP']
const VACIO = { nombre: '', email: '', tipo: 'MINORISTA' }

export default function Clientes() {
  const { datos, cargando, error, recargar } = useCarga(() => api.clientes.listar())
  const [form, setForm] = useState(VACIO)
  const [editandoId, setEditandoId] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const [mensaje, setMensaje] = useState('')
  const [errorForm, setErrorForm] = useState('')

  const cambiar = (campo) => (e) => setForm({ ...form, [campo]: e.target.value })

  function editar(cliente) {
    setEditandoId(cliente.id)
    setForm({ nombre: cliente.nombre, email: cliente.email, tipo: cliente.tipo })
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
    try {
      if (editandoId) {
        await api.clientes.actualizar(editandoId, form)
        setMensaje('Cliente actualizado.')
      } else {
        await api.clientes.crear(form)
        setMensaje('Cliente creado.')
      }
      cancelar()
      await recargar()
    } catch (err) {
      setErrorForm(err.message)
    } finally {
      setGuardando(false)
    }
  }

  async function eliminar(cliente) {
    if (!window.confirm(`¿Eliminar a "${cliente.nombre}"?`)) return
    setMensaje('')
    setErrorForm('')
    try {
      await api.clientes.eliminar(cliente.id)
      setMensaje('Cliente eliminado.')
      await recargar()
    } catch (err) {
      setErrorForm(err.message)
    }
  }

  return (
    <>
      <h1 className="h3 mb-3">Clientes</h1>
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
              <h2 className="h5">{editandoId ? 'Editar cliente' : 'Nuevo cliente'}</h2>
              <Campo etiqueta="Nombre" id="nombre">
                <input id="nombre" className="form-control" required value={form.nombre} onChange={cambiar('nombre')} />
              </Campo>
              <Campo etiqueta="Email" id="email">
                <input id="email" type="email" className="form-control" required value={form.email} onChange={cambiar('email')} />
              </Campo>
              <Campo etiqueta="Tipo de cliente" id="tipo" ayuda="Define qué descuentos por tipo de cliente le corresponden.">
                <select id="tipo" className="form-select" value={form.tipo} onChange={cambiar('tipo')}>
                  {TIPOS.map((t) => (
                    <option key={t} value={t}>
                      {t.charAt(0) + t.slice(1).toLowerCase()}
                    </option>
                  ))}
                </select>
              </Campo>
              <button type="submit" className="btn btn-primary me-2" disabled={guardando}>
                {guardando ? 'Guardando…' : editandoId ? 'Guardar cambios' : 'Crear cliente'}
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
                    <th>Email</th>
                    <th>Tipo</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {datos.map((c) => (
                    <tr key={c.id}>
                      <td>{c.nombre}</td>
                      <td>{c.email}</td>
                      <td>
                        <span className="badge text-bg-info">{c.tipo.toLowerCase()}</span>
                      </td>
                      <td className="text-end text-nowrap">
                        <button type="button" className="btn btn-sm btn-outline-primary me-1" onClick={() => editar(c)}>
                          Editar
                        </button>
                        <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => eliminar(c)}>
                          Eliminar
                        </button>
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
