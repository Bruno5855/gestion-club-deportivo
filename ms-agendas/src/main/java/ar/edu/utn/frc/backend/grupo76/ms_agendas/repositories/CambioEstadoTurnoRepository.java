package ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.CambioEstadoTurno;

public interface CambioEstadoTurnoRepository extends JpaRepository<CambioEstadoTurno, Integer> {
    public Optional<CambioEstadoTurno> findByTurnoIdAndFechaHoraFinIsNull(Integer turnoId);
    public List<CambioEstadoTurno> findByTurnoIdOrderByFechaHoraInicioDesc(Integer turnoId);
}
