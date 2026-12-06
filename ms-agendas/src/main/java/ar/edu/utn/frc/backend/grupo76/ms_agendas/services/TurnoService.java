package ar.edu.utn.frc.backend.grupo76.ms_agendas.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.clients.EquiposApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.CambioEstadoTurnoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.EntrenamientoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.PartidoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.TurnoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.Mes;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Agenda;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.EstadoTurno;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Turno;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.AgendaRepository;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.TurnoRepository;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;

@Service
public class TurnoService {

    private final TurnoRepository turnoRepository;
    private final CambioEstadoTurnoService cambioEstadoTurnoService;
    private final AgendaRepository agendaRepository;
    private final EquiposApiClient equiposApiClient;

    public TurnoService(
            TurnoRepository turnoRepository,
            CambioEstadoTurnoService cambioEstadoTurnoService,
            EquiposApiClient equiposApiClient,
            AgendaRepository agendaRepository) {

        this.turnoRepository = turnoRepository;
        this.cambioEstadoTurnoService = cambioEstadoTurnoService;
        this.equiposApiClient = equiposApiClient;
        this.agendaRepository = agendaRepository;
    }

    @Transactional
    public List<Turno> saveAll(List<Turno> turnos) {

        List<Turno> turnosGuardados = turnoRepository.saveAll(turnos);

        // Registrar el estado inicial de cada turno.
        for (Turno turno : turnosGuardados) {
            cambioEstadoTurnoService.registrarEstadoInicial(turno);
        }

        return turnosGuardados;
    }

    @Transactional
    public Turno save(Turno turno) {

        Turno savedTurno = turnoRepository.save(turno);

        cambioEstadoTurnoService.registrarEstadoInicial(savedTurno);

        return savedTurno;
    }

    public List<EntrenamientoDTO> obtenerTodosLosEntrenamientos() {

        try {
            List<EntrenamientoDTO> entrenamientos = equiposApiClient.obtenerTodosLosEntrenamientos();

            if (entrenamientos == null) {
                throw new ServicioExternoException(
                        "ms-equipos devolvió una respuesta nula al consultar los entrenamientos.");
            }

            return entrenamientos;

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ServicioExternoException(
                    "El endpoint de entrenamientos de ms-equipos no fue encontrado (HTTP 404).");

        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden ex) {

            throw new ServicioExternoException(
                    "ms-agendas no tiene autorización para consultar los entrenamientos de ms-equipos. Revisar el token y los permisos.");

        } catch (RestClientResponseException ex) {

            throw new ServicioExternoException(
                    "Error de ms-equipos al consultar entrenamientos. Código HTTP: " + ex.getStatusCode().value());

        } catch (ResourceAccessException ex) {

            throw new ServicioExternoException(
                    "No fue posible conectar con ms-equipos para consultar los entrenamientos.");
        }
    }

    public List<PartidoDTO> obtenerTodosLosPartidos() {

        try {
            List<PartidoDTO> partidos = equiposApiClient.obtenerTodosLosPartidos();

            if (partidos == null) {
                throw new ServicioExternoException(
                        "ms-equipos devolvió una respuesta nula al consultar los partidos.");
            }

            return partidos;

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ServicioExternoException(
                    "El endpoint de partidos de ms-equipos no fue encontrado (HTTP 404).");

        } catch (HttpClientErrorException.Unauthorized
                | HttpClientErrorException.Forbidden ex) {

            throw new ServicioExternoException(
                    "ms-agendas no tiene autorización para consultar los partidos de ms-equipos. Revisar el token y los permisos.");

        } catch (RestClientResponseException ex) {

            throw new ServicioExternoException(
                    "Error de ms-equipos al consultar partidos. Código HTTP: " + ex.getStatusCode().value());

        } catch (ResourceAccessException ex) {

            throw new ServicioExternoException(
                    "No fue posible conectar con ms-equipos para consultar los partidos.");
        }
    }

    @Transactional
    public void ocuparTurnosDeEntrenamientosYPartidos(Mes mes, Integer anio) {

        List<Turno> turnos = turnoRepository.findByAgenda_MesAndAgenda_Anio(mes, anio);
        List<EntrenamientoDTO> entrenamientos = obtenerTodosLosEntrenamientos();
        List<PartidoDTO> partidos = obtenerTodosLosPartidos();

        List<EntrenamientoDTO> entrenamientosDelMes = entrenamientos.stream()
                .filter(e -> e.getFecha() != null && e.getFecha().getYear() == anio
                        && e.getFecha().getMonthValue() == mes.getNumero())
                .toList();
        List<PartidoDTO> partidosDelMes = partidos.stream()
                .filter(e -> e.getFecha() != null && e.getFecha().getYear() == anio
                        && e.getFecha().getMonthValue() == mes.getNumero())
                .toList();

        ocuparTurnosDeEntrenamientos(turnos, entrenamientosDelMes);
        ocuparTurnosDePartidos(turnos, partidosDelMes);
    }

