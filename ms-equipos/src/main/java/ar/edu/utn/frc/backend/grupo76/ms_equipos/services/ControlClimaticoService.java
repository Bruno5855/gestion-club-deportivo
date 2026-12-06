
package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.AgendasApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.ClimaApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.ValidacionClimaEnvioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.ReporteClimaActividades1h4h;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.ValidacionClimaticaDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EntrenamientoConcreto;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EstadoActividad;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Partido;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

@Service
public class ControlClimaticoService {

    private final ClimaApiClient climaApiClient;
    private final AgendasApiClient agendasApiClient;
    private final EntrenamientoConcretoService entrenamientoConcretoService;
    private final PartidoService partidoService;

    public ControlClimaticoService(
            ClimaApiClient climaApiClient,
            AgendasApiClient agendasApiClient,
            EntrenamientoConcretoService entrenamientoConcretoService,
            PartidoService partidoService) {
        this.climaApiClient = climaApiClient;
        this.agendasApiClient = agendasApiClient;
        this.entrenamientoConcretoService = entrenamientoConcretoService;
        this.partidoService = partidoService;
    }

    public ValidacionClimaticaDTO validarClima(
            Integer idInstalacion,
            LocalDateTime fechaHoraInicio) {

        if (idInstalacion == null || idInstalacion <= 0) {
            throw new ReglaDeNegocioException(
                    "El ID de la instalación deportiva debe ser un número positivo.");
        }

        validarFechaHora(fechaHoraInicio, "la validación climática");
        ValidacionClimaEnvioDTO request = obtenerPronostico(fechaHoraInicio);

        ValidacionClimaticaDTO validacion;
        try {
            validacion = agendasApiClient.validarClima(idInstalacion, request);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe una instalación deportiva registrada con el ID: " + idInstalacion);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException(
                    "Error al comunicarse con el servicio de agendas: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }

        if (validacion == null || validacion.getCompatible() == null) {
            throw new ServicioExternoException(
                    "El servicio de agendas devolvió una validación climática incompleta.");
        }

        if (Boolean.FALSE.equals(validacion.getCompatible())
                && (validacion.getMotivos() == null
                        || validacion.getMotivos().isEmpty()
                        || validacion.getMotivos().stream()
                                .anyMatch(motivo -> motivo == null || motivo.isBlank()))) {
            throw new ServicioExternoException(
                    "El servicio de agendas indicó incompatibilidad climática sin motivos válidos.");
        }

        return validacion;
    }

    public ValidacionClimaEnvioDTO obtenerPronostico(LocalDateTime fechaHoraInicio) {
        validarFechaHora(fechaHoraInicio, "la consulta del pronóstico");

        try {
            ValidacionClimaEnvioDTO pronostico = climaApiClient.obtenerPronostico(fechaHoraInicio);
            validarDatosPronostico(pronostico);
            return pronostico;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No se encontró un pronóstico para la fecha y hora solicitadas.");
        } catch (IllegalStateException ex) {
            throw new RecursoNoEncontradoException(
                    "No se encontró un pronóstico para la fecha y hora solicitadas: " + ex.getMessage());
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de clima: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de clima: " + ex.getMessage());
        }
    }

    private void validarFechaHora(LocalDateTime fechaHora, String contexto) {
        if (fechaHora == null) {
            throw new ReglaDeNegocioException(
                    "La fecha y hora son obligatorias para " + contexto + ".");
        }
    }

    private void validarDatosPronostico(ValidacionClimaEnvioDTO pronostico) {
        if (pronostico == null
                || pronostico.getPrecipitacionMm() == null
                || pronostico.getVientoKmh() == null
                || pronostico.getRafagasKmh() == null
                || pronostico.getSensacionTermicaC() == null
                || pronostico.getCodigoMetereologico() == null) {
            throw new ServicioExternoException(
                    "El servicio de clima devolvió un pronóstico incompleto.");
        }

        if (!Double.isFinite(pronostico.getPrecipitacionMm())
                || !Double.isFinite(pronostico.getVientoKmh())
                || !Double.isFinite(pronostico.getRafagasKmh())
                || !Double.isFinite(pronostico.getSensacionTermicaC())) {
            throw new ServicioExternoException(
                    "El servicio de clima devolvió valores numéricos no válidos.");
        }

        if (pronostico.getPrecipitacionMm() < 0
                || pronostico.getVientoKmh() < 0
                || pronostico.getRafagasKmh() < 0) {
            throw new ServicioExternoException(
                    "El servicio de clima devolvió valores negativos para precipitación o viento.");
        }
    }

    private LocalDateTime fechaHoraInicio(
            LocalDate fecha,
            LocalTime hora,
            String tipoActividad,
            Integer idActividad) {
        if (fecha == null || hora == null) {
            throw new ReglaDeNegocioException(
                    "La fecha y hora de inicio son obligatorias para " + tipoActividad
                            + " " + idActividad + ".");
        }
        return LocalDateTime.of(fecha, hora);
    }

    private String nombreEstado(EstadoActividad estado, String tipoActividad, Integer idActividad) {
        if (estado == null || estado.getNombre() == null || estado.getNombre().isBlank()) {
            throw new ReglaDeNegocioException(
                    "El estado es obligatorio para " + tipoActividad + " " + idActividad + ".");
        }
        return estado.getNombre();
    }

    public ReporteClimaActividades1h4h controlarActividades() {

        LocalDateTime ahora = LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba"));

        LocalDateTime limite4Horas = ahora.plusHours(4);

        List<EntrenamientoConcreto> entrenamientosProximos = entrenamientoConcretoService
                .obtenerEntrenamientosProximos(ahora, limite4Horas);
        List<Partido> partidosProximos = partidoService.obtenerPartidosProximos(ahora, limite4Horas);

        List<EntrenamientoConcreto> entrenamientosProximos4hs = entrenamientosProximos.stream()
                .filter(entrenamiento -> estaEnVentanaControl4Horas(
                        LocalDateTime.of(entrenamiento.getFecha(), entrenamiento.getHoraInicio()), ahora))
                .toList();
        List<Partido> partidosProximos4hs = partidosProximos.stream()
                .filter(partido -> estaEnVentanaControl4Horas(
                        LocalDateTime.of(partido.getFecha(), partido.getHoraInicio()), ahora))
                .toList();
        List<EntrenamientoConcreto> entrenamientosProximos1hs = entrenamientosProximos.stream()
                .filter(entrenamiento -> estaEnVentanaControl1Hora(
                        LocalDateTime.of(entrenamiento.getFecha(), entrenamiento.getHoraInicio()), ahora))
                .toList();
        List<Partido> partidosProximos1hs = partidosProximos.stream()
                .filter(partido -> estaEnVentanaControl1Hora(
                        LocalDateTime.of(partido.getFecha(), partido.getHoraInicio()), ahora))
                .toList();

        int partidosModificados1h = 0;
        int partidosModificados4h = 0;
        int entrenamientosModificados1h = 0;
        int entrenamientosModificados4h = 0;

        // CONTROL DE 4 HORAS - ENTRENAMIENTOS

        for (EntrenamientoConcreto entrenamiento : entrenamientosProximos4hs) {
            if (entrenamiento.isControlClimatico4hRealizado()) {
                continue;
            }

            if (!"PROGRAMADO".equals(nombreEstado(
                    entrenamiento.getEstado(), "el entrenamiento", entrenamiento.getId()))) {
                continue;
            }

            LocalDateTime fechaHoraInicio = fechaHoraInicio(
                    entrenamiento.getFecha(),
                    entrenamiento.getHoraInicio(),
                    "el entrenamiento",
                    entrenamiento.getId());

            ValidacionClimaticaDTO validacion = validarClima(
                    entrenamiento.getIdInstalacionDeportiva(),
                    fechaHoraInicio);

            if (Boolean.FALSE.equals(validacion.getCompatible())) {
                entrenamientoConcretoService.suspenderPorClima(
                        entrenamiento, validacion.getMotivos());
                entrenamientosModificados4h++;
            }

            entrenamientoConcretoService.registrarControlClimatico4h(
                    entrenamiento);
        }

        // CONTROL DE 4 HORAS - PARTIDOS

        for (Partido partido : partidosProximos4hs) {
            if (!partido.isEsLocal()) {
                continue;
            }

            if (partido.isControlClimatico4hRealizado()) {
                continue;
            }

            String estado = nombreEstado(partido.getEstado(), "el partido", partido.getId());
            if (!"PROGRAMADO".equals(estado)) {
                continue;
            }

            LocalDateTime fechaHoraInicio = fechaHoraInicio(
                    partido.getFecha(),
                    partido.getHoraInicio(),
                    "el partido",
                    partido.getId());

            ValidacionClimaticaDTO validacion = validarClima(
                    partido.getIdInstalacionDeportivaPrevista(),
                    fechaHoraInicio);

            if (Boolean.FALSE.equals(validacion.getCompatible())) {
                partidoService.suspenderPorClima(
                        partido, validacion.getMotivos());
                partidosModificados4h++;
            }

            partidoService.registrarControlClimatico4h(partido);
        }

        // CONTROL DE 1 HORA - ENTRENAMIENTOS

        for (EntrenamientoConcreto entrenamiento : entrenamientosProximos1hs) {
            if (entrenamiento.isControlClimatico1hRealizado()) {
                continue;
            }

            String estado = nombreEstado(
                    entrenamiento.getEstado(), "el entrenamiento", entrenamiento.getId());

            if (!"PROGRAMADO".equals(estado)
                    && !("SUSPENDIDO".equals(estado)
                            && entrenamiento.isSuspendidoPorClima())) {
                continue;
            }

            LocalDateTime fechaHoraInicio = fechaHoraInicio(
                    entrenamiento.getFecha(),
                    entrenamiento.getHoraInicio(),
                    "el entrenamiento",
                    entrenamiento.getId());

            ValidacionClimaticaDTO validacion = validarClima(
                    entrenamiento.getIdInstalacionDeportiva(),
                    fechaHoraInicio);

            if (Boolean.FALSE.equals(validacion.getCompatible())) {
                try {
                    entrenamientoConcretoService.cancelarPorClima(
                            entrenamiento, validacion.getMotivos());
                } finally {
                    if (!"CANCELADO".equals(estado)
                            && entrenamiento.getEstado() != null
                            && "CANCELADO".equals(entrenamiento.getEstado().getNombre())) {
                        entrenamientosModificados1h++;
                    }
                }

            } else if ("SUSPENDIDO".equals(estado) && entrenamiento.isSuspendidoPorClima()) {
                entrenamientoConcretoService.reactivarPorClima(
                        entrenamiento);
                entrenamientosModificados1h++;
            }

            entrenamientoConcretoService.registrarControlClimatico1h(
                    entrenamiento);
        }

        // CONTROL DE 1 HORA - PARTIDOS

        for (Partido partido : partidosProximos1hs) {
            if (!partido.isEsLocal()) {
                continue;
            }

            if (partido.isControlClimatico1hRealizado()) {
                continue;
            }

            String estado = nombreEstado(
                    partido.getEstado(), "el partido", partido.getId());

            if (!"PROGRAMADO".equals(estado)
                    && !("SUSPENDIDO".equals(estado)
                            && partido.isSuspendidoPorClima())) {
                continue;
            }

            LocalDateTime fechaHoraInicio = fechaHoraInicio(
                    partido.getFecha(),
                    partido.getHoraInicio(),
                    "el partido",
                    partido.getId());

            ValidacionClimaticaDTO validacion = validarClima(
                    partido.getIdInstalacionDeportivaPrevista(),
                    fechaHoraInicio);

            if (Boolean.FALSE.equals(validacion.getCompatible())) {
                try {
                    partidoService.cancelarPorClima(
                            partido, validacion.getMotivos());
                } finally {
                    if (!"CANCELADO".equals(estado)
                            && partido.getEstado() != null
                            && "CANCELADO".equals(partido.getEstado().getNombre())) {
                        partidosModificados1h++;
                    }
                }

            } else if ("SUSPENDIDO".equals(estado) && partido.isSuspendidoPorClima()) {
                partidoService.reactivarPorClima(partido);
                partidosModificados1h++;
            }

            partidoService.registrarControlClimatico1h(partido);
        }

        return new ReporteClimaActividades1h4h(
                partidosProximos1hs.size(),
                partidosModificados1h,
                partidosProximos4hs.size(),
                partidosModificados4h,
                entrenamientosProximos1hs.size(),
                entrenamientosModificados1h,
                entrenamientosProximos4hs.size(),
                entrenamientosModificados4h);
    }

    static boolean estaEnVentanaControl4Horas(LocalDateTime fechaHoraInicio, LocalDateTime ahora) {
        return fechaHoraInicio.isAfter(ahora.plusHours(1))
                && !fechaHoraInicio.isAfter(ahora.plusHours(4));
    }

    static boolean estaEnVentanaControl1Hora(LocalDateTime fechaHoraInicio, LocalDateTime ahora) {
        return !fechaHoraInicio.isBefore(ahora)
                && !fechaHoraInicio.isAfter(ahora.plusHours(1));
    }

    public void reintentarCancelacionesPendientes() {

        List<Partido> partidosPendientes = partidoService.obtenerPartidosConCancelacionPendiente();

        for (Partido partido : partidosPendientes) {
            partidoService.intentarCancelarReservaPartido(partido);
        }

        List<EntrenamientoConcreto> entrenamientosPendientes = entrenamientoConcretoService
                .obtenerEntrenamientosConCancelacionPendiente();

        for (EntrenamientoConcreto entrenamiento : entrenamientosPendientes) {
            entrenamientoConcretoService.intentarCancelarReservaEntrenamiento(
                    entrenamiento);
        }
    }
}
