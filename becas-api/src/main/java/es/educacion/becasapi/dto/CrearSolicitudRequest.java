package es.educacion.becasapi.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CrearSolicitudRequest(
    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(
        regexp = "^[0-9]{8}[A-Za-z]$",
        message = "El DNI debe tener 8 dígitos y una letra"
    )
    String dniSolicitante,

    @NotBlank(message = "El nombre del solicitante es obligatorio")
    @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
    String nombreSolicitante,

    @NotNull(message = "El importe es obligatorio")
    @DecimalMin(value = "0.01", message = "El importe debe ser mayor que 0")
    @DecimalMax(value = "10000.00", message = "El importe máximo es 10000.00")
    BigDecimal importe,

    @NotNull(message = "El centro educativo es obligatorio")
    Long centroId
) {}