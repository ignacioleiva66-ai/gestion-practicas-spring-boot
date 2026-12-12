package com.coelgio.gestion.practicas.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Formato único de las respuestas de error de la API. */
public record ErrorRespuesta(
        LocalDateTime fecha,
        int estado,
        String mensaje,
        List<String> detalles) {
}
