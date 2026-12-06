
package ar.edu.utn.frc.backend.grupo76.ms_equipos.clients;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.ValidacionClimaEnvioDTO;

@Component
public class ClimaApiClient {

    private final RestClient restClient;
    private final double latitud;
    private final double longitud;

    public ClimaApiClient(
        @Qualifier("climaRestClient") RestClient restClient,
        @Value("${clima.latitud}") double latitud,
        @Value("${clima.longitud}") double longitud) {
        this.restClient = restClient;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public ValidacionClimaEnvioDTO obtenerPronostico(LocalDateTime fechaHoraInicio) {
        Map<?, ?> respuesta = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/forecast")
                        .queryParam("latitude", latitud)
                        .queryParam("longitude", longitud)
                        .queryParam("hourly",
                                "precipitation,wind_speed_10m,wind_gusts_10m,"
                                        + "apparent_temperature,weather_code")
                        .queryParam("timezone", "America/Argentina/Cordoba")
                        .queryParam("forecast_days", 2)
                        .build())
                .retrieve()
                .body(Map.class);

        if (respuesta == null ||
                !(respuesta.get("hourly") instanceof Map<?, ?> hourly)) {
            throw new IllegalStateException("Open-Meteo no devolvio datos horarios");
        }

        if (!(hourly.get("time") instanceof List<?> horas)) {
            throw new IllegalStateException("Open-Meteo no devolvio las horas");
        }

        LocalDateTime hora = fechaHoraInicio.truncatedTo(ChronoUnit.HOURS);

        int indice = horas.indexOf(hora.toString());

        if (indice == -1) {
            throw new IllegalStateException("No existe pronostico para la hora solicitada");
        }

        return new ValidacionClimaEnvioDTO(
                obtenerNumero(hourly, "precipitation", indice).doubleValue(),
                obtenerNumero(hourly, "wind_speed_10m", indice).doubleValue(),
                obtenerNumero(hourly, "wind_gusts_10m", indice).doubleValue(),
                obtenerNumero(hourly, "apparent_temperature", indice).doubleValue(),
                obtenerNumero(hourly, "weather_code", indice).intValue());
    }

    private Number obtenerNumero(Map<?, ?> hourly, String campo, int indice) {

        if (!(hourly.get(campo) instanceof List<?> valores)
                || indice >= valores.size()
                || !(valores.get(indice) instanceof Number numero)) {
            throw new IllegalStateException("Dato climatico faltante: " + campo);
        }

        return numero;
    }
}
