package ar.edu.utn.frc.backend.grupo76.ms_agendas.services;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.AgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.EntrenamientoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.PartidoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.DiaSemana;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.Mes;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Agenda;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.DefinicionAgenda;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.InstalacionDeportiva;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Turno;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.AgendaRepository;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.InstalacionDeportivaRepository;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;

@Service
public class AgendaService {
    private final AgendaRepository agendaRepository;
    private final InstalacionDeportivaRepository instalacionDeportivaRepository;
    private final TurnoService turnoService;

    public AgendaService(AgendaRepository agendaRepository,
            InstalacionDeportivaRepository instalacionDeportivaRepository,
            TurnoService turnoService) {
        this.agendaRepository = agendaRepository;
        this.instalacionDeportivaRepository = instalacionDeportivaRepository;
        this.turnoService = turnoService;
    }

    public List<AgendaDTO> findAllByInstalacionDeportiva(Integer idInstalacion) {
        if (!instalacionDeportivaRepository.existsById(idInstalacion)) {
            throw new RecursoNoEncontradoException("La instalación deportiva con ID " + idInstalacion + " no existe.");
        }
        List<Agenda> agendas = agendaRepository.findAllByInstalacionDeportiva_Id(idInstalacion);
        return agendas.stream().map(agenda -> {
            AgendaDTO agendaDTO = new AgendaDTO();
            agendaDTO.setAnio(agenda.getAnio());
            agendaDTO.setMes(agenda.getMes());
            agendaDTO.setCantidadTurnos(agenda.getCantidadTurnos());
            agendaDTO.setCantidadTurnosDisponibles(agenda.getCantidadTurnosDisponibles());
            agendaDTO.setCantidadTurnosReservados(agenda.getCantidadTurnosReservados());
            agendaDTO.setCantidadTurnosCancelados(agenda.getCantidadTurnosCancelados());
            agendaDTO.setCantidadTurnosFinalizados(agenda.getCantidadTurnosFinalizados());
            return agendaDTO;
        }).toList();
    }

    public List<AgendaDTO> findAllActivasByInstalacionDeportiva(Integer idInstalacion) {
        if (!instalacionDeportivaRepository.existsById(idInstalacion)) {
            throw new RecursoNoEncontradoException("La instalación deportiva con ID " + idInstalacion + " no existe.");
        }
        YearMonth actual = YearMonth.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        YearMonth siguiente = actual.plusMonths(1);
        List<Agenda> agendas = new ArrayList<>();
        Agenda agendaActual = agendaRepository.findByInstalacionDeportiva_IdAndAnioAndMes(
                idInstalacion, actual.getYear(), Mes.values()[actual.getMonthValue() - 1]);
        Agenda agendaSiguiente = agendaRepository.findByInstalacionDeportiva_IdAndAnioAndMes(
                idInstalacion, siguiente.getYear(), Mes.values()[siguiente.getMonthValue() - 1]);
        if (agendaActual != null)
            agendas.add(agendaActual);
        if (agendaSiguiente != null)
            agendas.add(agendaSiguiente);
        return agendas.stream().map(agenda -> {
            AgendaDTO agendaDTO = new AgendaDTO();
            agendaDTO.setAnio(agenda.getAnio());
            agendaDTO.setMes(agenda.getMes());
            agendaDTO.setCantidadTurnos(agenda.getCantidadTurnos());
            agendaDTO.setCantidadTurnosDisponibles(agenda.getCantidadTurnosDisponibles());
            agendaDTO.setCantidadTurnosReservados(agenda.getCantidadTurnosReservados());
            agendaDTO.setCantidadTurnosCancelados(agenda.getCantidadTurnosCancelados());
            agendaDTO.setCantidadTurnosFinalizados(agenda.getCantidadTurnosFinalizados());
            return agendaDTO;
        }).toList();
    }

