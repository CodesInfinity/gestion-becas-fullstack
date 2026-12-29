import type { EstadoBeca, SolicitudBeca } from '../types/becas'

interface SolicitudesTableProps {
  solicitudes: SolicitudBeca[]
  actualizandoId: number | null
  onCambiarEstado: (id: number, nuevoEstado: EstadoBeca) => void
}

// Mapa espejo de TRANSICIONES_PERMITIDAS en SolicitudBecaService.java:
// evita mostrar botones inválidos, aunque el backend siempre vuelve a validar la regla
const TRANSICIONES_PERMITIDAS: Record<EstadoBeca, EstadoBeca[]> = {
  PENDIENTE: ['SUBSANACION', 'CONCEDIDA', 'DENEGADA'],
  SUBSANACION: ['CONCEDIDA', 'DENEGADA'],
  CONCEDIDA: [],
  DENEGADA: [],
}

const ETIQUETA_ACCION: Record<EstadoBeca, string> = {
  PENDIENTE: 'Pendiente',
  SUBSANACION: 'Subsanar',
  CONCEDIDA: 'Conceder',
  DENEGADA: 'Denegar',
}

const formatoMoneda = new Intl.NumberFormat('es-ES', {
  style: 'currency',
  currency: 'EUR',
})

export function SolicitudesTable({
  solicitudes,
  actualizandoId,
  onCambiarEstado,
}: SolicitudesTableProps) {
  if (solicitudes.length === 0) {
    return (
      <p className="empty-state">
        No hay solicitudes para el filtro seleccionado.
      </p>
    )
  }

  return (
    <div className="table-wrapper">
      <table>
        <thead>
          <tr>
            <th>Expediente</th>
            <th>Solicitante</th>
            <th>Centro</th>
            <th className="text-right">Importe</th>
            <th>Estado</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {solicitudes.map((s) => {
            const acciones = TRANSICIONES_PERMITIDAS[s.estado]
            const cargandoFila = actualizandoId === s.id

            return (
              <tr key={s.id}>
                <td className="mono">{s.codigoExpediente}</td>
                <td>
                  <div className="cell-main">{s.nombreSolicitante}</div>
                  <div className="cell-sub mono">{s.dniSolicitante}</div>
                </td>
                <td>
                  <div className="cell-main">{s.nombreCentro}</div>
                  <div className="cell-sub mono">{s.codigoCentro}</div>
                </td>
                <td className="text-right mono">
                  {formatoMoneda.format(s.importe)}
                </td>
                <td>
                  <span className={`badge badge-${s.estado.toLowerCase()}`}>
                    {s.estado}
                  </span>
                </td>
                <td>
                  {acciones.length === 0 ? (
                    <span className="cell-sub">Estado final</span>
                  ) : (
                    <div className="row-actions">
                      {acciones.map((destino) => (
                        <button
                          key={destino}
                          type="button"
                          className={`btn btn-sm btn-${destino.toLowerCase()}`}
                          disabled={cargandoFila}
                          onClick={() => onCambiarEstado(s.id, destino)}
                        >
                          {ETIQUETA_ACCION[destino]}
                        </button>
                      ))}
                    </div>
                  )}
                </td>
              </tr>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}