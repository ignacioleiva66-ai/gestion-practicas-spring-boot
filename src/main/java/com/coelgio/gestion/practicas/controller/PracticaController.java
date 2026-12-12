package com.coelgio.gestion.practicas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.coelgio.gestion.practicas.dto.PracticaRequest;
import com.coelgio.gestion.practicas.dto.PracticaResponse;
import com.coelgio.gestion.practicas.service.PracticaService;

import jakarta.validation.Valid;

/**
 * Endpoints REST de las prácticas, separados por perfil.
 * Los errores (404, 400, 409) los traduce ManejadorErrores.
 */
@RestController
@RequestMapping("/api")
public class PracticaController {

    private final PracticaService practicaService;

    public PracticaController(PracticaService practicaService) {
        this.practicaService = practicaService;
    }

    // ===============================================================================
    // PERFIL ESTUDIANTE (AGREGAR Y LEER)
    // El id del estudiante viene en la ruta, no en el JSON.
    // ===============================================================================

    @PostMapping("/estudiante/{estudianteId}/practicas")
    public ResponseEntity<PracticaResponse> agregarPracticaEstudiante(@PathVariable Long estudianteId,
            @Valid @RequestBody PracticaRequest datos) {
        PracticaResponse nueva = practicaService.crearComoEstudiante(estudianteId, datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @GetMapping("/estudiante/{estudianteId}/practicas")
    public ResponseEntity<List<PracticaResponse>> leerPracticasEstudiante(@PathVariable Long estudianteId) {
        return ResponseEntity.ok(practicaService.listarPorEstudiante(estudianteId));
    }

    @GetMapping("/estudiante/{estudianteId}/practicas/{id}")
    public ResponseEntity<PracticaResponse> leerPracticaEstudiantePorId(@PathVariable Long estudianteId,
            @PathVariable Long id) {
        return ResponseEntity.ok(practicaService.obtenerDeEstudiante(estudianteId, id));
    }

    // ===============================================================================
    // PERFIL PROFESOR (AGREGAR, LEER, ACTUALIZAR, ELIMINAR)
    // ===============================================================================

    @PostMapping("/profesor/estudiantes/{estudianteId}/practicas")
    public ResponseEntity<PracticaResponse> agregarPracticaProfesor(@PathVariable Long estudianteId,
            @Valid @RequestBody PracticaRequest datos) {
        PracticaResponse nueva = practicaService.crearComoProfesor(estudianteId, datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    // Paginado: /api/profesor/practicas?pagina=0&tamano=20
    @GetMapping("/profesor/practicas")
    public ResponseEntity<List<PracticaResponse>> leerPracticasProfesor(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {
        int paginaSegura = Math.max(pagina, 0);
        int tamanoSeguro = Math.min(Math.max(tamano, 1), 100);
        return ResponseEntity.ok(practicaService.listarTodas(paginaSegura, tamanoSeguro));
    }

    @GetMapping("/profesor/practicas/{id}")
    public ResponseEntity<PracticaResponse> leerPracticaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(practicaService.obtenerPorId(id));
    }

    @PutMapping("/profesor/practicas/{id}")
    public ResponseEntity<PracticaResponse> actualizarPractica(@PathVariable Long id,
            @Valid @RequestBody PracticaRequest datos) {
        return ResponseEntity.ok(practicaService.actualizar(id, datos));
    }

    @DeleteMapping("/profesor/practicas/{id}")
    public ResponseEntity<Void> eliminarPractica(@PathVariable Long id) {
        practicaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