    @Transactional
    public void ocuparTurnosDeEntrenamientos(List<Turno> turnos, List<EntrenamientoDTO> entrenamientos) {

        for (EntrenamientoDTO entrenamiento : entrenamientos) {
            if (entrenamiento.getIdInstalacionDeportiva() == null)
                continue;
            List<Turno> coincidentes = buscarTurnosCoincidentes(
                    turnos,
                    entrenamiento.getIdInstalacionDeportiva(),
                    entrenamiento.getFecha(),
                    entrenamiento.getHoraInicio(),
                    entrenamiento.getHoraFin());

            // validarCobertura(coincidentes, entrenamiento.getHoraInicio(),entrenamiento.getHoraFin());
            validarTurnosDisponibles(coincidentes);
            for (Turno turno : coincidentes) {
                ocuparTurno(turno, entrenamiento.getId(), null);
            }
        }
    }

    @Transactional
    public void ocuparTurnosDePartidos(List<Turno> turnos, List<PartidoDTO> partidos) {

        for (PartidoDTO partido : partidos) {
            if (partido.getIdInstalacionDeportiva() == null)
                continue;
            List<Turno> coincidentes = buscarTurnosCoincidentes(
                    turnos,
                    partido.getIdInstalacionDeportiva(),
                    partido.getFecha(),
                    partido.getHoraInicio(),
                    partido.getHoraFin());

            // validarCobertura(coincidentes, partido.getHoraInicio(),partido.getHoraFin());
            validarTurnosDisponibles(coincidentes);
            for (Turno turno : coincidentes) {
                ocuparTurno(turno, null, partido.getId());
            }
        }
    }

    private void validarCobertura(List<Turno> turnos, LocalTime inicio, LocalTime fin) {
        if (inicio == null || fin == null || !inicio.isBefore(fin)) {
            throw new ReglaDeNegocioException("Horario de actividad inválido.");
        }
        LocalTime cursor = inicio;
        for (Turno turno : turnos.stream().sorted(java.util.Comparator.comparing(Turno::getHoraInicio)).toList()) {
            if (!turno.getHoraInicio().equals(cursor)) {
                throw new ReglaDeNegocioException("La actividad no coincide con turnos completos.");
            }
            cursor = turno.getHoraFin();
        }
        if (turnos.isEmpty() || !cursor.equals(fin)) {
            throw new ReglaDeNegocioException("No existe cobertura completa para la actividad.");
        }
    }

    private void ocuparTurno(Turno turno, Integer idEntrenamiento, Integer idPartido) {

        validarDisponibilidad(turno);

        cambioEstadoTurnoService.ocuparTurno(turno);

        turno.setIdEntrenamiento(idEntrenamiento);
        turno.setIdPartido(idPartido);

        turnoRepository.save(turno);
    }

    private void validarDisponibilidad(Turno turno) {

        EstadoTurno estadoActual = cambioEstadoTurnoService.obtenerEstadoActual(turno);

        if (estadoActual == null || !estadoActual.getNombre().equals("DISPONIBLE")) {

            throw new ReglaDeNegocioException(
                    "El turno con ID " + turno.getId()
                            + " no está disponible para ser ocupado.");
        }
    }

    @Transactional
    public void liberarTurno(Turno turno) {
        validarReserva(turno);

        cambioEstadoTurnoService.liberarTurno(turno);

        turno.setIdEntrenamiento(null);
        turno.setIdPartido(null);

        turnoRepository.save(turno);
    }

    public void validarTurnosDisponibles(List<Turno> turnos) {
        turnos.forEach(this::validarDisponibilidad);
    }

    public void validarTurnosReservadosPorEntrenamiento(List<Turno> turnos, Integer idEntrenamiento) {
        for (Turno turno : turnos) {
            if (!idEntrenamiento.equals(turno.getIdEntrenamiento())) {
                throw new ReglaDeNegocioException("El turno " + turno.getId() + " pertenece a otra actividad.");
            }
            validarReserva(turno);
        }
    }

    private void validarReserva(Turno turno) {
        EstadoTurno estado = cambioEstadoTurnoService.obtenerEstadoActual(turno);
        if (estado == null || !"RESERVADO".equals(estado.getNombre())) {
            throw new ReglaDeNegocioException("El turno " + turno.getId() + " no está RESERVADO.");
        }
    }

