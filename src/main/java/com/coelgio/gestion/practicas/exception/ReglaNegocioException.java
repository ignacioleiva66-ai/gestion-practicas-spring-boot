package com.coelgio.gestion.practicas.exception;

/** Se lanza cuando una operación incumple una regla de negocio (responde HTTP 400). */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
