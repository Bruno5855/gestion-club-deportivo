package ar.edu.utn.frc.backend.grupo76.ms_equipos.clients;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenamientoExtraAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.ValidacionClimaEnvioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.InstalacionDeportivaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.ValidacionClimaticaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.DiaSemana;

@Component
public class AgendasApiClient {

    private final RestClient restClient;

    public AgendasApiClient(@Qualifier("agendasRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public InstalacionDeportivaDTO obtenerInstalacionPorId(Integer id) {
        return restClient.get()
                .uri("/api/instalaciones-deportivas/{id}?incluirDeporte=false", id)
                .retrieve()
                .body(InstalacionDeportivaDTO.class);
    }

    public Boolean verificarDisponibilidadInstalacion(
            Integer idInstalacion,
            DiaSemana diaSemana,
            LocalTime horaInicio,
            LocalTime horaFin,
            Integer idDeporte) {
        return Boolean.TRUE.equals(
                restClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .path("/api/instalaciones-deportivas/{idInstalacion}/disponibilidad")
                                .queryParam("diaSemana", diaSemana)
                                .queryParam("horaInicio", horaInicio)
                                .queryParam("horaFin", horaFin)
                                .queryParam("idDeporte", idDeporte)
                                .build(idInstalacion))
                        .retrieve()
                        .body(Boolean.class));
    }

    public void enviarEntrenamientoAgenda(
            Integer idInstalacion,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin,
            Integer idEntrenamiento,
            Integer idDeporte) {
        EntrenamientoExtraAgendaDTO dto = new EntrenamientoExtraAgendaDTO(
                idEntrenamiento,
                fecha,
                horaInicio,
                horaFin,
                idDeporte);

        restClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/instalaciones-deportivas/{idInstalacion}/ocupaciones/entrenamiento")
                        .build(idInstalacion))
                .body(dto)
                .retrieve()
                .toBodilessEntity();
    }

    public ValidacionClimaticaDTO validarClima(
            Integer idInstalacion,
            ValidacionClimaEnvioDTO request) {
        return restClient.post()
                .uri("/api/instalaciones-deportivas/{id}/validacion-climatica", idInstalacion)
                .body(request)
                .retrieve()
                .body(ValidacionClimaticaDTO.class);
    }

    public void cancelarTurnoPartidoAgenda(Integer idInstalacion, Integer idPartido) {
        restClient.put()
                .uri("/api/instalaciones-deportivas/{idInstalacion}/ocupaciones/partido/{idPartido}/cancelado",
                        idInstalacion, idPartido)
                .retrieve()
                .toBodilessEntity();
    }

    public void cancelarTurnoEntrenamientoAgenda(Integer idInstalacion, Integer idEntrenamiento) {
        restClient.put()
                .uri("/api/instalaciones-deportivas/{idInstalacion}/ocupaciones/entrenamiento/{idEntrenamiento}/cancelado",
                        idInstalacion, idEntrenamiento)
                .retrieve()
                .toBodilessEntity();
    }

    public void liberarTurnoPartidoAgenda(Integer idInstalacion, Integer idPartido) {
        restClient.put()
                .uri("/api/instalaciones-deportivas/{idInstalacion}/ocupaciones/partido/{idPartido}/liberado",
                        idInstalacion, idPartido)
                .retrieve()
                .toBodilessEntity();
    }

    public void liberarTurnoEntrenamientoAgenda(Integer idInstalacion, Integer idEntrenamiento) {
        restClient.put()
                .uri("/api/instalaciones-deportivas/{idInstalacion}/ocupaciones/entrenamiento/{idEntrenamiento}/liberado",
                        idInstalacion, idEntrenamiento)
                .retrieve()
                .toBodilessEntity();
    }
}