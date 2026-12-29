// Unión literal alineada con el enum EstadoBeca de Java
export type EstadoBeca = 'PENDIENTE' | 'SUBSANACION' | 'CONCEDIDA' | 'DENEGADA'

// Espejo de CentroEducativoResponse.java
export interface CentroEducativo {
  id: number
  codigoCentro: string
  nombre: string
  comunidadAutonoma: string
}

// Espejo de SolicitudBecaResponse.java
export interface SolicitudBeca {
  id: number
  codigoExpediente: string
  dniSolicitante: string
  nombreSolicitante: string
  importe: number
  estado: EstadoBeca
  fechaRegistro: string
  centroId: number
  codigoCentro: string
  nombreCentro: string
}

// Espejo de CrearSolicitudRequest.java
export interface CrearSolicitudPayload {
  dniSolicitante: string
  nombreSolicitante: string
  importe: number
  centroId: number
}

// Estructura genérica equivalente a Page<T> de Spring Data
export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
  first: boolean
  last: boolean
}

// Espejo de ApiError.java devuelto por GlobalExceptionHandler
export interface ApiError {
  status: number
  error: string
  message: string
  timestamp: string
  fieldErrors: Record<string, string>
}