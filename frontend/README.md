# Pricing CRM — Frontend

Interfaz en React (Vite) para el backend de Pricing CRM: cotizador con precios en vivo, bandeja de
aprobaciones y administración de productos, clientes y reglas de precio.

## Requisitos

- Node.js 20 o superior
- El backend corriendo en `http://localhost:8080`

## Cómo ejecutarlo

```bash
npm install
npm run dev
```

Se abre en `http://localhost:5173`.

Si el backend está en otra dirección, copiá `.env.example` a `.env` y cambiá `VITE_API_URL`.

## Scripts

| Comando | Qué hace |
|---|---|
| `npm run dev` | servidor de desarrollo |
| `npm test` | ejecuta los tests (Vitest + Testing Library) |
| `npm run lint` | revisa el código |
| `npm run build` | genera la versión de producción en `dist/` |

## Pantallas

- **Cotizador**: elegís cliente y productos y ves el precio con descuentos al instante (sin guardar nada).
- **Cotizaciones**: listado con filtro por estado, detalle de reglas aplicadas y aprobación o rechazo.
- **Productos, Clientes y Reglas**: alta, edición y baja.

## Estructura

```
src/
  api.js          llamadas al backend y manejo de errores
  format.js       formato de dinero, porcentajes y fechas
  hooks/          useCarga: carga de datos con estado de carga y error
  components/     Layout, Campo, Mensaje, EstadoBadge
  pages/          una página por pantalla (y sus tests)
```

## Publicación

El proyecto incluye `vercel.json` y `public/_redirects` para que las rutas funcionen al
recargar la página en Vercel y en Netlify. En el hosting, definí la variable `VITE_API_URL`
con la dirección pública del backend.
