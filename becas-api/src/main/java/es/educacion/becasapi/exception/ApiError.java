package es.educacion.becasapi.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiError(
    int status,
    String error,
    String message,
    LocalDateTime timestamp,
    Map<String, String> fieldErrors
) {}