    @Transactional
    public void generarAgendasMensuales(Integer mesSeleccionado) {

        // Obtener el mes siguiente al actual.
        YearMonth mesSiguiente = YearMonth.now(
                ZoneId.of("America/Argentina/Buenos_Aires")).plusMonths(1);
        
        Mes mes;
        int anio = mesSiguiente.getYear();
        if (mesSeleccionado == null) {
            mes = Mes.values()[mesSiguiente.getMonthValue() - 1];
        } else {
            if (mesSeleccionado < 1 || mesSeleccionado > 12) {
                throw new ReglaDeNegocioException("El mes seleccionado debe estar entre 1 y 12.");
            }
            mes = Mes.values()[mesSeleccionado - 1];
        }
        

        List<InstalacionDeportiva> instalaciones = instalacionDeportivaRepository.findAll();

        boolean seGeneroAlgunaAgenda = false;
        for (InstalacionDeportiva instalacion : instalaciones) {

            // Verificar si ya existe la agenda del mes siguiente.
            if (agendaRepository.existsByInstalacionDeportivaIdAndAnioAndMes(instalacion.getId(), anio, mes)) {
                throw new RecursoDuplicadoException("Las agendas del mes " + mes + " del año " + anio + " ya fueron generadas.");
            }

            DefinicionAgenda definicionAgenda = instalacion.getDefinicionAgendaVigente();

            if (definicionAgenda == null) {
                throw new RecursoNoEncontradoException(
                        "No se encontró una definición de agenda vigente para la instalación deportiva con ID: "
                                + instalacion.getId());
            }

            Agenda agenda = new Agenda();
            agenda.setAnio(anio);
            agenda.setMes(mes);
            agenda.setInstalacionDeportiva(instalacion);
            agenda.setDefinicionAgenda(definicionAgenda);

            agendaRepository.save(agenda);
            seGeneroAlgunaAgenda = true;

            generarTurnosParaAgenda(agenda, definicionAgenda);
        }

        // Ocupar los turnos del mes que acabamos de generar.
        if (seGeneroAlgunaAgenda)
            turnoService.ocuparTurnosDeEntrenamientosYPartidos(mes, anio);
    }

    private DiaSemana convertirDiaSemana(DayOfWeek dia) {
        return switch (dia) {
            case MONDAY -> DiaSemana.LUNES;
            case TUESDAY -> DiaSemana.MARTES;
            case WEDNESDAY -> DiaSemana.MIERCOLES;
            case THURSDAY -> DiaSemana.JUEVES;
            case FRIDAY -> DiaSemana.VIERNES;
            case SATURDAY -> DiaSemana.SABADO;
            case SUNDAY -> DiaSemana.DOMINGO;
        };
    }

    private void generarTurnosParaAgenda(Agenda agenda, DefinicionAgenda definicionAgenda) {
        YearMonth mes = YearMonth.of(agenda.getAnio(), agenda.getMes().getNumero());
        List<Turno> turnos = new ArrayList<>();
        for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
            LocalDate fecha = mes.atDay(dia);
            DiaSemana diaSemana = convertirDiaSemana(fecha.getDayOfWeek());
            for (var detalle : definicionAgenda.getDetalleDefinicionAgenda()) {
                if (detalle.getDiaSemana() != diaSemana)
                    continue;
                LocalTime horaInicio = detalle.getHoraInicio();
                int duracionTurno = definicionAgenda.getDuracionTurno();
                int cantidadTurnos = detalle.cantidadDeTurnos(duracionTurno);
                for (int i = 0; i < cantidadTurnos; i++) {
                    Turno turno = new Turno();
                    turno.setFecha(fecha);
                    turno.setHoraInicio(horaInicio.plusMinutes((long) i * duracionTurno));
                    turno.setHoraFin(horaInicio.plusMinutes((long) (i + 1) * duracionTurno));
                    turno.setInstalacionDeportiva(agenda.getInstalacionDeportiva());
                    turno.setAgenda(agenda);
                    turnos.add(turno);
                }
            }
        }

