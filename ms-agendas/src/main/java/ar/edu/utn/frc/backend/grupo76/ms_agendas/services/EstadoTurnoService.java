package ar.edu.utn.frc.backend.grupo76.ms_agendas.services;

import org.springframework.stereotype.Service;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.EstadoTurno;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.EstadoTurnoRepository;

@Service
public class EstadoTurnoService {
    private final EstadoTurnoRepository estadoTurnoRepository;

    public EstadoTurnoService(EstadoTurnoRepository estadoTurnoRepository) {
        this.estadoTurnoRepository = estadoTurnoRepository;
    }

    public EstadoTurno findByNombre(String nombre) {
        EstadoTurno estado = estadoTurnoRepository.findByNombre(nombre);
        if (estado == null) {
            throw new RecursoNoEncontradoException("No se encontró el estado con nombre: " + nombre);
        }
        return estado;
    }
}
