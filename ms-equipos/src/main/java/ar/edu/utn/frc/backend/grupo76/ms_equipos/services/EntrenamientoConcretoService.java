package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.AgendasApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.SociosApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenamientoConcretoReprogramacionDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenamientoConcretoAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoConcretoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.InstalacionDeportivaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioConvocatoriaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.DiaSemana;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Entrenamiento;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EntrenamientoConcreto;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EstadoActividad;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Equipo;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Partido;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EntrenamientoConcretoRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EntrenamientoRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EquipoRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.PartidoRepository;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class EntrenamientoConcretoService {
    private final EntrenamientoConcretoRepository entrenamientoConcretoRepository;
    private final EntrenamientoRepository entrenamientoRepository;
    private final EquipoRepository equipoRepository;
    private final ParticipanteService participanteService;
    private final EquipoService equipoService;
    private final EstadoActividadService estadoEntrenamientoService;
    private final PartidoRepository partidoRepository;
    private final AgendasApiClient agendasApiClient;
    private final SociosApiClient sociosApiClient;

    public EntrenamientoConcretoService(
            EntrenamientoConcretoRepository entrenamientoConcretoRepository,
            EntrenamientoRepository entrenamientoRepository,
            EquipoRepository equipoRepository,
            ParticipanteService participanteService,
            EquipoService equipoService,
            EstadoActividadService estadoEntrenamientoService,
            PartidoRepository partidoRepository,
            AgendasApiClient agendasApiClient,
            SociosApiClient sociosApiClient) {
        this.entrenamientoConcretoRepository = entrenamientoConcretoRepository;
        this.entrenamientoRepository = entrenamientoRepository;
        this.equipoRepository = equipoRepository;
        this.participanteService = participanteService;
        this.equipoService = equipoService;
        this.estadoEntrenamientoService = estadoEntrenamientoService;
        this.partidoRepository = partidoRepository;
        this.agendasApiClient = agendasApiClient;
        this.sociosApiClient = sociosApiClient;
    }

    public List<EntrenamientoConcreto> findAll() {
        return entrenamientoConcretoRepository.findAll();
    }

    public Optional<EntrenamientoConcreto> findById(Integer id) {
        return entrenamientoConcretoRepository.findById(id);
    }

    public EntrenamientoConcreto save(EntrenamientoConcreto entrenamientoConcreto) {
        return entrenamientoConcretoRepository.save(entrenamientoConcreto);
    }

    public void deleteById(Integer id) {
        entrenamientoConcretoRepository.deleteById(id);
    }

    public List<EntrenamientoConcreto> findByEquipo_Id(Integer idEquipo) {
        return entrenamientoConcretoRepository.findByEquipo_Id(idEquipo);
    }

    public List<EntrenamientoConcreto> findByEntrenador_Id(Integer idEntrenador) {
        return entrenamientoConcretoRepository.findByEquipo_Entrenador_Id(idEntrenador);
    }

    public List<EntrenamientoAgendaDTO> getEntrenamientosAgenda() {
        return entrenamientoConcretoRepository.findAll().stream()
                .filter(entrenamientoConcreto -> {
                    String estado = entrenamientoConcreto.getEstado().getNombre();
                    return "PROGRAMADO".equals(estado) || "SUSPENDIDO".equals(estado);
                })
                .map(entrenamientoConcreto -> new EntrenamientoAgendaDTO(
                        entrenamientoConcreto.getId(),
                        entrenamientoConcreto.getFecha(),
                        entrenamientoConcreto.getHoraInicio(),
                        entrenamientoConcreto.getHoraFin(),
                        entrenamientoConcreto.getIdInstalacionDeportiva(),
                        entrenamientoConcreto.getEstado().getNombre()))
                .toList();
    }

    @Transactional
    public EntrenamientoConcretoDTO suspendEntrenamientoConcreto(Integer id) {

        EntrenamientoConcreto concreto = findEntrenamientoConcreto(id);
        String estadoActual = concreto.getEstado().getNombre();
        if (!estadoActual.equals("PROGRAMADO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden suspender entrenamientos concretos en estado 'PROGRAMADO'.");
        }

        LocalDateTime fechaHoraFin = LocalDateTime.of(concreto.getFecha(), concreto.getHoraFin());
        if (!fechaHoraFin.isAfter(LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba")))) {
            throw new ReglaDeNegocioException(
                    "No se puede suspender un entrenamiento concreto que ya finalizó.");
        }

        concreto.setEstado(obtenerEstado("SUSPENDIDO"));
        concreto.setSuspendidoPorClima(false);
        concreto.setMotivos(new ArrayList<>());
        entrenamientoConcretoRepository.save(concreto);

        return toDTO(concreto);
    }

    @Transactional(noRollbackFor = {ServicioExternoException.class, RecursoNoEncontradoException.class})
    public EntrenamientoConcretoDTO cancelEntrenamientoConcreto(Integer id) {

        EntrenamientoConcreto concreto = findEntrenamientoConcreto(id);
        String estadoActual = concreto.getEstado().getNombre();
        if (!estadoActual.equals("PROGRAMADO") && !estadoActual.equals("SUSPENDIDO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden cancelar entrenamientos concretos en estado 'PROGRAMADO' o 'SUSPENDIDO'.");
        }

        concreto.setEstado(obtenerEstado("CANCELADO"));
        concreto.setSuspendidoPorClima(false);
        concreto.setMotivos(new ArrayList<>());
        concreto.setCancelacionReservaPendiente(false);
        entrenamientoConcretoRepository.save(concreto);
        liberarTurnoEntrenamientoAgenda(concreto);

        return toDTO(concreto);
    }

    @Transactional
    public EntrenamientoConcretoDTO rescheduleEntrenamientoConcreto(
            Integer id,
            EntrenamientoConcretoReprogramacionDTO dto) {

        EntrenamientoConcreto concreto = findEntrenamientoConcreto(id);
        if (!concreto.getEstado().getNombre().equals("SUSPENDIDO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden reprogramar entrenamientos concretos en estado 'SUSPENDIDO'.");
        }
        equipoService.validarEntrenadorAsignado(concreto.getEquipo());

        if (dto == null || dto.getFecha() == null || dto.getHoraInicio() == null || dto.getHoraFin() == null) {
            throw new ReglaDeNegocioException("La fecha y el horario para reprogramar son obligatorios.");
        }
        if (!dto.getFecha().isAfter(LocalDate.now(ZoneId.of("America/Argentina/Cordoba")))) {
            throw new ReglaDeNegocioException("La nueva fecha del entrenamiento debe ser futura.");
        }
        if (!dto.getHoraFin().isAfter(dto.getHoraInicio())) {
            throw new ReglaDeNegocioException("La hora de fin debe ser posterior a la hora de inicio.");
        }
        validarHoraInicio(dto.getHoraInicio());
        long duracion = Duration.between(dto.getHoraInicio(), dto.getHoraFin()).toMinutes();
        if (duracion % 30 != 0) {
            throw new ReglaDeNegocioException("La duración del entrenamiento debe ser múltiplo de 30 minutos.");
        }

        Equipo equipo = concreto.getEquipo();
        Integer idInstalacion = concreto.getIdInstalacionDeportiva();
        DiaSemana diaSemana = convertirDiaSemana(dto.getFecha().getDayOfWeek());
        if (!verificarDisponibilidadInstalacion(
                idInstalacion,
                diaSemana,
                dto.getHoraInicio(),
                dto.getHoraFin(),
                equipo.getDeporte().getId())) {
            throw new ReglaDeNegocioException(
                    "La instalación deportiva no está disponible en el horario solicitado.");
        }

        concreto.setFecha(dto.getFecha());
        concreto.setHoraInicio(dto.getHoraInicio());
        concreto.setHoraFin(dto.getHoraFin());
        concreto.setEstado(obtenerEstado("PROGRAMADO"));
        concreto.setSuspendidoPorClima(false);
        concreto.setMotivos(new ArrayList<>());
        concreto.setControlClimatico4hRealizado(false);
        concreto.setControlClimatico1hRealizado(false);
        validarSuperposicion(concreto);

        entrenamientoConcretoRepository.save(concreto);

        return toDTO(concreto);
    }

    @Transactional
    public void finalizarEntrenamientosConcretosTerminados() {

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba"));
        List<EntrenamientoConcreto> terminados = entrenamientoConcretoRepository
                .findProgramadosTerminados(ahora.toLocalDate(), ahora.toLocalTime());
        if (terminados.isEmpty()) {
            return;
        }

        EstadoActividad estadoRealizado = obtenerEstado("REALIZADO");
        for (EntrenamientoConcreto concreto : terminados) {
            concreto.setEstado(estadoRealizado);
            concreto.setSuspendidoPorClima(false);
            concreto.setMotivos(new ArrayList<>());
        }

        entrenamientoConcretoRepository.saveAll(terminados);
    }

    @Transactional
    public void generateEntrenamientosConcretosDelMesSiguiente() {

        YearMonth mesSiguiente = YearMonth.now(
                ZoneId.of("America/Argentina/Cordoba")).plusMonths(1);

        generarEntrenamientosConcretos(mesSiguiente);
    }

    @Transactional
    public void generarEntrenamientosConcretos(YearMonth mes) {

        List<Entrenamiento> entrenamientos = entrenamientoRepository.findAllByVigenteTrue();
        EstadoActividad estadoProgramado = estadoEntrenamientoService.findByNombre("PROGRAMADO");
        if (estadoProgramado == null) {
            throw new RecursoNoEncontradoException(
                    "No está configurado el estado PROGRAMADO para entrenamientos.");
        }
        for (Entrenamiento entrenamiento : entrenamientos) {
            equipoService.validarEntrenadorAsignado(entrenamiento.getEquipo());
        }

        for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {

            LocalDate fecha = mes.atDay(dia);

            DiaSemana diaSemana = convertirDiaSemana(fecha.getDayOfWeek());

            for (Entrenamiento entrenamiento : entrenamientos) {

                if (entrenamiento.getDiaSemana() != diaSemana) {
                    continue;
                }

                boolean yaExiste = entrenamientoConcretoRepository
                        .existsByEntrenamiento_IdAndFecha(
                                entrenamiento.getId(),
                                fecha);

                if (yaExiste) {
                    continue;
                }

                validarHoraInicio(entrenamiento.getHoraInicio());

                EntrenamientoConcreto concreto = new EntrenamientoConcreto();

                concreto.setEntrenamiento(entrenamiento);
                concreto.setEquipo(entrenamiento.getEquipo());
                concreto.setIdInstalacionDeportiva(
                        entrenamiento.getIdInstalacionDeportivaPrevista());
                concreto.setFecha(fecha);
                concreto.setHoraInicio(entrenamiento.getHoraInicio());
                concreto.setHoraFin(entrenamiento.getHoraFin());
                concreto.setEstado(estadoProgramado);

                entrenamientoConcretoRepository.save(concreto);
            }
        }
    }

    private EntrenamientoConcreto findEntrenamientoConcreto(Integer id) {
        return entrenamientoConcretoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El entrenamiento concreto con ID " + id + " no existe."));
    }

    private EstadoActividad obtenerEstado(String nombre) {
        EstadoActividad estado = estadoEntrenamientoService.findByNombre(nombre);
        if (estado == null) {
            throw new RecursoNoEncontradoException(
                    "No está configurado el estado " + nombre + " para entrenamientos.");
        }
        return estado;
    }

    private InstalacionDeportivaDTO obtenerInstalacionPorId(Integer idInstalacion) {
        try {
            return agendasApiClient.obtenerInstalacionPorId(idInstalacion);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe una instalación deportiva registrada con el ID: " + idInstalacion);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de agendas: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
    }

    private boolean verificarDisponibilidadInstalacion(
            Integer idInstalacion,
            DiaSemana diaSemana,
            LocalTime horaInicio,
            LocalTime horaFin,
            Integer idDeporte) {
        try {
            return Boolean.TRUE.equals(agendasApiClient.verificarDisponibilidadInstalacion(
                    idInstalacion, diaSemana, horaInicio, horaFin, idDeporte));
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReglaDeNegocioException(ex.getMessage());
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de agendas: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
    }

    private void validarSuperposicion(EntrenamientoConcreto nuevo) {
        Integer equipoId = nuevo.getEquipo().getId();
        Integer instalacionId = nuevo.getIdInstalacionDeportiva();
        Integer entrenadorId = nuevo.getEquipo().getEntrenador() == null
                ? null
                : nuevo.getEquipo().getEntrenador().getId();

        for (EntrenamientoConcreto existente : entrenamientoConcretoRepository.findAll()) {
            String estado = existente.getEstado().getNombre();
            boolean ocupaHorario = "PROGRAMADO".equals(estado)
                    || "SUSPENDIDO".equals(estado)
                    || ("CANCELADO".equals(estado) && existente.isCancelacionReservaPendiente());
            if (Objects.equals(existente.getId(), nuevo.getId())
                    || !ocupaHorario
                    || !nuevo.getFecha().equals(existente.getFecha())) {
                continue;
            }

            Integer entrenadorExistenteId = existente.getEquipo().getEntrenador() == null
                    ? null
                    : existente.getEquipo().getEntrenador().getId();
            if (seSuperponen(nuevo.getHoraInicio(), nuevo.getHoraFin(),
                    existente.getHoraInicio(), existente.getHoraFin())
                    && (Objects.equals(equipoId, existente.getEquipo().getId())
                            || Objects.equals(instalacionId,
                                    existente.getIdInstalacionDeportiva())
                            || (entrenadorId != null && Objects.equals(entrenadorId, entrenadorExistenteId)))) {
                throw new ReglaDeNegocioException(
                        "El entrenamiento concreto se superpone con otra actividad que ocupa el horario.");
            }
        }

        for (Partido partido : partidoRepository.findAll()) {
            String estado = partido.getEstado().getNombre();
            boolean ocupaHorario = "PROGRAMADO".equals(estado)
                    || "SUSPENDIDO".equals(estado)
                    || ("CANCELADO".equals(estado) && partido.isCancelacionReservaPendiente());
            if (!ocupaHorario
                    || !nuevo.getFecha().equals(partido.getFecha())) {
                continue;
            }

            Integer entrenadorPartidoId = partido.getEquipo().getEntrenador() == null
                    ? null
                    : partido.getEquipo().getEntrenador().getId();
            boolean mismaInstalacion = partido.getIdInstalacionDeportivaPrevista() != null
                    && Objects.equals(instalacionId, partido.getIdInstalacionDeportivaPrevista());
            boolean mismoEquipo = Objects.equals(equipoId, partido.getEquipo().getId());
            if (seSuperponen(nuevo.getHoraInicio(), nuevo.getHoraFin(),
                    partido.getHoraInicio(), partido.getHoraFin())
                    && (mismaInstalacion || mismoEquipo
                            || (entrenadorId != null && Objects.equals(entrenadorId, entrenadorPartidoId)))) {
                throw new ReglaDeNegocioException(
                        "El entrenamiento concreto se superpone con un partido que ocupa el horario.");
            }
        }

        DiaSemana diaSemana = convertirDiaSemana(nuevo.getFecha().getDayOfWeek());
        Integer entrenamientoOrigenId = nuevo.getEntrenamiento() == null
                ? null
                : nuevo.getEntrenamiento().getId();
        for (Entrenamiento recurrente : entrenamientoRepository.findAllByVigenteTrue()) {
            if ((entrenamientoOrigenId != null
                    && Objects.equals(entrenamientoOrigenId, recurrente.getId()))
                    || recurrente.getDiaSemana() != diaSemana) {
                continue;
            }

            Integer entrenadorRecurrenteId = recurrente.getEquipo().getEntrenador() == null
                    ? null
                    : recurrente.getEquipo().getEntrenador().getId();
            boolean mismaInstalacion = Objects.equals(
                    instalacionId, recurrente.getIdInstalacionDeportivaPrevista());
            boolean mismoEquipo = Objects.equals(equipoId, recurrente.getEquipo().getId());
            if (seSuperponen(nuevo.getHoraInicio(), nuevo.getHoraFin(),
                    recurrente.getHoraInicio(), recurrente.getHoraFin())
                    && (mismaInstalacion || mismoEquipo
                            || (entrenadorId != null && Objects.equals(entrenadorId, entrenadorRecurrenteId)))) {
                throw new ReglaDeNegocioException(
                        "El entrenamiento concreto se superpone con otro entrenamiento recurrente vigente.");
            }
        }
    }

    private boolean seSuperponen(
            LocalTime inicioNuevo,
            LocalTime finNuevo,
            LocalTime inicioExistente,
            LocalTime finExistente) {
        return inicioNuevo.isBefore(finExistente) && finNuevo.isAfter(inicioExistente);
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

    public List<EntrenamientoConcretoDTO> getEntrenamientosConcretosByEquipo(Integer idEquipo) {

        if (idEquipo == null || !equipoRepository.existsById(idEquipo)) {
            throw new RecursoNoEncontradoException(
                    "No existe un equipo registrado con el ID: " + idEquipo);
        }

        return entrenamientoConcretoRepository.findByEquipo_Id(idEquipo).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<EntrenamientoConcretoDTO> getEntrenamientosConcretos() {
        Map<Integer, InstalacionDeportivaDTO> instalacionesPorId = new HashMap<>();
        return entrenamientoConcretoRepository.findAll().stream()
                .map(concreto -> toDTO(concreto, instalacionesPorId))
                .sorted(Comparator.comparing(EntrenamientoConcretoDTO::getFecha))
                .toList();
    }

    public EntrenamientoConcretoDTO getEntrenamientoConcretoById(Integer id) {

        if (!entrenamientoConcretoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException(
                    "No existe un entrenamiento concreto registrado con el ID: " + id);
        }

        if (id == null) {
            throw new ReglaDeNegocioException("El ID del entrenamiento concreto no puede ser nulo.");
        }

        if (id <= 0) {
            throw new ReglaDeNegocioException("El ID del entrenamiento concreto debe ser un número positivo.");
        }
        EntrenamientoConcreto concreto = findEntrenamientoConcreto(id);
        return toDTO(concreto);
    }

    private EntrenamientoConcretoDTO toDTO(
            EntrenamientoConcreto concreto,
            Map<Integer, InstalacionDeportivaDTO> instalacionesPorId) {
        Integer idInstalacion = concreto.getIdInstalacionDeportiva();
        if (!instalacionesPorId.containsKey(idInstalacion)) {
            instalacionesPorId.put(idInstalacion, obtenerInstalacionPorId(idInstalacion));
        }
        InstalacionDeportivaDTO instalacion = instalacionesPorId.get(idInstalacion);
        Equipo equipo = concreto.getEquipo();

        return new EntrenamientoConcretoDTO(
                concreto.getId(),
                concreto.getFecha(),
                concreto.getHoraInicio(),
                concreto.getHoraFin(),
                equipo.getGenero().name(),
                equipo.getCategoriaEdad().getNombre(),
                equipo.getDeporte().getNombre(),
                instalacion.getNombre(),
                concreto.getEstado().getNombre(),
                motivosClima(concreto.isSuspendidoPorClima(), concreto.getMotivos()));
    }

    private EntrenamientoConcretoDTO toDTO(EntrenamientoConcreto concreto) {
        return toDTO(concreto, obtenerInstalacionPorId(concreto.getIdInstalacionDeportiva()));
    }

    private EntrenamientoConcretoDTO toDTO(
            EntrenamientoConcreto concreto,
            InstalacionDeportivaDTO instalacion) {
        Equipo equipo = concreto.getEquipo();
        return new EntrenamientoConcretoDTO(
                concreto.getId(),
                concreto.getFecha(),
                concreto.getHoraInicio(),
                concreto.getHoraFin(),
                equipo.getGenero().name(),
                equipo.getCategoriaEdad().getNombre(),
                equipo.getDeporte().getNombre(),
                instalacion.getNombre(),
                concreto.getEstado().getNombre(),
                motivosClima(concreto.isSuspendidoPorClima(), concreto.getMotivos()));
    }

    private List<String> motivosClima(boolean suspendidoPorClima, List<String> motivos) {
        return motivos != null && (suspendidoPorClima || !motivos.isEmpty()) ? motivos : List.of();
    }

    @Transactional
    public EntrenamientoConcretoDTO createEntrenamientoConcretoExtra(EntrenamientoConcretoAltaDTO entrenamientoExtra) {
        validarEntrenamientoExtra(entrenamientoExtra);

        LocalDate fecha = entrenamientoExtra.getFecha();
        LocalTime horaInicio = entrenamientoExtra.getHoraInicio();
        LocalTime horaFin = entrenamientoExtra.getHoraFin();
        Integer idEquipo = entrenamientoExtra.getIdEquipo();
        Integer idInstalacion = entrenamientoExtra.getIdInstalacion();

        Equipo equipo = equipoService.findById(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un equipo activo registrado con el ID: " + idEquipo));

        equipoService.validarEntrenadorAsignado(equipo);
        InstalacionDeportivaDTO instalacion = obtenerInstalacionPorId(idInstalacion);

        EntrenamientoConcreto concreto = new EntrenamientoConcreto();
        concreto.setEquipo(equipo);
        concreto.setIdInstalacionDeportiva(idInstalacion);
        concreto.setFecha(fecha);
        concreto.setHoraInicio(horaInicio);
        concreto.setHoraFin(horaFin);
        concreto.setEstado(obtenerEstado("PROGRAMADO"));
        validarSuperposicion(concreto);

        concreto = entrenamientoConcretoRepository.save(concreto);
        EntrenamientoConcretoDTO respuesta = toDTO(concreto, instalacion);

        enviarEntrenamientoAgenda(idInstalacion, fecha, horaInicio, horaFin, concreto, equipo.getDeporte().getId());

        return respuesta;
    }

    private void validarEntrenamientoExtra(EntrenamientoConcretoAltaDTO entrenamientoExtra) {
        if (entrenamientoExtra == null) {
            throw new ReglaDeNegocioException("Los datos del entrenamiento extra son obligatorios.");
        }

        if (entrenamientoExtra.getFecha() == null
                || entrenamientoExtra.getHoraInicio() == null
                || entrenamientoExtra.getHoraFin() == null
                || entrenamientoExtra.getIdEquipo() == null
                || entrenamientoExtra.getIdInstalacion() == null) {
            throw new ReglaDeNegocioException("La fecha, el horario, el equipo y la instalación son obligatorios.");
        }

        LocalDateTime fechaHoraInicio = LocalDateTime.of(
                entrenamientoExtra.getFecha(), entrenamientoExtra.getHoraInicio());
        if (!fechaHoraInicio.isAfter(LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba")))) {
            throw new ReglaDeNegocioException(
                    "La fecha y hora de inicio del entrenamiento deben ser futuras.");
        }

        if (entrenamientoExtra.getIdEquipo() <= 0 || entrenamientoExtra.getIdInstalacion() <= 0) {
            throw new ReglaDeNegocioException("Los IDs del equipo y de la instalación deben ser positivos.");
        }

        validarHoraInicio(entrenamientoExtra.getHoraInicio());

        if (!entrenamientoExtra.getHoraFin().isAfter(entrenamientoExtra.getHoraInicio())) {
            throw new ReglaDeNegocioException("La hora de fin debe ser posterior a la hora de inicio.");
        }

        long duracion = Duration.between(
                entrenamientoExtra.getHoraInicio(), entrenamientoExtra.getHoraFin()).toMinutes();
        if (duracion % 30 != 0) {
            throw new ReglaDeNegocioException(
                    "La duración del entrenamiento debe ser múltiplo de 30 minutos.");
        }
    }

    private void validarHoraInicio(LocalTime horaInicio) {
        if (horaInicio == null
                || horaInicio.getMinute() % 30 != 0
                || horaInicio.getSecond() != 0
                || horaInicio.getNano() != 0) {
            throw new ReglaDeNegocioException(
                    "La hora de inicio debe ser múltiplo de 30 minutos (minuto 00 o 30).");
        }
    }

    public void enviarEntrenamientoAgenda(Integer idInstalacion, LocalDate fecha, LocalTime horaInicio,
            LocalTime horaFin, EntrenamientoConcreto concreto, Integer idDeporte) {
        try {
            agendasApiClient.enviarEntrenamientoAgenda(
                    idInstalacion, fecha, horaInicio, horaFin, concreto.getId(), idDeporte);
        } catch (HttpClientErrorException ex) {
            throw new ReglaDeNegocioException(ex.getMessage());
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException(
                    "No se pudo registrar el entrenamiento en el servicio de agendas: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No se pudo conectar con el servicio de agendas para registrar el entrenamiento: "
                            + ex.getMessage());
        }
    }

    @Transactional
    public EntrenamientoConcretoDTO updateEntrenamientoConcreto(Integer id,
            EntrenamientoConcretoAltaDTO entrenamientoExtraDTO) {
        if (id == null || id <= 0) {
            throw new ReglaDeNegocioException("El ID del entrenamiento concreto debe ser positivo.");
        }


        EntrenamientoConcreto concreto = findEntrenamientoConcreto(id);
        if (!concreto.getEstado().getNombre().equals("PROGRAMADO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden modificar entrenamientos concretos en estado 'PROGRAMADO'.");
        }
        validarEntrenamientoExtra(entrenamientoExtraDTO);

        Equipo equipo = equipoService.findById(entrenamientoExtraDTO.getIdEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe un equipo activo registrado con el ID: "
                                + entrenamientoExtraDTO.getIdEquipo()));
        equipoService.validarEntrenadorAsignado(equipo);

        Integer idInstalacion = entrenamientoExtraDTO.getIdInstalacion();
        concreto.setEquipo(equipo);
        concreto.setIdInstalacionDeportiva(idInstalacion);
        concreto.setFecha(entrenamientoExtraDTO.getFecha());
        concreto.setHoraInicio(entrenamientoExtraDTO.getHoraInicio());
        concreto.setHoraFin(entrenamientoExtraDTO.getHoraFin());
        concreto.setControlClimatico4hRealizado(false);
        concreto.setControlClimatico1hRealizado(false);
        validarSuperposicion(concreto);

        InstalacionDeportivaDTO instalacion = obtenerInstalacionPorId(idInstalacion);
        DiaSemana diaSemana = convertirDiaSemana(concreto.getFecha().getDayOfWeek());
        if (!verificarDisponibilidadInstalacion(
                idInstalacion,
                diaSemana,
                concreto.getHoraInicio(),
                concreto.getHoraFin(),
                equipo.getDeporte().getId())) {
            throw new ReglaDeNegocioException("La instalación deportiva no está disponible en el horario solicitado.");
        }

        enviarEntrenamientoAgenda(
                idInstalacion,
                concreto.getFecha(),
                concreto.getHoraInicio(),
                concreto.getHoraFin(),
                concreto,
                equipo.getDeporte().getId());

        concreto = entrenamientoConcretoRepository.save(concreto);
        return toDTO(concreto, instalacion);
    }

    public List<EntrenamientoConcreto> obtenerEntrenamientosProximos(
            LocalDateTime inicio, LocalDateTime fin) {

        return entrenamientoConcretoRepository.findAll().stream()
                .filter(entrenamiento -> {
                    LocalDateTime fechaHoraInicio = LocalDateTime.of(
                            entrenamiento.getFecha(),
                            entrenamiento.getHoraInicio());

                    return !fechaHoraInicio.isBefore(inicio)
                            && !fechaHoraInicio.isAfter(fin);
                })
                .toList();
    }

    public void suspenderPorClima(EntrenamientoConcreto entrenamiento, List<String> motivos) {

        EstadoActividad estadoSuspendido = estadoEntrenamientoService.findByNombre("SUSPENDIDO");
        if (estadoSuspendido == null) {
            throw new RecursoNoEncontradoException("No se encontró el estado SUSPENDIDO");
        }

        entrenamiento.setEstado(estadoSuspendido);
        entrenamiento.setSuspendidoPorClima(true);
        entrenamiento.setMotivos(motivos);

        entrenamientoConcretoRepository.save(entrenamiento);
    }

    public void registrarControlClimatico4h(EntrenamientoConcreto entrenamiento) {

        entrenamiento.setControlClimatico4hRealizado(true);
        entrenamientoConcretoRepository.save(entrenamiento);
    }

    public void cancelarPorClima(EntrenamientoConcreto entrenamiento, List<String> motivos) {

        EstadoActividad estadoCancelado = estadoEntrenamientoService.findByNombre("CANCELADO");
        if (estadoCancelado == null) {
            throw new RecursoNoEncontradoException("No se encontró el estado CANCELADO");
        }

        entrenamiento.setEstado(estadoCancelado);
        entrenamiento.setSuspendidoPorClima(false);
        entrenamiento.setMotivos(motivos);
        entrenamiento.setCancelacionReservaPendiente(true);

        entrenamientoConcretoRepository.save(entrenamiento);

        intentarCancelarReservaEntrenamiento(entrenamiento);
    }

    public void intentarCancelarReservaEntrenamiento(EntrenamientoConcreto entrenamiento) {

        if (!entrenamiento.isCancelacionReservaPendiente()) {
            return;
        }

        cancelarTurnoEntrenamientoAgenda(entrenamiento);

        entrenamiento.setCancelacionReservaPendiente(false);
        entrenamientoConcretoRepository.save(entrenamiento);
    }

    public void reactivarPorClima(EntrenamientoConcreto entrenamiento) {

        if (!entrenamiento.isSuspendidoPorClima()
                || !"SUSPENDIDO".equals(entrenamiento.getEstado().getNombre())) {
            return;
        }

        EstadoActividad estadoProgramado = estadoEntrenamientoService.findByNombre("PROGRAMADO");
        if (estadoProgramado == null) {
            throw new RecursoNoEncontradoException("No se encontró el estado PROGRAMADO");
        }

        entrenamiento.setEstado(estadoProgramado);
        entrenamiento.setSuspendidoPorClima(false);
        entrenamiento.setMotivos(new ArrayList<>());
        entrenamiento.setControlClimatico4hRealizado(false);
        entrenamiento.setControlClimatico1hRealizado(false);

        entrenamientoConcretoRepository.save(entrenamiento);
    }

    public void registrarControlClimatico1h(EntrenamientoConcreto entrenamiento) {

        entrenamiento.setControlClimatico1hRealizado(true);
        entrenamientoConcretoRepository.save(entrenamiento);
    }

    public void cancelarTurnoEntrenamientoAgenda(EntrenamientoConcreto entrenamiento) {
        try {
            agendasApiClient.cancelarTurnoEntrenamientoAgenda(entrenamiento.getIdInstalacionDeportiva(),
                    entrenamiento.getId());
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No se encontró el turno de entrenamiento en la agenda para cancelar.");
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException(
                    "Error al comunicarse con el servicio de agendas para cancelar el turno: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No se pudo conectar con el servicio de agendas para cancelar el turno: " + ex.getMessage());
        }
    }

    public void liberarTurnoEntrenamientoAgenda(EntrenamientoConcreto entrenamiento) {
        try {
            agendasApiClient.liberarTurnoEntrenamientoAgenda(entrenamiento.getIdInstalacionDeportiva(),
                    entrenamiento.getId());
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No se encontró el turno de entrenamiento en la agenda para liberar.");
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException(
                    "Error al comunicarse con el servicio de agendas para liberar el turno: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No se pudo conectar con el servicio de agendas para liberar el turno: " + ex.getMessage());
        }
    }

    public List<EntrenamientoConcreto> obtenerEntrenamientosConCancelacionPendiente() {
        return entrenamientoConcretoRepository.findByCancelacionReservaPendienteTrue();
    }

    public List<EntrenamientoConcretoDTO> getEntrenamientosConcretosBySocio(Integer idSocio) {
        if (idSocio == null || idSocio <= 0) {
            throw new ReglaDeNegocioException("El ID del socio debe ser un número positivo.");
        }

        SocioConvocatoriaDTO socio = obtenerSocioParaConvocarPorId(idSocio);
        if (socio == null || socio.getPuedeEntrenamiento() == null) {
            throw new ServicioExternoException(
                    "El servicio de socios devolvió un estado de entrenamiento incompleto para el socio con ID: "
                            + idSocio);
        }

        if (!Boolean.TRUE.equals(socio.getPuedeEntrenamiento())) {
            throw new ReglaDeNegocioException(
                    "El socio con ID: " + idSocio + " no tiene permitido participar en entrenamientos.");
        }

        Equipo equipo = participanteService.findEquipoByIdSocio(idSocio);

        return entrenamientoConcretoRepository.findByEquipo_Id(equipo.getId()).stream()
                .map(this::toDTO)
                .toList();
    }

    public SocioDTO obtenerSocioPorId(Integer idSocio) {
        try {
            return sociosApiClient.obtenerSocioPorId(idSocio);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe un socio registrado con el ID: " + idSocio);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de socios: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de socios: " + ex.getMessage());
        }
    }

    public SocioConvocatoriaDTO obtenerSocioParaConvocarPorId(Integer idSocio) {
        try {
            return sociosApiClient.obtenerSocioParaConvocarPorId(idSocio);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe un socio registrado con el ID: " + idSocio);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de socios: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de socios: " + ex.getMessage());
        }
    }

    public List<EntrenamientoConcretoDTO> getProximosEntrenamientosConcretosBySocio(Integer idSocio) {
        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba"));

        return getEntrenamientosConcretosBySocio(idSocio).stream()
                .filter(entrenamiento -> "PROGRAMADO".equals(entrenamiento.getEstado()))
                .filter(entrenamiento -> {
                    LocalDateTime fechaHoraInicio = LocalDateTime.of(
                            entrenamiento.getFecha(),
                            entrenamiento.getHoraInicio());
                    return fechaHoraInicio.isAfter(ahora);
                })
                .sorted(Comparator.comparing(
                        (EntrenamientoConcretoDTO entrenamiento) -> entrenamiento.getFecha())
                        .thenComparing(entrenamiento -> entrenamiento.getHoraInicio()))
                .toList();
    }
}