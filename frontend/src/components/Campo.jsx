export default function Campo({ etiqueta, id, ayuda, children }) {
  return (
    <div className="mb-3">
      <label htmlFor={id} className="form-label">
        {etiqueta}
      </label>
      {children}
      {ayuda && <div className="form-text">{ayuda}</div>}
    </div>
  )
}
