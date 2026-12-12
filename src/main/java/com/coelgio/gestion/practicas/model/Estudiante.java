package com.coelgio.gestion.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "estudiantes")
public class Estudiante extends Usuario {
    @NotBlank(message = "La carrera es obligatoria")
    @Size(max = 100, message = "La carrera no puede exceder los 100 caracteres")
    @Column(name = "carrera", nullable = false, length = 100)
    private String carrera;

    // Constructor vacío obligatorio para JPA
    public Estudiante() {
        super();
    }

    public Estudiante(String rut, String nombreCompleto, String correo, String telefono, String carrera) {
        super();
        this.setRut(rut);
        this.setNombreCompleto(nombreCompleto);
        this.setCorreo(correo);
        this.setTelefono(telefono);
        this.carrera = carrera;
    }

    // Getters y Setters
    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

}
