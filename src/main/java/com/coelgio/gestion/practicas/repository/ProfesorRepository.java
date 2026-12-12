package com.coelgio.gestion.practicas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.coelgio.gestion.practicas.model.Profesor;

public interface ProfesorRepository extends JpaRepository<Profesor, Long> {
}
