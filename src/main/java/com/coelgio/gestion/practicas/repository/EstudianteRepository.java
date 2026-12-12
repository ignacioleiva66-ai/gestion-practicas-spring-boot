package com.coelgio.gestion.practicas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coelgio.gestion.practicas.model.Estudiante;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
}
