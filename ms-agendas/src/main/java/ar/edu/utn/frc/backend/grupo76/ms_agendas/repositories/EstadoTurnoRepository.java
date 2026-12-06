package ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.EstadoTurno;

public interface EstadoTurnoRepository extends JpaRepository<EstadoTurno, Integer> {
    public EstadoTurno findByNombre(String nombre);
}
