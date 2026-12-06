package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.DeporteAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.DeporteDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Deporte;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.DeporteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class DeporteService {
    private final DeporteRepository deporteRepository;
    public DeporteService(DeporteRepository deporteRepository) {
        this.deporteRepository = deporteRepository;
    }

    public List<Deporte> findAll() {
        return deporteRepository.findAll();
    }

    public Optional<Deporte> findById(Integer id) {
        return deporteRepository.findById(id);
    }

    public Deporte save(Deporte deporte) {
        return deporteRepository.save(deporte);
    }

    public void deleteById(Integer id) {
        deporteRepository.deleteById(id);
    }

    public DeporteDTO getDeporteById(int id) {
        return deporteRepository.findById(id)
                .map(deporte -> new DeporteDTO(deporte.getId(), deporte.isActivo(), deporte.getNombre()))
            .orElseThrow(() -> new RecursoNoEncontradoException("Deporte con id " + id + " no encontrado"));
    }

    @Transactional
    public DeporteDTO createDeporte(DeporteAltaDTO deporteDTO) {

        if (deporteRepository.existsByNombre(deporteDTO.getNombre())) {
            throw new RecursoDuplicadoException("El deporte ya existe");
        }

        Deporte deporte = new Deporte();
        deporte.setNombre(deporteDTO.getNombre());
        deporte.setActivo(true);
        deporteRepository.save(deporte);

        return new DeporteDTO(deporte.getId(), deporte.isActivo(), deporte.getNombre());
    }

    @Transactional
    public DeporteDTO activateDeporte(int id) {

        Deporte deporte = deporteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Deporte con id " + id + " no encontrado"));

        if (deporte.isActivo()) {
            throw new ReglaDeNegocioException("El deporte ya está activo");
        }

        deporte.setActivo(true);
        deporteRepository.save(deporte);

        return new DeporteDTO(deporte.getId(), deporte.isActivo(), deporte.getNombre());
    }

    @Transactional
    public DeporteDTO deactivateDeporte(int id) {

        Deporte deporte = deporteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Deporte con id " + id + " no encontrado"));

        if (!deporte.isActivo()) {
            throw new ReglaDeNegocioException("El deporte ya está inactivo");
        }

        deporte.setActivo(false);
        deporteRepository.save(deporte);

        return new DeporteDTO(deporte.getId(), deporte.isActivo(), deporte.getNombre());
    }

    @Transactional
    public DeporteDTO updateDeporte(int id, DeporteAltaDTO deporteDTO) {

        Deporte deporte = deporteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Deporte con id " + id + " no encontrado"));

        if (!deporte.getNombre().equals(deporteDTO.getNombre()) && deporteRepository.existsByNombre(deporteDTO.getNombre())) {
            throw new RecursoDuplicadoException("El nombre del deporte ya existe");
        }

        deporte.setNombre(deporteDTO.getNombre());
        deporteRepository.save(deporte);

        return new DeporteDTO(deporte.getId(), deporte.isActivo(), deporte.getNombre());
    }

    public List<DeporteDTO> getAllDeportes() {
        return deporteRepository.findAll().stream()
                .map(deporte -> new DeporteDTO(deporte.getId(), deporte.isActivo(), deporte.getNombre()))
                .toList();
    }
}
