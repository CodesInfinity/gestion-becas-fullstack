import type {
  ApiError,
  CentroEducativo,
  CrearSolicitudPayload,
  EstadoBeca,
  PageResponse,
  SolicitudBeca,
} from '../types/becas'

// Error tipado para distinguir fallos de API (400/404/409) y conservar fieldErrors
export class ApiRequestError extends Error {
  readonly status: number
  readonly fieldErrors: Record<string, string>

  constructor(apiError: ApiError) {
    super(apiError.message)
    this.status = apiError.status
    this.fieldErrors = apiError.fieldErrors ?? {}
  }
}

// Helper genérico para parsear la respuesta o lanzar ApiRequestError si el status no es 2xx
async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let errorBody: ApiError
    try {
      errorBody = (await response.json()) as ApiError
    } catch {
      // Fallback por si el servidor devuelve un cuerpo no JSON (ej. error de proxy o 502)
      errorBody = {
        status: response.status,
        error: response.statusText,
        message: 'Error inesperado al comunicar con el servidor',
        timestamp: new Date().toISOString(),
        fieldErrors: {},
      }
    }
    throw new ApiRequestError(errorBody)
  }
  return (await response.json()) as T
}

export async function obtenerCentros(): Promise<CentroEducativo[]> {
  const res = await fetch('/api/v1/centros')
  return handleResponse<CentroEducativo[]>(res)
}

export async function obtenerSolicitudes(
  page: number,
  size: number,
  estado?: EstadoBeca | ''
): Promise<PageResponse<SolicitudBeca>> {
  const params = new URLSearchParams({
    page: String(page),
    size: String(size),
  })
  // Solo añadimos el query param si hay un filtro activo
  if (estado) {
    params.set('estado', estado)
  }
  const res = await fetch(`/api/v1/solicitudes?${params.toString()}`)
  return handleResponse<PageResponse<SolicitudBeca>>(res)
}

export async function crearSolicitud(
  payload: CrearSolicitudPayload
): Promise<SolicitudBeca> {
  const res = await fetch('/api/v1/solicitudes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
  return handleResponse<SolicitudBeca>(res)
}

export async function cambiarEstadoSolicitud(
  id: number,
  estado: EstadoBeca
): Promise<SolicitudBeca> {
  const res = await fetch(`/api/v1/solicitudes/${id}/estado`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ estado }),
  })
  return handleResponse<SolicitudBeca>(res)
}