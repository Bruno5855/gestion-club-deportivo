package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EstadoActividadDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EstadoActividad;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EstadoActividadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EstadoActividadService {
    private final EstadoActividadRepository estadoActividadRepository;
    public EstadoActividadService(EstadoActividadRepository estadoActividadRepository) {
        this.estadoActividadRepository = estadoActividadRepository;
    }

    public List<EstadoActividad> findAll() {
        return estadoActividadRepository.findAll();
    }

    public Optional<EstadoActividad> findById(Integer id) {
        return estadoActividadRepository.findById(id);
    }

    public EstadoActividad save(EstadoActividad estadoActividad) {
        return estadoActividadRepository.save(estadoActividad);
    }

    public EstadoActividad findByNombre(String nombre) {
        return estadoActividadRepository.findByNombre(nombre);
    }

    public List<EstadoActividadDTO> getEstadosActividad() {
        return estadoActividadRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public EstadoActividadDTO getEstadoActividadById(Integer idEstado) {
        validarId(idEstado);
        return estadoActividadRepository.findById(idEstado)
                .map(this::toDTO)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estado de actividad no encontrado"));
    }

    @Transactional
    public EstadoActividadDTO activateEstadoActividad(Integer idEstado) {
        validarId(idEstado);

        EstadoActividad estadoActividad = estadoActividadRepository.findById(idEstado)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estado de actividad no encontrado"));

        if (estadoActividad.isActivo()) {
            throw new ReglaDeNegocioException("El estado de actividad ya está activo");
        }

        estadoActividad.setActivo(true);
        return toDTO(estadoActividadRepository.save(estadoActividad));
    }

    @Transactional
    public EstadoActividadDTO deactivateEstadoActividad(Integer idEstado) {
        validarId(idEstado);

        EstadoActividad estadoActividad = estadoActividadRepository.findById(idEstado)
                .orElseThrow(() -> new RecursoNoEncontradoException("Estado de actividad no encontrado"));

        if (!estadoActividad.isActivo()) {
            throw new ReglaDeNegocioException("El estado de actividad ya está inactivo");
        }

        estadoActividad.setActivo(false);
        return toDTO(estadoActividadRepository.save(estadoActividad));
    }

    private EstadoActividadDTO toDTO(EstadoActividad estadoActividad) {
        return new EstadoActividadDTO(
                estadoActividad.getId(),
                estadoActividad.getNombre(),
                estadoActividad.isActivo());
    }

    private void validarId(Integer idEstado) {
        if (idEstado == null || idEstado <= 0) {
            throw new ReglaDeNegocioException("El ID del estado de actividad debe ser un número positivo");
        }
    }
}
