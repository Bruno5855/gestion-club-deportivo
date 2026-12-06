package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.AgendasApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.SociosApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenamientoAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.InstalacionDeportivaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioConvocatoriaDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.DiaSemana;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Entrenamiento;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EntrenamientoConcreto;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Equipo;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Partido;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EntrenamientoRepository;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class EntrenamientoService {
    private final EntrenamientoRepository entrenamientoRepository;
    private final EntrenamientoConcretoService entrenamientoConcretoService;
    private final EquipoService equipoService;
    private final AgendasApiClient agendasApiClient;
    private final SociosApiClient sociosApiClient;

    public EntrenamientoService(
            EntrenamientoRepository entrenamientoRepository,
            EntrenamientoConcretoService entrenamientoConcretoService,
            EquipoService equipoService,
            AgendasApiClient agendasApiClient,
            SociosApiClient sociosApiClient) {
        this.entrenamientoRepository = entrenamientoRepository;
        this.entrenamientoConcretoService = entrenamientoConcretoService;
        this.equipoService = equipoService;
        this.agendasApiClient = agendasApiClient;
        this.sociosApiClient = sociosApiClient;
    }

    public List<Entrenamiento> findAll() {
        return entrenamientoRepository.findAll();
    }

    public Entrenamiento findById(Integer id) {
        return entrenamientoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("El entrenamiento no existe."));
    }

    public Entrenamiento save(Entrenamiento entrenamiento) {
        return entrenamientoRepository.save(entrenamiento);
    }

    public void deleteById(Integer id) {
        entrenamientoRepository.deleteById(id);
    }

    public List<Entrenamiento> findByEquipo_Id(Integer idEquipo) {
        return entrenamientoRepository.findByEquipo_Id(idEquipo);
    }

    public List<EntrenamientoAgendaDTO> getEntrenamientosAgenda() {
        return entrenamientoConcretoService.findAll().stream()
                .map(entrenamiento -> new EntrenamientoAgendaDTO(
                        entrenamiento.getId(),
                        entrenamiento.getFecha(),
                        entrenamiento.getHoraInicio(),
                        entrenamiento.getHoraFin(),
                        entrenamiento.getIdInstalacionDeportiva(),
                        entrenamiento.getEstado().getNombre()
                ))
                .toList();
    }

    @Transactional
    public EntrenamientoDTO createEntrenamiento(EntrenamientoAltaDTO entrenamientoAltaDTO) {

        if (entrenamientoAltaDTO == null) {
            throw new ReglaDeNegocioException("Los datos del entrenamiento son obligatorios.");
        }


        if (!entrenamientoAltaDTO.getHoraFin().isAfter(entrenamientoAltaDTO.getHoraInicio())) {
            throw new ReglaDeNegocioException("La hora de fin debe ser posterior a la hora de inicio.");
        }

        int duracion = (int) java.time.Duration.between(entrenamientoAltaDTO.getHoraInicio(), entrenamientoAltaDTO.getHoraFin()).toMinutes();

        if (duracion % 30 != 0) {
            throw new ReglaDeNegocioException("La duración del entrenamiento debe ser múltiplo de 30 minutos.");
        }

        if (!verificarExisteInstalacion(entrenamientoAltaDTO.getIdInstalacionDeportivaPrevista())) {
            throw new RecursoNoEncontradoException("La instalacion deportiva no se encuentra registrada!");
        }

        if (!entrenamientoAltaDTO.getDiaSemana().esDiaSemana()) {
            throw new ReglaDeNegocioException("El entrenamiento debe ser programado en un día de semana");
        }

        Equipo equipo = equipoService.findById(entrenamientoAltaDTO.getIdEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("El equipo no existe."));
        equipoService.validarEntrenadorAsignado(equipo);

        if (!verificarDisponibilidadInstalacion(
                entrenamientoAltaDTO.getIdInstalacionDeportivaPrevista(), 
                entrenamientoAltaDTO.getDiaSemana(), 
                entrenamientoAltaDTO.getHoraInicio(), 
                entrenamientoAltaDTO.getHoraFin(), 
                equipo.getDeporte().getId())) {
            throw new ReglaDeNegocioException("La instalación deportiva no está disponible en el horario solicitado.");
        }

        Entrenamiento entrenamiento = new Entrenamiento();

        entrenamiento.setDiaSemana(entrenamientoAltaDTO.getDiaSemana());
        entrenamiento.setHoraInicio(entrenamientoAltaDTO.getHoraInicio());
        entrenamiento.setHoraFin(entrenamientoAltaDTO.getHoraFin());
        entrenamiento.setVigente(true);

        equipo.agregarEntrenamiento(entrenamiento);

        entrenamiento.setIdInstalacionDeportivaPrevista(
                entrenamientoAltaDTO.getIdInstalacionDeportivaPrevista());

        validarSuperposicion(entrenamiento);

        entrenamientoRepository.save(entrenamiento);

        return new EntrenamientoDTO(
            entrenamiento.getId(),
            entrenamiento.getDiaSemana(), 
            entrenamiento.getHoraInicio(), 
            entrenamiento.getHoraFin(), 
            entrenamiento.getEquipo().getNombre(),
            agendasApiClient.obtenerInstalacionPorId(entrenamiento.getIdInstalacionDeportivaPrevista()));
    }

    private void validarSuperposicion(Entrenamiento nuevo) {

        LocalTime horaInicioNueva = nuevo.getHoraInicio();
        LocalTime horaFinNueva = nuevo.getHoraFin();
        Integer equipoId = nuevo.getEquipo().getId();
        Integer instalacionId = nuevo.getIdInstalacionDeportivaPrevista();
        Integer entrenadorId = nuevo.getEquipo().getEntrenador() == null
                ? null
                : nuevo.getEquipo().getEntrenador().getId();

        List<Entrenamiento> entrenamientos = entrenamientoRepository.findAll();

        for (Entrenamiento existente : entrenamientos) {

            if (nuevo.getId() != null && nuevo.getId().equals(existente.getId())) {
                continue;
            }

            boolean mismoDia = nuevo.getDiaSemana().equals(existente.getDiaSemana());

            if (!mismoDia || !existente.isVigente()) {
                continue;
            }

            boolean seSuperponen = horaInicioNueva.isBefore(existente.getHoraFin())
                    && horaFinNueva.isAfter(existente.getHoraInicio());

            Integer entrenadorExistenteId = existente.getEquipo().getEntrenador() == null
                    ? null
                    : existente.getEquipo().getEntrenador().getId();
            boolean mismaInstalacion = Objects.equals(
                    instalacionId, existente.getIdInstalacionDeportivaPrevista());

            boolean mismoEquipo = Objects.equals(equipoId, existente.getEquipo().getId());
            boolean mismoEntrenador = entrenadorId != null
                    && Objects.equals(entrenadorId, entrenadorExistenteId);

            if (seSuperponen && (mismaInstalacion || mismoEquipo || mismoEntrenador)) {
                throw new ReglaDeNegocioException(
                        "El entrenamiento se superpone con otro entrenamiento existente.");
            }
        }

        LocalDate hoy = LocalDate.now(ZoneId.of("America/Argentina/Cordoba"));
        List<Partido> partidos = equipoService.getAllPartidos();

        for (Partido existente : partidos) {
            String estado = existente.getEstado().getNombre();
            boolean ocupaHorario = "PROGRAMADO".equals(estado)
                    || "SUSPENDIDO".equals(estado)
                    || ("CANCELADO".equals(estado) && existente.isCancelacionReservaPendiente());
            if (!ocupaHorario || existente.getFecha().isBefore(hoy)) {
                continue;
            }

            boolean mismoDia = nuevo.getDiaSemana().toDayOfWeek()
                    .equals(existente.getFecha().getDayOfWeek());

            if (!mismoDia) {
                continue;
            }

            boolean seSuperponen = horaInicioNueva.isBefore(existente.getHoraFin())
                    && horaFinNueva.isAfter(existente.getHoraInicio());

            Integer entrenadorExistenteId = existente.getEquipo().getEntrenador() == null
                    ? null
                    : existente.getEquipo().getEntrenador().getId();
            boolean mismaInstalacion = instalacionId != null
                    && Objects.equals(instalacionId, existente.getIdInstalacionDeportivaPrevista());

            boolean mismoEquipo = Objects.equals(equipoId, existente.getEquipo().getId());
            boolean mismoEntrenador = entrenadorId != null
                    && Objects.equals(entrenadorId, entrenadorExistenteId);

            if (seSuperponen && (mismaInstalacion || mismoEquipo || mismoEntrenador)) {
                throw new ReglaDeNegocioException(
                        "El entrenamiento se superpone con un partido existente.");
            }
        }

        for (EntrenamientoConcreto existente : entrenamientoConcretoService.findAll()) {
            String estado = existente.getEstado().getNombre();
            boolean ocupaHorario = "PROGRAMADO".equals(estado)
                    || "SUSPENDIDO".equals(estado)
                    || ("CANCELADO".equals(estado) && existente.isCancelacionReservaPendiente());
            if (!ocupaHorario
                    || existente.getFecha().isBefore(hoy)
                    || !nuevo.getDiaSemana().toDayOfWeek().equals(existente.getFecha().getDayOfWeek())) {
                continue;
            }

            Integer entrenadorExistenteId = existente.getEquipo().getEntrenador() == null
                    ? null
                    : existente.getEquipo().getEntrenador().getId();
            boolean seSuperponen = horaInicioNueva.isBefore(existente.getHoraFin())
                    && horaFinNueva.isAfter(existente.getHoraInicio());
            boolean mismaInstalacion = Objects.equals(
                    instalacionId, existente.getIdInstalacionDeportiva());
            boolean mismoEquipo = Objects.equals(equipoId, existente.getEquipo().getId());
            boolean mismoEntrenador = entrenadorId != null
                    && Objects.equals(entrenadorId, entrenadorExistenteId);

            if (seSuperponen && (mismaInstalacion || mismoEquipo || mismoEntrenador)) {
                throw new ReglaDeNegocioException(
                        "El entrenamiento se superpone con un entrenamiento concreto que ocupa el horario.");
            }
        }
    }

    public boolean verificarExisteInstalacion(int idInstalacion) {
        try {
            return agendasApiClient.obtenerInstalacionPorId(idInstalacion) != null;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException("No existe una instalación deportiva registrada con el ID: " + idInstalacion);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException(ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
    }

    public Boolean verificarDisponibilidadInstalacion(Integer idInstalacion, DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin, Integer idDeporte) {
        try {
            return agendasApiClient.verificarDisponibilidadInstalacion(idInstalacion, diaSemana, horaInicio, horaFin, idDeporte);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReglaDeNegocioException("No esta disponible la instalación deportiva: " + agendasApiClient.obtenerInstalacionPorId(idInstalacion).getNombre() + ", en el rango horario: " + horaInicio + " - " + horaFin);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException(ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
    }

    private InstalacionDeportivaDTO obtenerInstalacionPorId(Integer idInstalacion) {
        try {
            InstalacionDeportivaDTO instalacion = agendasApiClient.obtenerInstalacionPorId(idInstalacion);
            if (instalacion == null) {
                throw new ServicioExternoException(
                        "El servicio de agendas devolvió una respuesta vacía para la instalación con ID: "
                                + idInstalacion);
            }
            return instalacion;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe una instalación deportiva registrada con el ID: " + idInstalacion);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de agendas: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
    }

    public SocioConvocatoriaDTO obtenerSocioParaConvocarPorId(int idSocio) {
        try {
            return sociosApiClient.obtenerSocioParaConvocarPorId(idSocio);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException("No existe un socio registrado con el ID: " + idSocio);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de socios: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de socios: " + ex.getMessage());
        }
    }

    public List<EntrenamientoDTO> getEntrenamientos() {
        List<Entrenamiento> entrenamientos = entrenamientoRepository.findAll().stream()
                .filter(entrenamiento -> entrenamiento.isVigente())
                .toList();

        Map<Integer, InstalacionDeportivaDTO> instalacionesPorId = new HashMap<>();
        for (Entrenamiento entrenamiento : entrenamientos) {
            Integer idInstalacion = entrenamiento.getIdInstalacionDeportivaPrevista();
            if (!instalacionesPorId.containsKey(idInstalacion)) {
                instalacionesPorId.put(idInstalacion, obtenerInstalacionPorId(idInstalacion));
            }
        }

        return entrenamientos.stream()
                .map(entrenamiento -> new EntrenamientoDTO(
                        entrenamiento.getId(),
                        entrenamiento.getDiaSemana(),
                        entrenamiento.getHoraInicio(),
                        entrenamiento.getHoraFin(),
                        entrenamiento.getEquipo().getNombre(),
                        instalacionesPorId.get(entrenamiento.getIdInstalacionDeportivaPrevista())
                ))
                .collect(Collectors.toList());
    }

    public EntrenamientoDTO getEntrenamientoById(Integer id) {
        Entrenamiento entrenamiento = entrenamientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un entrenamiento registrado con el ID: " + id));

        if (!entrenamiento.isVigente()) {
            throw new RecursoNoEncontradoException("El entrenamiento con ID: " + id + " no está vigente.");
        }

        InstalacionDeportivaDTO instalacion = obtenerInstalacionPorId(entrenamiento.getIdInstalacionDeportivaPrevista());

        return new EntrenamientoDTO(
                entrenamiento.getId(),
                entrenamiento.getDiaSemana(),
                entrenamiento.getHoraInicio(),
                entrenamiento.getHoraFin(),
                entrenamiento.getEquipo().getNombre(),
                instalacion
        );
    }

    @Transactional
    public EntrenamientoDTO updateEntrenamiento(Integer id, EntrenamientoAltaDTO entrenamientoAltaDTO) {
        Entrenamiento entrenamientoExistente = entrenamientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un entrenamiento registrado con el ID: " + id));

        if (!entrenamientoExistente.isVigente()) {
            throw new RecursoNoEncontradoException("El entrenamiento con ID: " + id + " no está vigente.");
        }

        if (entrenamientoAltaDTO == null) {
            throw new ReglaDeNegocioException("Los datos del entrenamiento son obligatorios.");
        }


        if (!entrenamientoAltaDTO.getHoraFin().isAfter(entrenamientoAltaDTO.getHoraInicio())) {
            throw new ReglaDeNegocioException("La hora de fin debe ser posterior a la hora de inicio.");
        }

        int duracion = (int) java.time.Duration.between(entrenamientoAltaDTO.getHoraInicio(), entrenamientoAltaDTO.getHoraFin()).toMinutes();

        if (duracion % 30 != 0) {
            throw new ReglaDeNegocioException("La duración del entrenamiento debe ser múltiplo de 30 minutos.");
        }

        if (!verificarExisteInstalacion(entrenamientoAltaDTO.getIdInstalacionDeportivaPrevista())) {
            throw new RecursoNoEncontradoException("La instalacion deportiva no se encuentra registrada!");
        }

        if (!entrenamientoAltaDTO.getDiaSemana().esDiaSemana()) {
            throw new ReglaDeNegocioException("El entrenamiento debe ser programado en un día de semana");
        }

        Equipo equipo = equipoService.findById(entrenamientoAltaDTO.getIdEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException("El equipo no existe."));
        equipoService.validarEntrenadorAsignado(equipo);

        if (!verificarDisponibilidadInstalacion(
                entrenamientoAltaDTO.getIdInstalacionDeportivaPrevista(),
                entrenamientoAltaDTO.getDiaSemana(),
                entrenamientoAltaDTO.getHoraInicio(),
                entrenamientoAltaDTO.getHoraFin(),
                equipo.getDeporte().getId())) {
            throw new ReglaDeNegocioException("La instalación deportiva no está disponible en el horario solicitado.");
        }

        entrenamientoExistente.setDiaSemana(entrenamientoAltaDTO.getDiaSemana());
        entrenamientoExistente.setHoraInicio(entrenamientoAltaDTO.getHoraInicio());
        entrenamientoExistente.setHoraFin(entrenamientoAltaDTO.getHoraFin());
        entrenamientoExistente.setEquipo(equipo);
        entrenamientoExistente.setIdInstalacionDeportivaPrevista(
                entrenamientoAltaDTO.getIdInstalacionDeportivaPrevista());

        validarSuperposicion(entrenamientoExistente);

        Entrenamiento entrenamientoActualizado = entrenamientoRepository.save(entrenamientoExistente);
        InstalacionDeportivaDTO instalacion = obtenerInstalacionPorId(
                entrenamientoActualizado.getIdInstalacionDeportivaPrevista());

        return new EntrenamientoDTO(
                entrenamientoActualizado.getId(),
                entrenamientoActualizado.getDiaSemana(),
                entrenamientoActualizado.getHoraInicio(),
                entrenamientoActualizado.getHoraFin(),
                entrenamientoActualizado.getEquipo().getNombre(),
                instalacion
        );
    }
}