    @Transactional
    public void liberarTurnosDeEntrenamiento(List<Turno> turnos, Integer idEntrenamiento) {
        validarTurnosReservadosPorEntrenamiento(turnos, idEntrenamiento);
        turnos.forEach(this::liberarTurno);
    }

    @Transactional
    public void ocuparTurnosPorEntrenamiento(List<Turno> turnos, Integer idEntrenamiento) {
        validarTurnosDisponibles(turnos);
        for (Turno turno : turnos)
            ocuparTurno(turno, idEntrenamiento, null);
    }

    public List<Turno> buscarTurnosCoincidentes(
            List<Turno> turnos,
            Integer idInstalacion,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin) {

        return turnos.stream()
                .filter(turno -> turno.getInstalacionDeportiva().getId().equals(idInstalacion))
                .filter(turno -> turno.getFecha().equals(fecha))
                .filter(turno -> turno.getHoraInicio().isBefore(horaFin)
                        && turno.getHoraFin().isAfter(horaInicio))
                .toList();
    }

    // =========================================================
    // CONSULTAS DE TURNOS
    // =========================================================

    public List<TurnoDTO> findByInstalacionDeportivaAndMes(Integer idInstalacion, Integer mes) {

        Integer anioActual = LocalDate.now().getYear();

        if (mes < 1 || mes > 12) {
            throw new ReglaDeNegocioException("El mes debe estar entre 1 y 12.");
        }

        Agenda agenda = agendaRepository.findByInstalacionDeportiva_IdAndAnioAndMes(
                idInstalacion,
                anioActual,
                Mes.values()[mes - 1]);

        if (agenda == null) {

            throw new RecursoNoEncontradoException(
                    "No se encontró una agenda para la instalación deportiva con ID "
                            + idInstalacion + " en el mes " + mes
                            + " del año " + anioActual);
        }

        return turnoRepository.findByAgenda(agenda)
                .stream()
                .map(this::convertirATurnoDTO)
                .toList();
    }

    public TurnoDTO findById(Integer idTurno) {

        Turno turno = turnoRepository.findById(idTurno)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un turno con ID " + idTurno));

        return convertirATurnoDTO(turno);
    }

    public List<Turno> findByIdEntrenamiento(Integer idEntrenamiento) {
        return turnoRepository.findByIdEntrenamiento(idEntrenamiento);
    }

    public List<CambioEstadoTurnoDTO> obtenerHistorialEstados(Integer idTurno) {

        Turno turno = turnoRepository.findById(idTurno)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un turno con ID " + idTurno));

        return cambioEstadoTurnoService.obtenerHistorialEstados(turno);
    }

    public List<Turno> findByAgenda(Agenda agenda) {
        return turnoRepository.findByAgenda(agenda);
    }

    @Transactional
    public TurnoDTO ocuparTurnoPorEntrenamiento(Integer id, Integer idEntrenamiento) {

        Turno turno = turnoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un turno con ID " + id));

        ocuparTurno(turno, idEntrenamiento, null);

        return convertirATurnoDTO(turno);
    }

    @Transactional
    public TurnoDTO ocuparTurnoPorPartido(Integer id, Integer idPartido) {

        Turno turno = turnoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un turno con ID " + id));

        ocuparTurno(turno, null, idPartido);

        return convertirATurnoDTO(turno);
    }

    @Transactional
    public TurnoDTO cancelarTurno(Integer id) {
        Turno turno = turnoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un turno con ID " + id));

        validarReserva(turno);

        cambioEstadoTurnoService.cancelarTurno(turno);

        return convertirATurnoDTO(turno);
    }

    @Transactional
    public TurnoDTO liberarTurno(Integer id) {
        Turno turno = turnoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un turno con ID " + id));

        liberarTurno(turno);

        return convertirATurnoDTO(turno);
    }

    public List<Turno> findByIdPartido(Integer idPartido) {
        return turnoRepository.findByIdPartido(idPartido);
    }

    public List<Turno> filtrarReservados(List<Turno> turnos) {
        return turnos.stream()
                .filter(turno -> {
                    EstadoTurno estado = cambioEstadoTurnoService.obtenerEstadoActual(turno);

                    return estado != null
                            && "RESERVADO".equals(estado.getNombre());
                })
                .toList();
    }