        // Guardar todos los turnos en una sola operación.
        turnoService.saveAll(turnos);
    }

    //
    public Agenda buscarPorInstalacionYFecha(
            Integer idInstalacion,
            LocalDate fecha) {

        Agenda agenda = agendaRepository.findByInstalacionDeportiva_IdAndAnioAndMes(
                idInstalacion,
                fecha.getYear(),
                Mes.values()[fecha.getMonthValue() - 1]);

        if (agenda == null) {
            throw new RecursoNoEncontradoException("No se encontró una agenda para la instalación deportiva y fecha indicadas.");
        }

        return agenda;
    }

    public List<Turno> buscarTurnosPorEntrenamiento(Integer idEntrenamiento) {
        return turnoService.findByIdEntrenamiento(idEntrenamiento);
    }

    @Transactional
    public void ocuparTurnosPorEntrenamiento(EntrenamientoDTO entrenamiento) {
        if (entrenamiento == null || entrenamiento.getId() == null || entrenamiento.getId() <= 0
                || entrenamiento.getIdInstalacionDeportiva() == null || entrenamiento.getFecha() == null
                || entrenamiento.getHoraInicio() == null || entrenamiento.getHoraFin() == null
                || !entrenamiento.getHoraInicio().isBefore(entrenamiento.getHoraFin())) {
            throw new ReglaDeNegocioException("Datos inválidos para ocupar turnos de entrenamiento.");
        }
        Agenda agenda = buscarPorInstalacionYFecha(
                entrenamiento.getIdInstalacionDeportiva(), entrenamiento.getFecha());
        List<Turno> candidatos = turnoService.buscarTurnosCoincidentes(
                turnoService.findByAgenda(agenda), entrenamiento.getIdInstalacionDeportiva(),
                entrenamiento.getFecha(), entrenamiento.getHoraInicio(), entrenamiento.getHoraFin())
                .stream().sorted(Comparator.comparing(Turno::getHoraInicio)).toList();

        LocalTime cursor = entrenamiento.getHoraInicio();
        for (Turno candidato : candidatos) {
            if (!candidato.getHoraInicio().equals(cursor)) {
                throw new ReglaDeNegocioException(
                        "El horario solicitado no coincide con turnos completos y consecutivos.");
            }
            cursor = candidato.getHoraFin();
        }
        if (candidatos.isEmpty() || !cursor.equals(entrenamiento.getHoraFin())) {
            throw new ReglaDeNegocioException("No hay cobertura completa de turnos para el horario solicitado.");
        }

        List<Turno> anteriores = turnoService.filtrarReservados(turnoService.findByIdEntrenamiento(entrenamiento.getId()));
        Set<Integer> idsAnteriores = new HashSet<>();
        Set<Integer> idsCandidatos = new HashSet<>();
        anteriores.forEach(turno -> idsAnteriores.add(turno.getId()));
        candidatos.forEach(turno -> idsCandidatos.add(turno.getId()));

        List<Turno> nuevos = candidatos.stream()
                .filter(turno -> !idsAnteriores.contains(turno.getId())).toList();
        List<Turno> conservar = candidatos.stream()
                .filter(turno -> idsAnteriores.contains(turno.getId())).toList();
        List<Turno> liberar = anteriores.stream()
                .filter(turno -> !idsCandidatos.contains(turno.getId())).toList();

        turnoService.validarTurnosDisponibles(nuevos);
        turnoService.validarTurnosReservadosPorEntrenamiento(conservar, entrenamiento.getId());
        turnoService.validarTurnosReservadosPorEntrenamiento(liberar, entrenamiento.getId());
        turnoService.liberarTurnosDeEntrenamiento(liberar, entrenamiento.getId());
        turnoService.ocuparTurnosPorEntrenamiento(nuevos, entrenamiento.getId());
    }

    @Transactional
    public void ocuparTurnosPorPartido(PartidoDTO partido) {

        if (partido == null || partido.getId() <= 0
                || partido.getIdInstalacionDeportiva() == null
                || partido.getFecha() == null
                || partido.getHoraInicio() == null
                || partido.getHoraFin() == null
                || !partido.getHoraInicio().isBefore(partido.getHoraFin())) {

            throw new ReglaDeNegocioException(
                    "Datos inválidos para ocupar turnos de partido.");
        }

        Agenda agenda = buscarPorInstalacionYFecha(
                partido.getIdInstalacionDeportiva(),
                partido.getFecha());

        List<Turno> candidatos = turnoService.buscarTurnosCoincidentes(
                turnoService.findByAgenda(agenda),
                partido.getIdInstalacionDeportiva(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin())
                .stream()
                .sorted(Comparator.comparing(Turno::getHoraInicio))
                .toList();

        // Validar cobertura completa del horario.
        LocalTime cursor = partido.getHoraInicio();

        for (Turno candidato : candidatos) {
            if (!candidato.getHoraInicio().equals(cursor)) {
                throw new ReglaDeNegocioException(
                        "El horario no coincide con turnos completos.");
            }

            cursor = candidato.getHoraFin();
        }

        if (candidatos.isEmpty() || !cursor.equals(partido.getHoraFin())) {
            throw new ReglaDeNegocioException("No hay cobertura completa para el partido.");
        }

        // Obtener las reservas activas anteriores del partido.
        List<Turno> anteriores = turnoService.filtrarReservados(
                turnoService.findByIdPartido(partido.getId()));

        Set<Integer> idsAnteriores = new HashSet<>();
        Set<Integer> idsCandidatos = new HashSet<>();

        anteriores.forEach(t -> idsAnteriores.add(t.getId()));
        candidatos.forEach(t -> idsCandidatos.add(t.getId()));

        List<Turno> nuevos = candidatos.stream()
                .filter(t -> !idsAnteriores.contains(t.getId()))
                .toList();

        List<Turno> conservar = candidatos.stream()
                .filter(t -> idsAnteriores.contains(t.getId()))
                .toList();

        List<Turno> liberar = anteriores.stream()
                .filter(t -> !idsCandidatos.contains(t.getId()))
                .toList();

        // Validar primero, modificar después.
        turnoService.validarTurnosDisponibles(nuevos);
        turnoService.validarTurnosReservadosPorPartido(
                conservar, partido.getId());
        turnoService.validarTurnosReservadosPorPartido(
                liberar, partido.getId());

        turnoService.liberarTurnosDePartido(liberar, partido.getId());
        turnoService.ocuparTurnosPorPartido(nuevos, partido.getId());
    }

    @Transactional
    public void cancelarPorEntrenamiento(
            Integer idInstalacion, Integer idEntrenamiento) {

        List<Turno> turnos = turnoService.findByIdEntrenamiento(
                idEntrenamiento)
                .stream()
                .filter(t -> t.getInstalacionDeportiva()
                        .getId().equals(idInstalacion))
                .toList();

        if (turnos.isEmpty()) {
            throw new RecursoNoEncontradoException("No se encontraron turnos para el entrenamiento.");
        }

        turnoService.cancelarTurnosDeEntrenamiento(
                turnos, idEntrenamiento);
    }

    @Transactional
    public void cancelarPorPartido(Integer idInstalacion, Integer idPartido) {

        List<Turno> turnos = turnoService.findByIdPartido(idPartido)
                .stream()
                .filter(t -> t.getInstalacionDeportiva()
                        .getId().equals(idInstalacion))
                .toList();

        if (turnos.isEmpty()) {
            throw new RecursoNoEncontradoException("No se encontraron turnos para el partido.");
        }

        turnoService.cancelarTurnosDePartido(turnos, idPartido);
    }

    @Transactional
    public void liberarPorEntrenamiento(
            Integer idInstalacion, Integer idEntrenamiento) {

        List<Turno> turnos = turnoService.filtrarReservados(
                turnoService.findByIdEntrenamiento(idEntrenamiento))
                .stream()
                .filter(t -> t.getInstalacionDeportiva()
                        .getId().equals(idInstalacion))
                .toList();

        if (turnos.isEmpty()) {
            throw new RecursoNoEncontradoException("No hay turnos reservados para el entrenamiento.");
        }

        turnoService.liberarTurnosDeEntrenamiento(
                turnos, idEntrenamiento);
    }

    @Transactional
    public void liberarPorPartido(
            Integer idInstalacion, Integer idPartido) {

        List<Turno> turnos = turnoService.filtrarReservados(
                turnoService.findByIdPartido(idPartido))
                .stream()
                .filter(t -> t.getInstalacionDeportiva()
                        .getId().equals(idInstalacion))
                .toList();

        if (turnos.isEmpty()) {
            throw new RecursoNoEncontradoException("No hay turnos reservados para el partido.");
        }

        turnoService.liberarTurnosDePartido(turnos, idPartido);
    }
}
