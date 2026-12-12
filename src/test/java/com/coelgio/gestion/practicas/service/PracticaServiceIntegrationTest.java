package com.coelgio.gestion.practicas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.coelgio.gestion.practicas.dto.PracticaRequest;
import com.coelgio.gestion.practicas.dto.PracticaResponse;
import com.coelgio.gestion.practicas.exception.RecursoNoEncontradoException;
import com.coelgio.gestion.practicas.exception.ReglaNegocioException;
import com.coelgio.gestion.practicas.model.Empresa;
import com.coelgio.gestion.practicas.model.EstadoPractica;
import com.coelgio.gestion.practicas.model.Estudiante;
import com.coelgio.gestion.practicas.model.JefeDirecto;
import com.coelgio.gestion.practicas.model.Profesor;
import com.coelgio.gestion.practicas.repository.EmpresaRepository;
import com.coelgio.gestion.practicas.repository.EstudianteRepository;
import com.coelgio.gestion.practicas.repository.JefeDirectoRepository;
import com.coelgio.gestion.practicas.repository.PracticaRepository;
import com.coelgio.gestion.practicas.repository.ProfesorRepository;

/**
 * Prueba el servicio completo contra una base H2 en memoria
 * (ver src/test/resources/application.properties).
 */
@SpringBootTest
class PracticaServiceIntegrationTest {

    @Autowired
    private PracticaService servicio;
    @Autowired
    private PracticaRepository practicaRepository;
    @Autowired
    private EstudianteRepository estudianteRepository;
    @Autowired
    private ProfesorRepository profesorRepository;
    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private JefeDirectoRepository jefeDirectoRepository;

    private Long estudianteId;
    private Long profesorId;
    private Long empresaId;
    private Long jefeId;
    private Long jefeOtraEmpresaId;

    @BeforeEach
    void prepararDatos() {
        // Se limpia en orden: primero las tablas que tienen claves foráneas
        practicaRepository.deleteAll();
        jefeDirectoRepository.deleteAll();
        empresaRepository.deleteAll();
        estudianteRepository.deleteAll();
        profesorRepository.deleteAll();

        estudianteId = estudianteRepository.save(
                new Estudiante("20123456-5", "Ana Pérez", "ana@colegio.cl", "+56911111111", "Programación")).getId();
        profesorId = profesorRepository.save(
                new Profesor("12987654-9", "Carlos Soto", "carlos@colegio.cl", "+56922222222", "Informática")).getId();

        Empresa empresa = empresaRepository.save(nuevaEmpresa("76543210-3", "Tech Solutions SpA", "contacto@tech.cl"));
        empresaId = empresa.getId();
        jefeId = jefeDirectoRepository.save(nuevoJefe("Laura Gómez", "laura@tech.cl", empresa)).getId();

        Empresa otra = empresaRepository.save(nuevaEmpresa("12345678-5", "Otra Empresa Ltda", "info@otra.cl"));
        jefeOtraEmpresaId = jefeDirectoRepository.save(nuevoJefe("Pedro Ruiz", "pedro@otra.cl", otra)).getId();
    }

    private Empresa nuevaEmpresa(String rut, String nombre, String correo) {
        Empresa e = new Empresa();
        e.setRutEmpresa(rut);
        e.setNombre(nombre);
        e.setDireccion("Av. Providencia 1234");
        e.setCorreoContacto(correo);
        e.setTelefono("+56223334444");
        return e;
    }

    private JefeDirecto nuevoJefe(String nombre, String correo, Empresa empresa) {
        JefeDirecto j = new JefeDirecto();
        j.setNombreCompleto(nombre);
        j.setCargo("Jefe de Desarrollo");
        j.setCorreo(correo);
        j.setTelefono("+56933333333");
        j.setEmpresa(empresa);
        return j;
    }

    private PracticaRequest request(Long jefe, EstadoPractica estado) {
        return new PracticaRequest(LocalDateTime.of(2027, 3, 1, 9, 0), LocalDateTime.of(2027, 6, 30, 18, 0),
                "Desarrollo de endpoints REST y pruebas.", estado, profesorId, empresaId, jefe);
    }

    @Test
    void estudianteCreaPracticaYQuedaPendienteConAuditoria() {
        // Aunque el estudiante intente enviar otro estado, queda PENDIENTE
        PracticaResponse creada = servicio.crearComoEstudiante(estudianteId, request(jefeId, EstadoPractica.FINALIZADA));

        assertThat(creada.id()).isNotNull();
        assertThat(creada.estado()).isEqualTo(EstadoPractica.PENDIENTE);
        assertThat(creada.estudiante().nombreCompleto()).isEqualTo("Ana Pérez");
        assertThat(creada.fechaCreacion()).isNotNull();
        assertThat(creada.creadoPor()).isEqualTo("sistema");
        assertThat(servicio.listarPorEstudiante(estudianteId)).hasSize(1);
    }

    @Test
    void profesorPuedeCrearActualizarYEliminar() {
        PracticaResponse creada = servicio.crearComoProfesor(estudianteId, request(jefeId, EstadoPractica.EN_CURSO));
        assertThat(creada.estado()).isEqualTo(EstadoPractica.EN_CURSO);

        PracticaResponse actualizada = servicio.actualizar(creada.id(), request(jefeId, EstadoPractica.FINALIZADA));
        assertThat(actualizada.estado()).isEqualTo(EstadoPractica.FINALIZADA);
        assertThat(servicio.obtenerPorId(creada.id()).estado()).isEqualTo(EstadoPractica.FINALIZADA);

        servicio.eliminar(creada.id());
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.obtenerPorId(creada.id()));
    }

    @Test
    void jefeDeOtraEmpresaSeRechazaYNoSeGuardaNada() {
        assertThrows(ReglaNegocioException.class,
                () -> servicio.crearComoProfesor(estudianteId, request(jefeOtraEmpresaId, EstadoPractica.PENDIENTE)));

        assertThat(practicaRepository.count()).isZero();
    }

    @Test
    void idsInexistentesDan404EnVezDeErrorDeBaseDeDatos() {
        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.crearComoEstudiante(9999L, request(jefeId, null)));
        assertThrows(RecursoNoEncontradoException.class, () -> servicio.eliminar(9999L));
    }

    @Test
    void estudianteNoVePracticasDeOtro() {
        PracticaResponse creada = servicio.crearComoProfesor(estudianteId, request(jefeId, EstadoPractica.PENDIENTE));
        Long otroEstudianteId = estudianteRepository.save(
                new Estudiante("11111111-1", "Luis Mora", "luis@colegio.cl", "+56944444444", "Mecánica")).getId();

        assertThrows(RecursoNoEncontradoException.class,
                () -> servicio.obtenerDeEstudiante(otroEstudianteId, creada.id()));
        assertThat(servicio.obtenerDeEstudiante(estudianteId, creada.id()).id()).isEqualTo(creada.id());
    }
}
