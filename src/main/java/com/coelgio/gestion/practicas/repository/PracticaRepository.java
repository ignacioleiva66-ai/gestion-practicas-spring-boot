package com.coelgio.gestion.practicas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.coelgio.gestion.practicas.model.Practica;

/**
 * @EntityGraph le indica a JPA que cargue estudiante, supervisor, empresa y
 * jefe directo en la misma consulta (JOIN). Sin esto, cada práctica del
 * listado dispararía 4 consultas adicionales (problema N+1).
 */
public interface PracticaRepository extends JpaRepository<Practica, Long> {

    @EntityGraph(attributePaths = { "estudiante", "supervisor", "empresa", "jefeDirecto" })
    List<Practica> findByEstudianteId(Long estudianteId);

    @EntityGraph(attributePaths = { "estudiante", "supervisor", "empresa", "jefeDirecto" })
    Optional<Practica> findByIdAndEstudianteId(Long id, Long estudianteId);

    @Override
    @EntityGraph(attributePaths = { "estudiante", "supervisor", "empresa", "jefeDirecto" })
    Optional<Practica> findById(Long id);

    @Override
    @EntityGraph(attributePaths = { "estudiante", "supervisor", "empresa", "jefeDirecto" })
    Page<Practica> findAll(Pageable pageable);
}
