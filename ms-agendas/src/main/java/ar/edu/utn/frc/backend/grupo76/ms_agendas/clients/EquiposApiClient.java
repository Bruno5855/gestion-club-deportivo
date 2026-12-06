package ar.edu.utn.frc.backend.grupo76.ms_agendas.clients;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.DeporteDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.EntrenamientoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.PartidoDTO;

@Component
public class EquiposApiClient {

    private final RestClient restClient;

    public EquiposApiClient(@Qualifier("equiposRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public DeporteDTO obtenerDeportePorId(Integer id) {
        return restClient.get()
                .uri("/api/deportes/{id}", id)
                .retrieve()
                .body(DeporteDTO.class);
    }

    public List<EntrenamientoDTO> obtenerTodosLosEntrenamientos(){
        return restClient.get()
                .uri("/api/entrenamientos-concretos/datos-agenda")
                .retrieve()
                .body(new ParameterizedTypeReference<List<EntrenamientoDTO>>() {});
    }

    public List<PartidoDTO> obtenerTodosLosPartidos(){
        return restClient.get()
                .uri("/api/partidos/datos-agenda")
                .retrieve()
                .body(new ParameterizedTypeReference<List<PartidoDTO>>() {});
    }
}
