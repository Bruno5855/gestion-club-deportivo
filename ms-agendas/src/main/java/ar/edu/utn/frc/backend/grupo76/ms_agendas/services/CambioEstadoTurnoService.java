package ar.edu.utn.frc.backend.grupo76.ms_agendas.services;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.CambioEstadoTurnoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.CambioEstadoTurno;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.EstadoTurno;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Turno;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.CambioEstadoTurnoRepository;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;

@Service
public class CambioEstadoTurnoService {
    private final CambioEstadoTurnoRepository cambioEstadoTurnoRepository;
    private final EstadoTurnoService estadoTurnoService;

    public CambioEstadoTurnoService(CambioEstadoTurnoRepository cambioEstadoTurnoRepository,
            EstadoTurnoService estadoTurnoService) {
        this.cambioEstadoTurnoRepository = cambioEstadoTurnoRepository;
        this.estadoTurnoService = estadoTurnoService;
    }

    @Transactional
    public void registrarEstadoInicial(Turno turno) {
        EstadoTurno disponible = estadoTurnoService.findByNombre("DISPONIBLE");
        if (disponible == null) {
            throw new RecursoNoEncontradoException("El estado 'DISPONIBLE' no existe.");
        }

        CambioEstadoTurno cambio = new CambioEstadoTurno();

        cambio.setTurno(turno);
        cambio.setEstado(disponible);
        cambio.setFechaHoraInicio(LocalDateTime.now(ZoneId.of("America/Argentina/Buenos_Aires")));
        cambio.setFechaHoraFin(null);

        cambioEstadoTurnoRepository.save(cambio);
    }

    @Transactional
    public void ocuparTurno(Turno turno) {
        EstadoTurno ocupado = estadoTurnoService.findByNombre("RESERVADO");

        if (ocupado == null) {
            throw new RecursoNoEncontradoException("El estado 'RESERVADO' no existe.");
        }

        // Buscar el cambio de estado actual del turno.
        CambioEstadoTurno cambioActual = cambioEstadoTurnoRepository
                .findByTurnoIdAndFechaHoraFinIsNull(turno.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el estado actual del turno con ID " + turno.getId()));

        if (!"DISPONIBLE".equals(cambioActual.getEstado().getNombre())) {
            throw new ReglaDeNegocioException("Solo se pueden reservar turnos DISPONIBLES.");
        }
        // Cerrar el estado anterior.
        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Argentina/Buenos_Aires"));

        cambioActual.setFechaHoraFin(ahora);
        cambioEstadoTurnoRepository.save(cambioActual);

        // Registrar el nuevo estado.
        CambioEstadoTurno cambio = new CambioEstadoTurno();
        cambio.setTurno(turno);
        cambio.setEstado(ocupado);
        cambio.setFechaHoraInicio(ahora);
        cambio.setFechaHoraFin(null);

        cambioEstadoTurnoRepository.save(cambio);
    }

    @Transactional(readOnly = true)
    public EstadoTurno obtenerEstadoActual(Turno turno) {
        return cambioEstadoTurnoRepository
                .findByTurnoIdAndFechaHoraFinIsNull(turno.getId())
                .map(CambioEstadoTurno::getEstado)
                .orElse(null);
    }

    public List<CambioEstadoTurnoDTO> obtenerHistorialEstados(Turno turno) {
        return cambioEstadoTurnoRepository.findByTurnoIdOrderByFechaHoraInicioDesc(turno.getId()).stream()
                .map(cambio -> {
                    CambioEstadoTurnoDTO dto = new CambioEstadoTurnoDTO();
                    dto.setFechaHoraInicio(cambio.getFechaHoraInicio());
                    dto.setFechaHoraFin(cambio.getFechaHoraFin());
                    dto.setEstado(cambio.getEstado().getNombre());
                    return dto;
                }).toList();
    }

    @Transactional
    public void liberarTurno(Turno turno) {
        EstadoTurno disponible = estadoTurnoService.findByNombre("DISPONIBLE");

        CambioEstadoTurno cambioActual = cambioEstadoTurnoRepository
                .findByTurnoIdAndFechaHoraFinIsNull(turno.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el estado actual del turno con ID " + turno.getId()));

        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Argentina/Buenos_Aires"));

        // Cerrar el estado actual.
        cambioActual.setFechaHoraFin(ahora);
        cambioEstadoTurnoRepository.save(cambioActual);

        // Registrar el nuevo estado disponible.
        CambioEstadoTurno nuevoCambio = new CambioEstadoTurno();
        nuevoCambio.setTurno(turno);
        nuevoCambio.setEstado(disponible);
        nuevoCambio.setFechaHoraInicio(ahora);
        nuevoCambio.setFechaHoraFin(null);

        cambioEstadoTurnoRepository.save(nuevoCambio);
    }

    @Transactional
    public void cancelarTurno(Turno turno) {

        CambioEstadoTurno cambioActual = cambioEstadoTurnoRepository
                .findByTurnoIdAndFechaHoraFinIsNull(turno.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el estado actual del turno con ID "
                                + turno.getId()));

        EstadoTurno cancelado = estadoTurnoService.findByNombre("CANCELADO");

        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Argentina/Buenos_Aires"));

        // Cerrar el estado anterior.
        cambioActual.setFechaHoraFin(ahora);
        cambioEstadoTurnoRepository.save(cambioActual);

        // Registrar el nuevo estado CANCELADO.
        CambioEstadoTurno nuevoCambio = new CambioEstadoTurno();

        nuevoCambio.setTurno(turno);
        nuevoCambio.setEstado(cancelado);
        nuevoCambio.setFechaHoraInicio(ahora);
        nuevoCambio.setFechaHoraFin(null);

        cambioEstadoTurnoRepository.save(nuevoCambio);
    }

    @Transactional
    public void finalizarTurno(Turno turno) {

        // Obtener el estado actual del turno.
        CambioEstadoTurno cambioActual = cambioEstadoTurnoRepository
                .findByTurnoIdAndFechaHoraFinIsNull(turno.getId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el estado actual del turno con ID "
                                + turno.getId()));

        String nombreEstado = cambioActual.getEstado().getNombre();

        // Solo se pueden finalizar turnos disponibles o reservados.
        if (!"DISPONIBLE".equals(nombreEstado)
                && !"RESERVADO".equals(nombreEstado)) {
            throw new ReglaDeNegocioException(
                    "No se puede finalizar un turno en estado "
                            + nombreEstado);
        }

        // Obtener el estado FINALIZADO.
        EstadoTurno finalizado = estadoTurnoService.findByNombre("FINALIZADO");

        LocalDateTime ahora = LocalDateTime.now(
                ZoneId.of("America/Argentina/Buenos_Aires"));

        // Cerrar el estado anterior.
        cambioActual.setFechaHoraFin(ahora);
        cambioEstadoTurnoRepository.save(cambioActual);

        // Registrar el nuevo estado FINALIZADO.
        CambioEstadoTurno nuevoCambio = new CambioEstadoTurno();

        nuevoCambio.setTurno(turno);
        nuevoCambio.setEstado(finalizado);
        nuevoCambio.setFechaHoraInicio(ahora);
        nuevoCambio.setFechaHoraFin(null);

        cambioEstadoTurnoRepository.save(nuevoCambio);
    }
}
