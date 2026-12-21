import { useCallback, useEffect, useState } from 'react'

// Carga datos al montar el componente y cada vez que cambia `clave`
// (por ejemplo, un filtro seleccionado) o se llama a `recargar()`.
// Mientras recarga conserva los datos anteriores en pantalla.
export function useCarga(cargar, clave = '') {
  const [version, setVersion] = useState(0)
  const [estado, setEstado] = useState({ id: null, datos: null, error: '' })
  const id = `${clave}|${version}`

  useEffect(() => {
    let cancelado = false
    cargar()
      .then((datos) => {
        if (!cancelado) setEstado({ id, datos, error: '' })
      })
      .catch((e) => {
        if (!cancelado) setEstado((previo) => ({ id, datos: previo.datos, error: e.message }))
      })
    return () => {
      cancelado = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id])

  const recargar = useCallback(() => setVersion((v) => v + 1), [])

  return {
    datos: estado.datos,
    cargando: estado.id !== id,
    error: estado.id === id ? estado.error : '',
    recargar,
  }
}
