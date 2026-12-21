import { Link, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout.jsx'
import Clientes from './pages/Clientes.jsx'
import Cotizaciones from './pages/Cotizaciones.jsx'
import Cotizador from './pages/Cotizador.jsx'
import Productos from './pages/Productos.jsx'
import Reglas from './pages/Reglas.jsx'

function NoEncontrada() {
  return (
    <div className="text-center py-5">
      <h1 className="h3">Página no encontrada</h1>
      <Link to="/">Volver al cotizador</Link>
    </div>
  )
}

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<Cotizador />} />
        <Route path="cotizaciones" element={<Cotizaciones />} />
        <Route path="productos" element={<Productos />} />
        <Route path="clientes" element={<Clientes />} />
        <Route path="reglas" element={<Reglas />} />
        <Route path="*" element={<NoEncontrada />} />
      </Route>
    </Routes>
  )
}
