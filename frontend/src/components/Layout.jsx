import { NavLink, Outlet } from 'react-router-dom'

const enlaces = [
  ['/', 'Cotizador'],
  ['/cotizaciones', 'Cotizaciones'],
  ['/productos', 'Productos'],
  ['/clientes', 'Clientes'],
  ['/reglas', 'Reglas'],
]

export default function Layout() {
  return (
    <>
      <nav className="navbar navbar-dark bg-dark mb-4">
        <div className="container">
          <span className="navbar-brand mb-0 h1">Pricing CRM</span>
          <ul className="navbar-nav flex-row flex-wrap gap-3 ms-auto">
            {enlaces.map(([ruta, texto]) => (
              <li className="nav-item" key={ruta}>
                <NavLink
                  to={ruta}
                  end={ruta === '/'}
                  className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
                >
                  {texto}
                </NavLink>
              </li>
            ))}
          </ul>
        </div>
      </nav>
      <main className="container pb-5">
        <Outlet />
      </main>
    </>
  )
}
