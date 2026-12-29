package es.educacion.becasapi.dto;

import es.educacion.becasapi.model.CentroEducativo;

public record CentroEducativoResponse(
    Long id,
    String codigoCentro,
    String nombre,
    String comunidadAutonoma
) {
    public static CentroEducativoResponse from(CentroEducativo c) {
        return new CentroEducativoResponse(
            c.getId(),
            c.getCodigoCentro(),
            c.getNombre(),
            c.getComunidadAutonoma()
        );
    }
}