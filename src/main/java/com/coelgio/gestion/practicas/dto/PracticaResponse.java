package com.coelgio.gestion.practicas.dto;

import java.time.LocalDateTime;

import com.coelgio.gestion.practicas.model.EstadoPractica;
import com.coelgio.gestion.practicas.model.Practica;

/**
 * Respuesta de la API. Se devuelve este objeto en vez de la entidad JPA para
 * no exponer datos innecesarios (por ejemplo el RUT del profesor) ni depender
 * de relaciones LAZY al convertir a JSON.
 */
public record PracticaResponse(
        Long id,
        LocalDateTime fechaInicio,
        LocalDateTime fechaTermino,
        String descripcionActividades,
        EstadoPractica estado,
        EstudianteResumen estudiante,
        SupervisorResumen supervisor,
        EmpresaResumen empresa,
        JefeDirectoResumen jefeDirecto,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaModificacion,
        String creadoPor,
        String modificadoPor) {

    public record EstudianteResumen(Long id, String nombreCompleto, String carrera) {
    }

    public record SupervisorResumen(Long id, String nombreCompleto, String departamento, String correo) {
    }

    public record EmpresaResumen(Long id, String nombre, String direccion, String telefono, String correoContacto) {
    }

    public record JefeDirectoResumen(Long id, String nombreCompleto, String cargo, String correo, String telefono) {
    }

    /** Debe llamarse dentro de una transacción (las relaciones son LAZY). */
    public static PracticaResponse desde(Practica p) {
        return new PracticaResponse(
                p.getId(),
                p.getFechaInicio(),
                p.getFechaTermino(),
                p.getDescripcionActividades(),
                p.getEstado(),
                new EstudianteResumen(
                        p.getEstudiante().getId(),
                        p.getEstudiante().getNombreCompleto(),
                        p.getEstudiante().getCarrera()),
                new SupervisorResumen(
                        p.getSupervisor().getId(),
                        p.getSupervisor().getNombreCompleto(),
                        p.getSupervisor().getDepartamento(),
                        p.getSupervisor().getCorreo()),
                new EmpresaResumen(
                        p.getEmpresa().getId(),
                        p.getEmpresa().getNombre(),
                        p.getEmpresa().getDireccion(),
                        p.getEmpresa().getTelefono(),
                        p.getEmpresa().getCorreoContacto()),
                new JefeDirectoResumen(
                        p.getJefeDirecto().getId(),
                        p.getJefeDirecto().getNombreCompleto(),
                        p.getJefeDirecto().getCargo(),
                        p.getJefeDirecto().getCorreo(),
                        p.getJefeDirecto().getTelefono()),
                p.getFechaCreacion(),
                p.getFechaModificacion(),
                p.getCreadoPor(),
                p.getModificadoPor());
    }
}
