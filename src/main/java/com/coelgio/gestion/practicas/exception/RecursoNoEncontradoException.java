package com.coelgio.gestion.practicas.exception;

/** Se lanza cuando un registro buscado por id no existe (responde HTTP 404). */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