    public void validarTurnosReservadosPorPartido(
            List<Turno> turnos, Integer idPartido) {

        for (Turno turno : turnos) {

            if (!idPartido.equals(turno.getIdPartido())) {
                throw new ReglaDeNegocioException(
                        "El turno " + turno.getId()
                                + " no pertenece al partido indicado.");
            }

            validarReserva(turno);
        }
    }

    @Transactional
    public void liberarTurnosDePartido(
            List<Turno> turnos, Integer idPartido) {

        validarTurnosReservadosPorPartido(turnos, idPartido);

        for (Turno turno : turnos) {
            liberarTurno(turno);
        }
    }

    @Transactional
    public void ocuparTurnosPorPartido(
            List<Turno> turnos, Integer idPartido) {

        validarTurnosDisponibles(turnos);

        for (Turno turno : turnos) {
            ocuparTurno(turno, null, idPartido);
        }
    }

    @Transactional
    public void cancelarTurnosDeEntrenamiento(
            List<Turno> turnos, Integer idEntrenamiento) {

        for (Turno turno : turnos) {

            if (!idEntrenamiento.equals(turno.getIdEntrenamiento())) {
                throw new ReglaDeNegocioException(
                        "El turno no pertenece al entrenamiento.");
            }

            EstadoTurno estado = cambioEstadoTurnoService.obtenerEstadoActual(turno);

            if (estado == null
                    || (!"RESERVADO".equals(estado.getNombre())
                            && !"CANCELADO".equals(estado.getNombre()))) {
                throw new ReglaDeNegocioException(
                        "El turno " + turno.getId()
                                + " no puede cancelarse.");
            }
        }

        for (Turno turno : turnos) {
            EstadoTurno estado = cambioEstadoTurnoService.obtenerEstadoActual(turno);

            if ("RESERVADO".equals(estado.getNombre())) {
                cambioEstadoTurnoService.cancelarTurno(turno);
            }
        }
    }

    @Transactional
    public void cancelarTurnosDePartido(
            List<Turno> turnos, Integer idPartido) {

        for (Turno turno : turnos) {

            if (!idPartido.equals(turno.getIdPartido())) {
                throw new ReglaDeNegocioException(
                        "El turno no pertenece al partido.");
            }

            EstadoTurno estado = cambioEstadoTurnoService.obtenerEstadoActual(turno);

            if (estado == null
                    || (!"RESERVADO".equals(estado.getNombre())
                            && !"CANCELADO".equals(estado.getNombre()))) {
                throw new ReglaDeNegocioException(
                        "El turno " + turno.getId()
                                + " no puede cancelarse.");
            }
        }

        for (Turno turno : turnos) {
            EstadoTurno estado = cambioEstadoTurnoService.obtenerEstadoActual(turno);

            if ("RESERVADO".equals(estado.getNombre())) {
                cambioEstadoTurnoService.cancelarTurno(turno);
            }
        }
    }

    @Transactional
    public int finalizarTurnosVencidos() {

        ZoneId zonaHoraria = ZoneId.of("America/Argentina/Buenos_Aires");

        ZonedDateTime ahora = ZonedDateTime.now(zonaHoraria);

        LocalDate fechaActual = ahora.toLocalDate();
        LocalTime horaActual = ahora.toLocalTime();

        // Buscar los turnos vencidos que todavía
        // no se encuentran finalizados o cancelados.
        List<Turno> turnos = turnoRepository
                .findTurnosPendientesDeFinalizar(
                        fechaActual, horaActual);

        // Finalizar cada turno conservando su historial.
        for (Turno turno : turnos) {
            cambioEstadoTurnoService.finalizarTurno(turno);
        }

        return turnos.size();
    }

    public List<TurnoDTO> findByEntrenamiento(Integer idEntrenamiento) {
        return turnoRepository.findByIdEntrenamiento(idEntrenamiento)
                .stream()
                .map(this::convertirATurnoDTO)
                .toList();
    }

    public List<TurnoDTO> findByPartido(Integer idPartido) {
        return turnoRepository.findByIdPartido(idPartido)
                .stream()
                .map(this::convertirATurnoDTO)
                .toList();
    }

    private TurnoDTO convertirATurnoDTO(Turno turno) {

        TurnoDTO dto = new TurnoDTO();

        dto.setId(turno.getId());
        dto.setFecha(turno.getFecha());
        dto.setHoraInicio(turno.getHoraInicio());
        dto.setHoraFin(turno.getHoraFin());
        dto.setIdEntrenamiento(turno.getIdEntrenamiento());
        dto.setIdPartido(turno.getIdPartido());
        dto.setEstadoActual(cambioEstadoTurnoService.obtenerEstadoActual(turno));

        return dto;
    }
}