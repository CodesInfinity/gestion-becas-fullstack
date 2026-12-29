import { useCallback, useEffect, useState } from 'react'
import { SolicitudForm } from './components/SolicitudForm'
import { SolicitudesTable } from './components/SolicitudesTable'
import {
  ApiRequestError,
  cambiarEstadoSolicitud,
  obtenerCentros,
  obtenerSolicitudes,
} from './services/becasService'
import type {
  CentroEducativo,
  EstadoBeca,
  PageResponse,
  SolicitudBeca,
} from './types/becas'
import './App.css'

const PAGE_SIZE = 5
const ESTADOS: EstadoBeca[] = ['PENDIENTE', 'SUBSANACION', 'CONCEDIDA', 'DENEGADA']

function App() {
  const [centros, setCentros] = useState<CentroEducativo[]>([])
  const [pagina, setPagina] = useState<PageResponse<SolicitudBeca> | null>(null)
  const [pageIndex, setPageIndex] = useState(0)
  const [estadoFiltro, setEstadoFiltro] = useState<EstadoBeca | ''>('')
  const [cargando, setCargando] = useState(false)
  const [actualizandoId, setActualizandoId] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)

  // Cargamos los centros una sola vez al montar el componente
  useEffect(() => {
    let cancelado = false
    obtenerCentros()
      .then((data) => {
        if (!cancelado) setCentros(data)
      })
      .catch(() => {
        if (!cancelado) setError('No se pudieron cargar los centros educativos')
      })
    return () => {
      cancelado = true
    }
  }, [])

  // Función reutilizable para recargar la página actual (filtro, paginación o tras mutaciones)
  const cargarSolicitudes = useCallback(async () => {
    setCargando(true)
    setError(null)
    try {
      const data = await obtenerSolicitudes(pageIndex, PAGE_SIZE, estadoFiltro)
      setPagina(data)
    } catch (err) {
      if (err instanceof ApiRequestError) {
        setError(err.message)
      } else {
        setError('Error al cargar las solicitudes')
      }
    } finally {
      setCargando(false)
    }
  }, [pageIndex, estadoFiltro])

  useEffect(() => {
    cargarSolicitudes()
  }, [cargarSolicitudes])

  function handleFiltroChange(nuevoEstado: EstadoBeca | '') {
    setEstadoFiltro(nuevoEstado)
    // Volvemos siempre a la primera página al cambiar el filtro
    setPageIndex(0)
  }

  async function handleCambiarEstado(id: number, nuevoEstado: EstadoBeca) {
    setActualizandoId(id)
    setError(null)
    try {
      await cambiarEstadoSolicitud(id, nuevoEstado)
      await cargarSolicitudes()
    } catch (err) {
      if (err instanceof ApiRequestError) {
        setError(err.message)
      } else {
        setError('No se pudo actualizar el estado de la solicitud')
      }
    } finally {
      setActualizandoId(null)
    }
  }

  function handleSolicitudCreada() {
    if (pageIndex === 0 && estadoFiltro === '') {
      cargarSolicitudes()
    } else {
      // Al volver a la página 0 sin filtro se dispara el useEffect automáticamente
      setEstadoFiltro('')
      setPageIndex(0)
    }
  }

  return (
    <main className="container">
      <header className="page-header">
        <h1>Gestión de Becas</h1>
        <p>Convocatoria general · Panel de tramitación de expedientes</p>
      </header>

      <SolicitudForm centros={centros} onCreated={handleSolicitudCreada} />

      <section className="card">
        <div className="toolbar">
          <h2>Solicitudes</h2>
          <div className="filter-group">
            <label htmlFor="filtro-estado">Estado</label>
            <select
              id="filtro-estado"
              value={estadoFiltro}
              onChange={(e) =>
                handleFiltroChange(e.target.value as EstadoBeca | '')
              }
            >
              <option value="">Todos</option>
              {ESTADOS.map((estado) => (
                <option key={estado} value={estado}>
                  {estado}
                </option>
              ))}
            </select>
          </div>
        </div>

        {error && (
          <div className="alert alert-error" role="alert">
            {error}
          </div>
        )}

        {cargando && !pagina ? (
          <p className="empty-state">Cargando solicitudes...</p>
        ) : pagina ? (
          <>
            <SolicitudesTable
              solicitudes={pagina.content}
              actualizandoId={actualizandoId}
              onCambiarEstado={handleCambiarEstado}
            />

            <footer className="pagination">
              <span className="cell-sub">
                Página {pagina.totalPages === 0 ? 0 : pagina.number + 1} de{' '}
                {pagina.totalPages} · {pagina.totalElements} registros
              </span>
              <div className="row-actions">
                <button
                  type="button"
                  className="btn"
                  disabled={pagina.first || cargando}
                  onClick={() => setPageIndex((p) => Math.max(0, p - 1))}
                >
                  Anterior
                </button>
                <button
                  type="button"
                  className="btn"
                  disabled={pagina.last || cargando}
                  onClick={() => setPageIndex((p) => p + 1)}
                >
                  Siguiente
                </button>
              </div>
            </footer>
          </>
        ) : null}
      </section>
    </main>
  )
}

export default App