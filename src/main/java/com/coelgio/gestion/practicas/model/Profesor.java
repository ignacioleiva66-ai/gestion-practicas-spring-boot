package com.coelgio.gestion.practicas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "profesores")
public class Profesor extends Usuario {
    @NotBlank(message = "El departamento es obligatorio")
    @Size(max = 100, message = "El departamento no puede exceder los 100 caracteres")
    @Column(name = "departamento", nullable = false, length = 100)
    private String departamento;

    // Constructor vacío obligatorio para JPA
    public Profesor() {
    }

    public Profesor(String rut, String nombreCompleto, String correo, String telefono, String departamento) {
        super();
        this.setRut(rut);
        this.setNombreCompleto(nombreCompleto);
        this.setCorreo(correo);
        this.setTelefono(telefono);
        this.departamento = departamento;
    }

    // Getters y Setters
    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

}
