package com.coelgio.gestion.practicas.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "practicas")
@EntityListeners(AuditingEntityListener.class)
public class Practica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "La fecha de inicio de la práctica es obligatoria")
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDateTime fechaInicio;

    @NotNull(message = "La fecha de término de la práctica es obligatoria")
    @Column(name = "fecha_termino", nullable = false)
    private LocalDateTime fechaTermino;

    @NotBlank(message = "La descripción de actividades es obligatoria")
    @Size(min = 10, max = 2000, message = "La descripción de actividades debe tener entre 10 y 2000 caracteres")
    @Column(name = "descripcion_actividades", nullable = false, length = 2000)
    private String descripcionActividades;

    // Se guarda el nombre del estado como texto (PENDIENTE, EN_CURSO...).
    // columnDefinition fuerza VARCHAR: así coincide con el script SQL y evita que
    // Hibernate cree una columna ENUM propia de MySQL.
    @NotNull(message = "El estado de la práctica es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 50, columnDefinition = "varchar(50)")
    private EstadoPractica estado;

    // ===============================================================
    // Relaciones (claves foráneas hacia las demás entidades)
    // ===============================================================

    @NotNull(message = "La práctica debe estar asociada a un estudiante")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Estudiante estudiante;

    @NotNull(message = "Debe asociar un profesor supervisor a la práctica")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profesor_supervisor_id", nullable = false)
    private Profesor supervisor;

    @NotNull(message = "Debe asociar una empresa a la práctica")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    @NotNull(message = "El jefe directo asociado a la práctica es obligatorio")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jefe_directo_id", nullable = false)
    private JefeDirecto jefeDirecto;

    // ===============================================================
    // Campos de Auditoría automática (cuándo y quién)
    // ===============================================================
    @CreatedDate
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @LastModifiedDate
    @Column(name = "fecha_modificacion", nullable = false)
    private LocalDateTime fechaModificacion;

    // Quién creó / modificó el registro (ver JpaAuditingConfig)
    @CreatedBy
    @Column(name = "creado_por", updatable = false, length = 100)
    private String creadoPor;

    @LastModifiedBy
    @Column(name = "modificado_por", length = 100)
    private String modificadoPor;

    // Constructor vacío obligatorio para JPA
    public Practica() {
    }

    // ==============================================================
    // Validación personalizada de coherencia de fechas
    // ==============================================================
    @AssertTrue(message = "La fecha de término debe ser posterior a la fecha de inicio")
    public boolean isRangoFechasValida() {
        if (fechaInicio == null || fechaTermino == null) {
            return true; // No se puede validar si alguna fecha es nula
        }
        return fechaTermino.isAfter(fechaInicio);
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDateTime fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDateTime getFechaTermino() {
        return fechaTermino;
    }

    public void setFechaTermino(LocalDateTime fechaTermino) {
        this.fechaTermino = fechaTermino;
    }

    public String getDescripcionActividades() {
        return descripcionActividades;
    }

    public void setDescripcionActividades(String descripcionActividades) {
        this.descripcionActividades = descripcionActividades;
    }

    public EstadoPractica getEstado() {
        return estado;
    }

    public void setEstado(EstadoPractica estado) {
        this.estado = estado;
    }

    public Estudiante getEstudiante() {
        return estudiante;
    }

    public void setEstudiante(Estudiante estudiante) {
        this.estudiante = estudiante;
    }

    public Profesor getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(Profesor supervisor) {
        this.supervisor = supervisor;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public JefeDirecto getJefeDirecto() {
        return jefeDirecto;
    }

    public void setJefeDirecto(JefeDirecto jefeDirecto) {
        this.jefeDirecto = jefeDirecto;
    }

    // Los campos de auditoría solo tienen getters: los completa Spring, no el usuario
    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public String getCreadoPor() {
        return creadoPor;
    }

    public String getModificadoPor() {
        return modificadoPor;
    }
}
