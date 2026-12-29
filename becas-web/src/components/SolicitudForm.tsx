import { type FormEvent, useState } from 'react'
import { ApiRequestError, crearSolicitud } from '../services/becasService'
import type { CentroEducativo } from '../types/becas'

interface SolicitudFormProps {
  centros: CentroEducativo[]
  onCreated: () => void
}

export function SolicitudForm({ centros, onCreated }: SolicitudFormProps) {
  const [dniSolicitante, setDniSolicitante] = useState('')
  const [nombreSolicitante, setNombreSolicitante] = useState('')
  const [importe, setImporte] = useState('')
  const [centroId, setCentroId] = useState<string>('')
  const [enviando, setEnviando] = useState(false)
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null)
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})

  async function handleSubmit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    setErrorGeneral(null)
    setFieldErrors({})
    setEnviando(true)

    try {
      // Enviamos los datos al backend; las reglas de negocio y @Valid se validan en Spring Boot
      await crearSolicitud({
        dniSolicitante,
        nombreSolicitante,
        importe: Number(importe),
        centroId: Number(centroId),
      })

      // Limpiamos el formulario y notificamos al padre para recargar la tabla
      setDniSolicitante('')
      setNombreSolicitante('')
      setImporte('')
      setCentroId('')
      onCreated()
    } catch (err) {
      if (err instanceof ApiRequestError) {
        setErrorGeneral(err.message)
        setFieldErrors(err.fieldErrors)
      } else {
        setErrorGeneral('No se pudo conectar con la API')
      }
    } finally {
      setEnviando(false)
    }
  }

  return (
    <section className="card">
      <h2>Nueva solicitud</h2>

      {errorGeneral && (
        <div className="alert alert-error" role="alert">
          {errorGeneral}
        </div>
      )}

      {/* noValidate delega la validación al backend para poder probar los fieldErrors (400) */}
      <form className="form-grid" onSubmit={handleSubmit} noValidate>
        <div className="form-field">
          <label htmlFor="dni">DNI del solicitante</label>
          <input
            id="dni"
            type="text"
            placeholder="12345678A"
            value={dniSolicitante}
            onChange={(e) => setDniSolicitante(e.target.value)}
          />
          {fieldErrors.dniSolicitante && (
            <span className="field-error">{fieldErrors.dniSolicitante}</span>
          )}
        </div>

        <div className="form-field">
          <label htmlFor="nombre">Nombre completo</label>
          <input
            id="nombre"
            type="text"
            placeholder="Ej. Ana García López"
            value={nombreSolicitante}
            onChange={(e) => setNombreSolicitante(e.target.value)}
          />
          {fieldErrors.nombreSolicitante && (
            <span className="field-error">{fieldErrors.nombreSolicitante}</span>
          )}
        </div>

        <div className="form-field">
          <label htmlFor="importe">Importe (€)</label>
          <input
            id="importe"
            type="number"
            step="0.01"
            placeholder="1500.00"
            value={importe}
            onChange={(e) => setImporte(e.target.value)}
          />
          {fieldErrors.importe && (
            <span className="field-error">{fieldErrors.importe}</span>
          )}
        </div>

        <div className="form-field">
          <label htmlFor="centro">Centro educativo</label>
          <select
            id="centro"
            value={centroId}
            onChange={(e) => setCentroId(e.target.value)}
          >
            <option value="">Selecciona un centro</option>
            {centros.map((centro) => (
              <option key={centro.id} value={centro.id}>
                {centro.nombre} ({centro.codigoCentro})
              </option>
            ))}
          </select>
          {fieldErrors.centroId && (
            <span className="field-error">{fieldErrors.centroId}</span>
          )}
        </div>

        <div className="form-actions">
          <button type="submit" className="btn btn-primary" disabled={enviando}>
            {enviando ? 'Registrando...' : 'Registrar solicitud'}
          </button>
        </div>
      </form>
    </section>
  )
}