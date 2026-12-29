package es.educacion.becasapi.dto;

import es.educacion.becasapi.model.EstadoBeca;
import es.educacion.becasapi.model.SolicitudBeca;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SolicitudBecaResponse(
    Long id,
    String codigoExpediente,
    String dniSolicitante,
    String nombreSolicitante,
    BigDecimal importe,
    EstadoBeca estado,
    LocalDateTime fechaRegistro,
    Long centroId,
    String codigoCentro,
    String nombreCentro
) {
    public static SolicitudBecaResponse from(SolicitudBeca s) {
        return new SolicitudBecaResponse(
            s.getId(),
            s.getCodigoExpediente(),
            s.getDniSolicitante(),
            s.getNombreSolicitante(),
            s.getImporte(),
            s.getEstado(),
            s.getFechaRegistro(),
            s.getCentroEducativo().getId(),
            s.getCentroEducativo().getCodigoCentro(),
            s.getCentroEducativo().getNombre()
        );
    }
}