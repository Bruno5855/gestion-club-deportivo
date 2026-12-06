package ar.edu.utn.frc.backend.grupo76.ms_socios.clients;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class EquiposApiClient {

    private final RestClient restClient;

    public EquiposApiClient(@Qualifier("equiposRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public boolean puedeJugarEnEquipo(int idEquipo, int idSocio, int edad, String genero) {
        return Boolean.TRUE.equals(
            restClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/api/equipos/{idEquipo}/puede-equipo")
                    .queryParam("idSocio", idSocio)
                    .queryParam("edad", edad)
                    .queryParam("genero", genero)
                    .build(idEquipo))
                .retrieve()
                .body(Boolean.class)
        );
    }

    public void registrarSocioEnEquipo(int idEquipo, int idSocio) {
        restClient.post()
            .uri(uriBuilder -> uriBuilder
                .path("/api/participantes")
                .queryParam("idSocio", idSocio)
                .queryParam("idEquipo", idEquipo)
                .build())
            .retrieve()
            .body(Void.class);
    }

    public void quitarSocioConvocatorias(int idSocio) {
        restClient.delete()
                .uri("/api/convocatorias/socios/{idSocio}/convocatorias", idSocio)
                .retrieve()
                .toBodilessEntity();
        restClient.delete()
                .uri("/api/participantes/socios/{idSocio}", idSocio)
                .retrieve()
                .toBodilessEntity();
    }

    public void cambiarSocioDeEquipo(int idSocio, int idEquipo, int edad, String genero) {
        restClient.put()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/participantes/socios/{idSocio}")
                        .queryParam("idEquipo", idEquipo)
                        .queryParam("edad", edad)
                        .queryParam("genero", genero)
                        .build(idSocio))
                .retrieve()
                .toBodilessEntity();
    }
}