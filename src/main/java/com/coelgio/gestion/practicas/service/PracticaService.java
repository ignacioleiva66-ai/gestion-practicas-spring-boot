package com.coelgio.gestion.practicas.service;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coelgio.gestion.practicas.dto.PracticaRequest;
import com.coelgio.gestion.practicas.dto.PracticaResponse;
import com.coelgio.gestion.practicas.exception.RecursoNoEncontradoException;
import com.coelgio.gestion.practicas.exception.ReglaNegocioException;
import com.coelgio.gestion.practicas.model.Empresa;
import com.coelgio.gestion.practicas.model.EstadoPractica;
import com.coelgio.gestion.practicas.model.Estudiante;
import com.coelgio.gestion.practicas.model.JefeDirecto;
import com.coelgio.gestion.practicas.model.Practica;
import com.coelgio.gestion.practicas.model.Profesor;
import com.coelgio.gestion.practicas.repository.EmpresaRepository;
import com.coelgio.gestion.practicas.repository.EstudianteRepository;
import com.coelgio.gestion.practicas.repository.JefeDirectoRepository;
import com.coelgio.gestion.practicas.repository.PracticaRepository;
import com.coelgio.gestion.practicas.repository.ProfesorRepository;

/**
 * Lógica de negocio de las prácticas.
 *
 * Transacciones:
 * - Por defecto (anotación en la clase) todos los métodos son de solo lectura.
 * - Los métodos que escriben (crear, actualizar, eliminar) sobrescriben esa
 *   configuración con @Transactional. Si ocurre un error en medio de la
 *   operación (por ejemplo una regla de negocio que falla), Spring hace
 *   rollback y la base de datos no queda a medias.
 *
 * Este servicio recibe y devuelve DTOs. La conversión a PracticaResponse se
 * hace aquí dentro, mientras la transacción sigue abierta, porque las
 * relaciones de Practica son LAZY.
 */
@Service
@Transactional(readOnly = true)
public class PracticaService {

    private final PracticaRepository practicaRepository;
    private final EstudianteRepository estudianteRepository;
    private final ProfesorRepository profesorRepository;
    private final EmpresaRepository empresaRepository;
    private final JefeDirectoRepository jefeDirectoRepository;

    public PracticaService(PracticaRepository practicaRepository,
            EstudianteRepository estudianteRepository,
            ProfesorRepository profesorRepository,
            EmpresaRepository empresaRepository,
            JefeDirectoRepository jefeDirectoRepository) {
        this.practicaRepository = practicaRepository;
        this.estudianteRepository = estudianteRepository;
        this.profesorRepository = profesorRepository;
        this.empresaRepository = empresaRepository;
        this.jefeDirectoRepository = jefeDirectoRepository;
    }

    // ===============================================================
    // CREAR
    // ===============================================================

    /** Un estudiante registra su práctica: siempre queda PENDIENTE de revisión. */
    @Transactional
    public PracticaResponse crearComoEstudiante(Long estudianteId, PracticaRequest datos) {
        return PracticaResponse.desde(guardarNueva(estudianteId, datos, EstadoPractica.PENDIENTE));
    }

    /** Un profesor registra la práctica en nombre de un estudiante y puede indicar el estado. */
    @Transactional
    public PracticaResponse crearComoProfesor(Long estudianteId, PracticaRequest datos) {
        EstadoPractica estado = datos.estado() != null ? datos.estado() : EstadoPractica.PENDIENTE;
        return PracticaResponse.desde(guardarNueva(estudianteId, datos, estado));
    }

    private Practica guardarNueva(Long estudianteId, PracticaRequest datos, EstadoPractica estado) {
        Practica practica = new Practica();
        practica.setEstudiante(buscarEstudiante(estudianteId));
        practica.setEstado(estado);
        copiarDatos(practica, datos);
        return practicaRepository.save(practica);
    }

    // ===============================================================
    // LEER
    // ===============================================================

    public List<PracticaResponse> listarPorEstudiante(Long estudianteId) {
        buscarEstudiante(estudianteId); // si el estudiante no existe, responde 404
        return practicaRepository.findByEstudianteId(estudianteId).stream()
                .map(PracticaResponse::desde)
                .toList();
    }

    public PracticaResponse obtenerDeEstudiante(Long estudianteId, Long practicaId) {
        // Se busca por id de práctica Y de estudiante: nadie ve prácticas ajenas por esta ruta
        Practica practica = practicaRepository.findByIdAndEstudianteId(practicaId, estudianteId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la práctica " + practicaId + " para el estudiante " + estudianteId));
        return PracticaResponse.desde(practica);
    }

    /** Listado paginado para el profesor (evita traer miles de filas de una vez). */
    public List<PracticaResponse> listarTodas(int pagina, int tamano) {
        PageRequest paginacion = PageRequest.of(pagina, tamano, Sort.by("id"));
        return practicaRepository.findAll(paginacion).getContent().stream()
                .map(PracticaResponse::desde)
                .toList();
    }

    public PracticaResponse obtenerPorId(Long id) {
        return PracticaResponse.desde(buscarPractica(id));
    }

    // ===============================================================
    // ACTUALIZAR
    // ===============================================================

    // Buscar y guardar ocurren en la misma transacción: si algo falla entre
    // ambos pasos, Spring hace rollback y no queda ningún cambio a medias.
    // El estudiante de una práctica no se puede cambiar.
    @Transactional
    public PracticaResponse actualizar(Long id, PracticaRequest datos) {
        Practica practica = buscarPractica(id);
        if (datos.estado() != null) {
            practica.setEstado(datos.estado());
        }
        copiarDatos(practica, datos);
        // saveAndFlush envía el UPDATE ya, para que la respuesta traiga la fecha de modificación nueva
        return PracticaResponse.desde(practicaRepository.saveAndFlush(practica));
    }

    // ===============================================================
    // ELIMINAR
    // ===============================================================

    @Transactional
    public void eliminar(Long id) {
        if (!practicaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe la práctica " + id);
        }
        practicaRepository.deleteById(id);
    }

    // ===============================================================
    // Apoyo
    // ===============================================================

    /** Copia los datos del request y comprueba que cada id exista y sea coherente. */
    private void copiarDatos(Practica practica, PracticaRequest datos) {
        Profesor supervisor = profesorRepository.findById(datos.supervisorId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el profesor supervisor " + datos.supervisorId()));
        Empresa empresa = empresaRepository.findById(datos.empresaId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la empresa " + datos.empresaId()));
        JefeDirecto jefe = jefeDirectoRepository.findById(datos.jefeDirectoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el jefe directo " + datos.jefeDirectoId()));

        // Regla de negocio: el jefe directo debe trabajar en la empresa elegida
        if (!jefe.getEmpresa().getId().equals(empresa.getId())) {
            throw new ReglaNegocioException("El jefe directo " + jefe.getId()
                    + " no pertenece a la empresa " + empresa.getId());
        }

        practica.setFechaInicio(datos.fechaInicio());
        practica.setFechaTermino(datos.fechaTermino());
        practica.setDescripcionActividades(datos.descripcionActividades());
        practica.setSupervisor(supervisor);
        practica.setEmpresa(empresa);
        practica.setJefeDirecto(jefe);
    }

    private Estudiante buscarEstudiante(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el estudiante " + id));
    }

    private Practica buscarPractica(Long id) {
        return practicaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la práctica " + id));
    }
}
