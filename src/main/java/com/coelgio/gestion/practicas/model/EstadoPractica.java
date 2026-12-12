package com.coelgio.gestion.practicas.model;

/**
 * Estados posibles de una práctica profesional.
 * Se guarda como texto en la base de datos (@Enumerated(EnumType.STRING)),
 * por lo que el valor que aparece en la tabla es el mismo nombre de esta lista.
 */
public enum EstadoPractica {
    PENDIENTE,
    EN_REVISION,
    EN_CURSO,
    FINALIZADA,
    RECHAZADA
}
