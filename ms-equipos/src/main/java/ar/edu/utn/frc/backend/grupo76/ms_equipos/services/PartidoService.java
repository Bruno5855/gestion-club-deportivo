package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.AgendasApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.PartidoAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.PartidoReprogramacionDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.ResultadoPartidoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.InstalacionDeportivaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.PartidoAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.PartidoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.PartidoSocioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.ReportePartidoDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.DiaSemana;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Entrenamiento;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EntrenamientoConcreto;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Equipo;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EstadoActividad;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Partido;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EntrenamientoConcretoRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.PartidoRepository;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class PartidoService {
    private final PartidoRepository partidoRepository;
    private final EntrenamientoConcretoRepository entrenamientoConcretoRepository;
    private final ParticipanteService participanteService;
    private final ConvocatoriaService convocatoriaService;
    private final EquipoService equipoService;
    private final EstadoActividadService estadoPartidoService;
    private final AgendasApiClient agendasApiClient;

    public PartidoService(
            PartidoRepository partidoRepository,
            EntrenamientoConcretoRepository entrenamientoConcretoRepository,
            ParticipanteService participanteService,
            ConvocatoriaService convocatoriaService,
            EquipoService equipoService,
            EstadoActividadService estadoPartidoService,
            AgendasApiClient agendasApiClient) {
        this.partidoRepository = partidoRepository;
        this.entrenamientoConcretoRepository = entrenamientoConcretoRepository;
        this.participanteService = participanteService;
        this.convocatoriaService = convocatoriaService;
        this.equipoService = equipoService;
        this.estadoPartidoService = estadoPartidoService;
        this.agendasApiClient = agendasApiClient;
    }

    public List<Partido> findAll() {
        return partidoRepository.findAll();
    }

    public Optional<Partido> findById(Integer id) {
        return partidoRepository.findById(id);
    }

    public Partido save(Partido partido) {
        return partidoRepository.save(partido);
    }

    public void deleteById(Integer id) {
        partidoRepository.deleteById(id);
    }

    public List<PartidoSocioDTO> getPartidosBySocioId(int idSocio) {

        if (idSocio <= 0) {
            throw new ReglaDeNegocioException("El ID del socio debe ser un número positivo.");
        }

        Equipo equipo = participanteService.findEquipoByIdSocio(idSocio);

        List<Partido> partidos = partidoRepository.findByEquipoId(equipo.getId());

        Set<Integer> partidosConvocados = new HashSet<>(
                convocatoriaService.findPartidoIdsBySocioIdAndEquipoId(
                        idSocio, equipo.getId()));

        return partidos.stream()
                .map(partido -> new PartidoSocioDTO(
                        partido.getId(),
                        partido.getFecha(),
                        partido.getHoraInicio(),
                        partido.getHoraFin(),
                        partido.getRival(),
                        partido.isEsLocal(),
                        partido.getNombreEstado(),
                        partidosConvocados.contains(partido.getId()),
                        equipo.getNombre(),
                        partido.getResultadoPropio(),
                        partido.getResultadoRival(),
                        motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos())))
                .toList();
    }

    public boolean existsById(int id) {
        return partidoRepository.existsById(id);
    }

    public List<PartidoAgendaDTO> getPartidosAgenda() {
        return partidoRepository.findAll()
                .stream()
                .filter(partido -> {
                    String estado = partido.getNombreEstado();
                    return ("PROGRAMADO".equals(estado) || "SUSPENDIDO".equals(estado))
                            && partido.isEsLocal()
                            && !partido.getFecha().isBefore(LocalDate.now(ZoneId.of("America/Argentina/Cordoba")));
                })
                .map(partido -> new PartidoAgendaDTO(
                        partido.getId(),
                        partido.getFecha(),
                        partido.getHoraInicio(),
                        partido.getHoraFin(),
                        partido.getIdInstalacionDeportivaPrevista()))
                .toList();
    }

    @Transactional
    public PartidoDTO createPartido(PartidoAltaDTO partidoAltaDTO) {

        if (partidoAltaDTO == null) {
            throw new ReglaDeNegocioException("Los datos del partido son obligatorios.");
        }

        if (partidoAltaDTO.getFecha() == null) {
            throw new ReglaDeNegocioException("La fecha del partido es obligatoria.");
        }

        LocalDate hoy = LocalDate.now(ZoneId.of("America/Argentina/Cordoba"));
        boolean esMesSiguiente = YearMonth.from(partidoAltaDTO.getFecha())
                .equals(YearMonth.from(hoy).plusMonths(1));
        if (hoy.getDayOfMonth() > 19 && esMesSiguiente) {
            throw new ReglaDeNegocioException(
                    "Los partidos del mes siguiente solo se pueden crear hasta el día 19 del mes actual.");
        }

        validarHoraInicio(partidoAltaDTO.getHoraInicio());

        if (!partidoAltaDTO.getHoraFin().isAfter(partidoAltaDTO.getHoraInicio())) {
            throw new ReglaDeNegocioException("La hora de fin debe ser posterior a la hora de inicio.");
        }

        validarDuracion(partidoAltaDTO.getHoraInicio(), partidoAltaDTO.getHoraFin());

        Integer instalacion = partidoAltaDTO.getIdInstalacionDeportivaPrevista();

        if (Boolean.TRUE.equals(partidoAltaDTO.getEsLocal())) {
            if (instalacion == null) {
                throw new ReglaDeNegocioException(
                        "Se debe asignar una instalación deportiva prevista si el partido es local.");
            }
            if (!verificarExisteInstalacion(instalacion)) {
                throw new RecursoNoEncontradoException(
                        "La instalación deportiva no se encuentra registrada.");
            }
        } else if (instalacion != null) {
            throw new ReglaDeNegocioException(
                    "No se puede asignar una instalación deportiva prevista si el partido no es local.");
        }

        if (!partidoAltaDTO.getEsLocal()) {
            instalacion = null;
        }

        Equipo equipo = equipoService.findById(partidoAltaDTO.getIdEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("El equipo no existe."));

        DiaSemana diaSemana = convertirDiaSemana(partidoAltaDTO.getFecha().getDayOfWeek());
        if (instalacion != null && !verificarDisponibilidadInstalacion(
                instalacion,
                diaSemana,
                partidoAltaDTO.getHoraInicio(),
                partidoAltaDTO.getHoraFin(),
                equipo.getDeporte().getId())) {
            throw new ReglaDeNegocioException("La instalación deportiva no está disponible en el horario solicitado.");
        }

        Partido partido = new Partido();

        partido.setFecha(partidoAltaDTO.getFecha());
        partido.setHoraInicio(partidoAltaDTO.getHoraInicio());
        partido.setHoraFin(partidoAltaDTO.getHoraFin());
        partido.setEsLocal(partidoAltaDTO.getEsLocal());
        partido.setRival(partidoAltaDTO.getRival().trim());

        equipo.agregarPartido(partido);

        EstadoActividad estadoProgramado = estadoPartidoService.findByNombre("PROGRAMADO");

        if (estadoProgramado == null) {
            throw new RecursoNoEncontradoException("No está configurado el estado 'PROGRAMADO'.");
        }

        partido.setEstado(estadoProgramado);

        partido.setIdInstalacionDeportivaPrevista(
                instalacion);

        validarSuperposicion(partido);

        partidoRepository.save(partido);

        return new PartidoDTO(
                partido.getId(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.isEsLocal(),
                partido.getRival(),
                partido.getResultadoPropio(),
                partido.getResultadoRival(),
                partido.getNombreEstado(),
                motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                partido.getEquipo().getNombre(),
                obtenerNombreInstalacion(partido));
    }

    private void validarSuperposicion(Partido nuevo) {

        LocalTime horaInicioNueva = nuevo.getHoraInicio();
        LocalTime horaFinNueva = nuevo.getHoraFin();
        Integer equipoId = nuevo.getEquipo().getId();
        Integer instalacionId = nuevo.getIdInstalacionDeportivaPrevista();
        Integer entrenadorId = nuevo.getEquipo().getEntrenador() == null
                ? null
                : nuevo.getEquipo().getEntrenador().getId();

        List<Partido> partidos = partidoRepository.findAll();

        for (Partido existente : partidos) {
            if (nuevo.getId() != null && nuevo.getId().equals(existente.getId())) {
                continue;
            }

            String estado = existente.getEstado().getNombre();
            boolean ocupaHorario = "PROGRAMADO".equals(estado)
                    || "SUSPENDIDO".equals(estado)
                    || ("CANCELADO".equals(estado) && existente.isCancelacionReservaPendiente());
            if (!ocupaHorario || !nuevo.getFecha().equals(existente.getFecha())) {
                continue;
            }

            Integer entrenadorExistenteId = existente.getEquipo().getEntrenador() == null
                    ? null
                    : existente.getEquipo().getEntrenador().getId();
            boolean mismaInstalacion = instalacionId != null
                    && Objects.equals(instalacionId, existente.getIdInstalacionDeportivaPrevista());
            boolean mismoEquipo = Objects.equals(equipoId, existente.getEquipo().getId());
            boolean mismoEntrenador = entrenadorId != null
                    && Objects.equals(entrenadorId, entrenadorExistenteId);
            boolean seSuperponen = horaInicioNueva.isBefore(existente.getHoraFin())
                    && horaFinNueva.isAfter(existente.getHoraInicio());

            if (seSuperponen && (mismaInstalacion || mismoEquipo || mismoEntrenador)) {
                throw new ReglaDeNegocioException(
                        "El partido se superpone con otra actividad que ocupa el horario.");
            }
        }

        for (EntrenamientoConcreto existente : entrenamientoConcretoRepository.findAll()) {
            String estado = existente.getEstado().getNombre();
            boolean ocupaHorario = "PROGRAMADO".equals(estado)
                    || "SUSPENDIDO".equals(estado)
                    || ("CANCELADO".equals(estado) && existente.isCancelacionReservaPendiente());
            if (!ocupaHorario || !nuevo.getFecha().equals(existente.getFecha())) {
                continue;
            }

            Integer entrenadorExistenteId = existente.getEquipo().getEntrenador() == null
                    ? null
                    : existente.getEquipo().getEntrenador().getId();
            boolean mismaInstalacion = instalacionId != null
                    && Objects.equals(instalacionId, existente.getIdInstalacionDeportiva());
            boolean mismoEquipo = Objects.equals(equipoId, existente.getEquipo().getId());
            boolean mismoEntrenador = entrenadorId != null
                    && Objects.equals(entrenadorId, entrenadorExistenteId);
            boolean seSuperponen = horaInicioNueva.isBefore(existente.getHoraFin())
                    && horaFinNueva.isAfter(existente.getHoraInicio());

            if (seSuperponen && (mismaInstalacion || mismoEquipo || mismoEntrenador)) {
                throw new ReglaDeNegocioException(
                        "El partido se superpone con un entrenamiento concreto que ocupa el horario.");
            }
        }

        List<Entrenamiento> entrenamientos = equipoService.findAllEntrenamientosVigentes();

        for (Entrenamiento existente : entrenamientos) {
            if (!convertirDiaSemana(nuevo.getFecha().getDayOfWeek()).equals(existente.getDiaSemana())) {
                continue;
            }

            Integer entrenadorExistenteId = existente.getEquipo().getEntrenador() == null
                    ? null
                    : existente.getEquipo().getEntrenador().getId();
            boolean mismaInstalacion = instalacionId != null
                    && Objects.equals(instalacionId, existente.getIdInstalacionDeportivaPrevista());
            boolean mismoEquipo = Objects.equals(equipoId, existente.getEquipo().getId());
            boolean mismoEntrenador = entrenadorId != null
                    && Objects.equals(entrenadorId, entrenadorExistenteId);
            boolean seSuperponen = horaInicioNueva.isBefore(existente.getHoraFin())
                    && horaFinNueva.isAfter(existente.getHoraInicio());

            if (seSuperponen && (mismaInstalacion || mismoEquipo || mismoEntrenador)) {
                throw new ReglaDeNegocioException(
                        "El partido se superpone con un entrenamiento recurrente vigente.");
            }
        }
    }

    public boolean verificarExisteInstalacion(int idInstalacion) {
        try {
            return agendasApiClient.obtenerInstalacionPorId(idInstalacion) != null;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe una instalación deportiva registrada con el ID: " + idInstalacion);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de agendas: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
    }

    @Transactional
    public PartidoDTO registerResultado(Integer idPartido, ResultadoPartidoDTO resultado) {

        if (resultado == null) {
            throw new ReglaDeNegocioException("Los datos del resultado son obligatorios.");
        }


        Partido partido = partidoRepository.findById(idPartido)
                .orElseThrow(() -> new RecursoNoEncontradoException("El partido no existe."));

        if (!partido.getEstado().getNombre().equals("PROGRAMADO")) {
            throw new ReglaDeNegocioException(
                    "El resultado solo puede registrarse para partidos en estado 'PROGRAMADO'.");
        }

        EstadoActividad estadoRealizado = estadoPartidoService.findByNombre("REALIZADO");
        if (estadoRealizado == null) {
            throw new RecursoNoEncontradoException("No está configurado el estado 'REALIZADO'.");
        }

        partido.setResultadoPropio(resultado.getResultadoPropio());
        partido.setResultadoRival(resultado.getResultadoRival());
        partido.setEstado(estadoRealizado);
        partido.setSuspendidoPorClima(false);
        partido.setMotivos(new ArrayList<>());
        partidoRepository.save(partido);

        return new PartidoDTO(
                partido.getId(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.isEsLocal(),
                partido.getRival(),
                partido.getResultadoPropio(),
                partido.getResultadoRival(),
                partido.getEstado().getNombre(),
                motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                partido.getEquipo().getNombre(),
                obtenerNombreInstalacion(partido));
    }

    public Boolean verificarDisponibilidadInstalacion(Integer idInstalacion, DiaSemana diaSemana, LocalTime horaInicio,
            LocalTime horaFin, Integer idDeporte) {
        try {
            return agendasApiClient.verificarDisponibilidadInstalacion(idInstalacion, diaSemana, horaInicio, horaFin,
                    idDeporte);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReglaDeNegocioException("No esta disponible la instalación deportiva: "
                    + agendasApiClient.obtenerInstalacionPorId(idInstalacion).getNombre() + ", en el rango horario: "
                    + horaInicio + " - " + horaFin);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException(ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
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

    public List<PartidoDTO> getAllPartidos() {
        List<Partido> partidos = partidoRepository.findAll();
        Map<Integer, String> nombresInstalaciones = new HashMap<>();

        for (Partido partido : partidos) {
            Integer idInstalacionPartido = partido.getIdInstalacionDeportivaPrevista();

            if (idInstalacionPartido != null && !nombresInstalaciones.containsKey(idInstalacionPartido)) {
                nombresInstalaciones.put(
                        idInstalacionPartido,
                        obtenerInstalacionPorId(idInstalacionPartido).getNombre());
            }
        }

        return partidos.stream()
                .map(partido -> new PartidoDTO(
                        partido.getId(),
                        partido.getFecha(),
                        partido.getHoraInicio(),
                        partido.getHoraFin(),
                        partido.isEsLocal(),
                        partido.getRival(),
                        partido.getResultadoPropio(),
                        partido.getResultadoRival(),
                        partido.getEstado().getNombre(),
                        motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                        partido.getEquipo().getNombre(),
                        nombresInstalaciones.get(partido.getIdInstalacionDeportivaPrevista())))
                .toList();
    }

    public PartidoDTO getPartidoById(Integer id) {
        Partido partido = partidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El partido con ID " + id + " no existe."));

        return new PartidoDTO(
                partido.getId(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.isEsLocal(),
                partido.getRival(),
                partido.getResultadoPropio(),
                partido.getResultadoRival(),
                partido.getNombreEstado(),
                motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                partido.getEquipo().getNombre(),
                obtenerNombreInstalacion(partido));
    }

    @Transactional
    public PartidoDTO updatePartido(Integer id, PartidoAltaDTO partidoAltaDTO) {

        if (!partidoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("El partido con ID " + id + " no existe.");
        }

        validarHoraInicio(partidoAltaDTO.getHoraInicio());

        if (partidoAltaDTO.getHoraInicio().isAfter(partidoAltaDTO.getHoraFin())
                || partidoAltaDTO.getHoraInicio().equals(partidoAltaDTO.getHoraFin())) {
            throw new ReglaDeNegocioException("La hora de inicio debe ser anterior a la hora de fin.");
        }

        validarDuracion(partidoAltaDTO.getHoraInicio(), partidoAltaDTO.getHoraFin());

        Partido partido = findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El partido con ID " + id + " no existe."));

        if (!"PROGRAMADO".equals(partido.getEstado().getNombre())) {
            throw new ReglaDeNegocioException("Solo se pueden actualizar partidos en estado 'PROGRAMADO'.");
        }

        Integer instalacion = partidoAltaDTO.getIdInstalacionDeportivaPrevista();

        if (Boolean.TRUE.equals(partidoAltaDTO.getEsLocal())) {
            if (instalacion == null) {
                throw new ReglaDeNegocioException(
                        "Se debe asignar una instalación deportiva prevista si el partido es local.");
            }
            if (!verificarExisteInstalacion(instalacion)) {
                throw new RecursoNoEncontradoException(
                        "La instalación deportiva no se encuentra registrada.");
            }
        } else if (instalacion != null) {
            throw new ReglaDeNegocioException(
                    "No se puede asignar una instalación deportiva prevista si el partido no es local.");
        }

        partido.setFecha(partidoAltaDTO.getFecha());
        partido.setHoraInicio(partidoAltaDTO.getHoraInicio());
        partido.setHoraFin(partidoAltaDTO.getHoraFin());
        partido.setEsLocal(partidoAltaDTO.getEsLocal());
        partido.setRival(partidoAltaDTO.getRival());

        Equipo equipo = equipoService.findById(partidoAltaDTO.getIdEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("El equipo no existe."));

        if (instalacion != null
                && !verificarDisponibilidadInstalacion(
                        instalacion,
                        convertirDiaSemana(partidoAltaDTO.getFecha().getDayOfWeek()),
                        partidoAltaDTO.getHoraInicio(),
                        partidoAltaDTO.getHoraFin(),
                        equipo.getDeporte().getId())) {
            throw new ReglaDeNegocioException(
                    "La instalación deportiva no está disponible en el horario solicitado.");
        }

        partido.setEquipo(equipo);

        partido.setIdInstalacionDeportivaPrevista(partidoAltaDTO.getIdInstalacionDeportivaPrevista());

        validarSuperposicion(partido);

        partidoRepository.save(partido);

        return new PartidoDTO(
                partido.getId(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.isEsLocal(),
                partido.getRival(),
                partido.getResultadoPropio(),
                partido.getResultadoRival(),
                partido.getNombreEstado(),
                motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                partido.getEquipo().getNombre(),
                obtenerNombreInstalacion(partido));
    }

    @Transactional
    public PartidoDTO suspendPartido(Integer id) {

        Partido partido = findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El partido con ID " + id + " no existe."));

        if (!partido.getEstado().getNombre().equals("PROGRAMADO")) {
            throw new ReglaDeNegocioException("Solo se pueden suspender partidos en estado 'PROGRAMADO'.");
        }

        LocalDateTime fechaHoraFin = LocalDateTime.of(partido.getFecha(), partido.getHoraFin());
        if (!fechaHoraFin.isAfter(LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba")))) {
            throw new ReglaDeNegocioException("No se puede suspender un partido que ya finalizó.");
        }

        EstadoActividad estadoSuspendido = estadoPartidoService.findByNombre("SUSPENDIDO");
        if (estadoSuspendido == null) {
            throw new RecursoNoEncontradoException("No está configurado el estado 'SUSPENDIDO'.");
        }

        partido.setEstado(estadoSuspendido);
        partido.setSuspendidoPorClima(false);
        partido.setMotivos(new ArrayList<>());
        partidoRepository.save(partido);

        return new PartidoDTO(
                partido.getId(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.isEsLocal(),
                partido.getRival(),
                partido.getResultadoPropio(),
                partido.getResultadoRival(),
                partido.getNombreEstado(),
                motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                partido.getEquipo().getNombre(),
                obtenerNombreInstalacion(partido));
    }

    @Transactional(noRollbackFor = {ServicioExternoException.class, RecursoNoEncontradoException.class})
    public PartidoDTO cancelPartido(Integer id) {

        Partido partido = findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El partido con ID " + id + " no existe."));

        String estadoActual = partido.getEstado().getNombre();
        if (!estadoActual.equals("PROGRAMADO") && !estadoActual.equals("SUSPENDIDO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden cancelar partidos en estado 'PROGRAMADO' o 'SUSPENDIDO'.");
        }

        EstadoActividad estadoCancelado = estadoPartidoService.findByNombre("CANCELADO");
        if (estadoCancelado == null) {
            throw new RecursoNoEncontradoException("No está configurado el estado 'CANCELADO'.");
        }

        partido.setEstado(estadoCancelado);
        partido.setSuspendidoPorClima(false);
        partido.setMotivos(new ArrayList<>());
        partido.setCancelacionReservaPendiente(false);
        partidoRepository.save(partido);
        if (partido.getIdInstalacionDeportivaPrevista() != null) {
            liberarTurnoPartidoAgenda(partido);
        }

        return new PartidoDTO(
                partido.getId(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.isEsLocal(),
                partido.getRival(),
                partido.getResultadoPropio(),
                partido.getResultadoRival(),
                partido.getNombreEstado(),
                motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                partido.getEquipo().getNombre(),
                obtenerNombreInstalacion(partido));
    }

    @Transactional
    public PartidoDTO reschedulePartido(Integer id, PartidoReprogramacionDTO dto) {

        Partido partido = findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El partido con ID " + id + " no existe."));

        String estadoActual = partido.getEstado().getNombre();
        if (!estadoActual.equals("SUSPENDIDO") && !estadoActual.equals("CANCELADO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden reprogramar partidos en estado 'SUSPENDIDO' o 'CANCELADO'.");
        }
        if (partido.isCancelacionReservaPendiente()) {
            intentarCancelarReservaPartido(partido);
        }

        if (dto == null || dto.getFecha() == null || dto.getHoraInicio() == null || dto.getHoraFin() == null) {
            throw new ReglaDeNegocioException("La fecha y el horario para reprogramar son obligatorios.");
        }
        if (!dto.getFecha().isAfter(LocalDate.now(ZoneId.of("America/Argentina/Cordoba")))) {
            throw new ReglaDeNegocioException("La nueva fecha del partido debe ser futura.");
        }

        validarHoraInicio(dto.getHoraInicio());

        if (!dto.getHoraFin().isAfter(dto.getHoraInicio())) {
            throw new ReglaDeNegocioException("La hora de fin debe ser posterior a la hora de inicio.");
        }

        validarDuracion(dto.getHoraInicio(), dto.getHoraFin());

        Integer instalacion = partido.getIdInstalacionDeportivaPrevista();

        if (partido.isEsLocal()) {
            if (instalacion == null) {
                throw new ReglaDeNegocioException(
                        "Se debe asignar una instalación deportiva prevista si el partido es local.");
            }
            if (!verificarExisteInstalacion(instalacion)) {
                throw new RecursoNoEncontradoException(
                        "La instalación deportiva no se encuentra registrada.");
            }
        } else if (instalacion != null) {
            throw new ReglaDeNegocioException(
                    "No se puede asignar una instalación deportiva prevista si el partido no es local.");
        }

        Equipo equipo = partido.getEquipo();

        if (instalacion != null
                && !verificarDisponibilidadInstalacion(
                        instalacion,
                        convertirDiaSemana(dto.getFecha().getDayOfWeek()),
                        dto.getHoraInicio(),
                        dto.getHoraFin(),
                        equipo.getDeporte().getId())) {
            throw new ReglaDeNegocioException(
                    "La instalación deportiva no está disponible en el horario solicitado.");
        }

        partido.setFecha(dto.getFecha());
        partido.setHoraInicio(dto.getHoraInicio());
        partido.setHoraFin(dto.getHoraFin());

        EstadoActividad estadoProgramado = estadoPartidoService.findByNombre("PROGRAMADO");
        if (estadoProgramado == null) {
            throw new RecursoNoEncontradoException("No está configurado el estado 'PROGRAMADO'.");
        }
        partido.setEstado(estadoProgramado);
        partido.setSuspendidoPorClima(false);
        partido.setMotivos(new ArrayList<>());
        partido.setControlClimatico4hRealizado(false);
        partido.setControlClimatico1hRealizado(false);
        partido.setCancelacionReservaPendiente(false);

        validarSuperposicion(partido);

        partidoRepository.save(partido);

        return new PartidoDTO(
                partido.getId(),
                partido.getFecha(),
                partido.getHoraInicio(),
                partido.getHoraFin(),
                partido.isEsLocal(),
                partido.getRival(),
                partido.getResultadoPropio(),
                partido.getResultadoRival(),
                partido.getEstado().getNombre(),
                motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                partido.getEquipo().getNombre(),
                obtenerNombreInstalacion(partido));
    }

    private String obtenerNombreInstalacion(Partido partido) {
        Integer idInstalacion = partido.getIdInstalacionDeportivaPrevista();
        return idInstalacion == null ? null : obtenerInstalacionPorId(idInstalacion).getNombre();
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

    private void validarDuracion(LocalTime horaInicio, LocalTime horaFin) {
        long duracion = java.time.Duration.between(horaInicio, horaFin).toMinutes();
        if (duracion % 30 != 0) {
            throw new ReglaDeNegocioException("La duración del partido debe ser múltiplo de 30 minutos.");
        }
    }

    public InstalacionDeportivaDTO obtenerInstalacionPorId(Integer idInstalacion) {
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

    public List<PartidoDTO> getPartidosByEquipo(Integer idEquipo) {

        if (idEquipo <= 0) {
            throw new ReglaDeNegocioException("El ID del equipo debe ser un número positivo.");
        }

        Equipo equipo = equipoService.findByIdIncludingInactive(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException("El equipo con ID " + idEquipo + " no existe."));

        List<Partido> partidos = partidoRepository.findByEquipoId(equipo.getId());

        return partidos.stream()
                .map(partido -> new PartidoDTO(
                        partido.getId(),
                        partido.getFecha(),
                        partido.getHoraInicio(),
                        partido.getHoraFin(),
                        partido.isEsLocal(),
                        partido.getRival(),
                        partido.getResultadoPropio(),
                        partido.getResultadoRival(),
                        partido.getNombreEstado(),
                        motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                        equipo.getNombre(),
                        obtenerNombreInstalacion(partido)))
                .toList();

    }

    public List<Partido> obtenerPartidosProximos(LocalDateTime inicio, LocalDateTime fin) {

        return partidoRepository.findAll().stream()
                .filter(partido -> {
                    LocalDateTime fechaHoraInicio = LocalDateTime.of(
                            partido.getFecha(),
                            partido.getHoraInicio());

                    return !fechaHoraInicio.isBefore(inicio)
                            && !fechaHoraInicio.isAfter(fin);
                })
                .toList();
    }

    public void suspenderPorClima(Partido partido, List<String> motivos) {

        EstadoActividad estadoSuspendido = estadoPartidoService.findByNombre("SUSPENDIDO");
        if (estadoSuspendido == null) {
            throw new RecursoNoEncontradoException("No se encontró el estado SUSPENDIDO");
        }

        partido.setEstado(estadoSuspendido);
        partido.setSuspendidoPorClima(true);
        partido.setMotivos(motivos);

        partidoRepository.save(partido);
    }

    public void registrarControlClimatico4h(Partido partido) {

        partido.setControlClimatico4hRealizado(true);
        partidoRepository.save(partido);
    }

    public void cancelarPorClima(Partido partido, List<String> motivos) {

        EstadoActividad estadoCancelado = estadoPartidoService.findByNombre("CANCELADO");
        if (estadoCancelado == null) {
            throw new RecursoNoEncontradoException("No se encontró el estado CANCELADO");
        }

        partido.setEstado(estadoCancelado);
        partido.setSuspendidoPorClima(false);
        partido.setMotivos(motivos);
        partido.setCancelacionReservaPendiente(true);

        partidoRepository.save(partido);

        intentarCancelarReservaPartido(partido);
    }

    public void intentarCancelarReservaPartido(Partido partido) {

        if (!partido.isCancelacionReservaPendiente()) {
            return;
        }

        if (partido.getIdInstalacionDeportivaPrevista() != null) {
            cancelarTurnoPartidoAgenda(partido);
        }

        partido.setCancelacionReservaPendiente(false);
        partidoRepository.save(partido);
    }

    public void reactivarPorClima(Partido partido) {

        if (!partido.isSuspendidoPorClima()
                || !"SUSPENDIDO".equals(partido.getEstado().getNombre())) {
            return;
        }

        EstadoActividad estadoProgramado = estadoPartidoService.findByNombre("PROGRAMADO");
        if (estadoProgramado == null) {
            throw new RecursoNoEncontradoException("No se encontró el estado PROGRAMADO");
        }

        partido.setEstado(estadoProgramado);
        partido.setSuspendidoPorClima(false);
        partido.setMotivos(new ArrayList<>());
        partido.setControlClimatico4hRealizado(false);
        partido.setControlClimatico1hRealizado(false);

        partidoRepository.save(partido);
    }

    public void registrarControlClimatico1h(Partido partido) {

        partido.setControlClimatico1hRealizado(true);
        partidoRepository.save(partido);
    }

    public void cancelarTurnoPartidoAgenda(Partido partido) {
        try {
            agendasApiClient.cancelarTurnoPartidoAgenda(partido.getIdInstalacionDeportivaPrevista(), partido.getId());
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No se encontró la instalación deportiva con ID: " + partido.getIdInstalacionDeportivaPrevista());
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de agendas: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
    }

    private List<String> motivosClima(boolean suspendidoPorClima, List<String> motivos) {
        return motivos != null && (suspendidoPorClima || !motivos.isEmpty()) ? motivos : List.of();
    }

    public List<Partido> obtenerPartidosConCancelacionPendiente() {
        return partidoRepository.findByCancelacionReservaPendienteTrue();
    }

    public void liberarTurnoPartidoAgenda(Partido partido) {
        try {
            agendasApiClient.liberarTurnoPartidoAgenda(partido.getIdInstalacionDeportivaPrevista(),
                    partido.getId());
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No se encontró el turno de partido en la agenda para liberar.");
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException(
                    "Error al comunicarse con el servicio de agendas para liberar el turno: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No se pudo conectar con el servicio de agendas para liberar el turno: " + ex.getMessage());
        }
    }

    public ReportePartidoDTO getReportePartidosEquipoAnio(Integer idEquipo, Integer anio) {
        if (idEquipo == null || idEquipo <= 0) {
            throw new ReglaDeNegocioException("El ID del equipo debe ser un número positivo.");
        }
        if (anio == null || anio <= 0) {
            throw new ReglaDeNegocioException("El año debe ser un número positivo.");
        }

        Equipo equipo = equipoService.findByIdIncludingInactive(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "El equipo con ID " + idEquipo + " no existe."));

        List<Partido> partidosJugados = partidoRepository.findByEquipoId(equipo.getId()).stream()
                .filter(partido -> partido.getFecha().getYear() == anio)
                .filter(partido -> "REALIZADO".equals(partido.getNombreEstado()))
                .toList();

        int ganados = 0;
        int empatados = 0;
        int perdidos = 0;
        int golesAFavor = 0;
        int golesEnContra = 0;

        for (Partido partido : partidosJugados) {
            Integer resultadoPropio = partido.getResultadoPropio();
            Integer resultadoRival = partido.getResultadoRival();
            if (resultadoPropio == null || resultadoRival == null) {
                throw new IllegalStateException(
                        "El partido realizado con ID " + partido.getId() + " no tiene un resultado completo.");
            }

            golesAFavor += resultadoPropio;
            golesEnContra += resultadoRival;

            if (resultadoPropio > resultadoRival) {
                ganados++;
            } else if (resultadoPropio.equals(resultadoRival)) {
                empatados++;
            } else {
                perdidos++;
            }
        }

        return new ReportePartidoDTO(
                equipo.getId(),
                equipo.getNombre(),
                anio,
                partidosJugados.size(),
                ganados,
                empatados,
                perdidos,
                golesAFavor,
                golesEnContra);
    }
}