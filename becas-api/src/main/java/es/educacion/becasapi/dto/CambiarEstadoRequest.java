package es.educacion.becasapi.dto;

import es.educacion.becasapi.model.EstadoBeca;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoRequest(
    @NotNull(message = "El nuevo estado es obligatorio")
    EstadoBeca estado
) {}