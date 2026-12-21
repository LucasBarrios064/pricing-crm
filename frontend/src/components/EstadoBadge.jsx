const ESTADOS = {
  BORRADOR: ['secondary', 'Borrador'],
  PENDIENTE_APROBACION: ['warning', 'Pendiente de aprobación'],
  APROBADA: ['success', 'Aprobada'],
  RECHAZADA: ['danger', 'Rechazada'],
}

export default function EstadoBadge({ estado }) {
  const [color, texto] = ESTADOS[estado] ?? ['secondary', estado]
  return <span className={`badge text-bg-${color}`}>{texto}</span>
}
