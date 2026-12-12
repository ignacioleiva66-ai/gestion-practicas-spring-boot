package com.coelgio.gestion.practicas.dto;

import java.time.LocalDateTime;

import com.coelgio.gestion.practicas.model.EstadoPractica;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Datos que se envían para crear o actualizar una práctica.
 * Las relaciones se indican solo con el id (por ejemplo "empresaId": 1); el
 * servicio comprueba que existan. El estudiante no va aquí: viene en la ruta.
 */
public record PracticaRequest(

        @NotNull(message = "La fecha de inicio de la práctica es obligatoria") LocalDateTime fechaInicio,

        @NotNull(message = "La fecha de término de la práctica es obligatoria") LocalDateTime fechaTermino,

        @NotBlank(message = "La descripción de actividades es obligatoria") @Size(min = 10, max = 2000, message = "La descripción de actividades debe tener entre 10 y 2000 caracteres") String descripcionActividades,

        // Opcional: si no se envía, una práctica nueva queda PENDIENTE
        EstadoPractica estado,

        @NotNull(message = "El id del profesor supervisor es obligatorio") Long supervisorId,

        @NotNull(message = "El id de la empresa es obligatorio") Long empresaId,

        @NotNull(message = "El id del jefe directo es obligatorio") Long jefeDirectoId) {

    @JsonIgnore
    @AssertTrue(message = "La fecha de término debe ser posterior a la fecha de inicio")
    public boolean isRangoFechasValida() {
        if (fechaInicio == null || fechaTermino == null) {
            return true; // si falta alguna, ya la reporta @NotNull
        }
        return fechaTermino.isAfter(fechaInicio);
    }
}
