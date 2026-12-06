package ar.edu.utn.frc.backend.grupo76.ms_equipos.clients;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioConvocadoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioConvocatoriaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioDTO;

@Component
public class SociosApiClient {

    private final RestClient restClient;

    public SociosApiClient(@Qualifier("sociosRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public SocioConvocatoriaDTO obtenerSocioParaConvocarPorId(int idSocio) {
        return restClient.get()
                .uri("/api/socios/{idSocio}/estado-actividad", idSocio)
                .retrieve()
                .body(SocioConvocatoriaDTO.class);
    }

    public SocioConvocadoDTO obtenerSocioConvocadoPorId(int idSocio) {

        SocioConvocadoDTO socio = restClient.get()
                .uri("/api/socios/{idSocio}", idSocio)
                .retrieve()
                .body(SocioConvocadoDTO.class);

        if (socio == null) {
            throw new ServicioExternoException(
                    "El servicio de socios devolvió una respuesta vacía para el ID: " + idSocio);
        }

        return socio;
    }

    public SocioDTO obtenerSocioPorId(int idSocio) {
        return restClient.get()
                .uri("/api/socios/{idSocio}", idSocio)
                .retrieve()
                .body(SocioDTO.class);
    }

    public Integer obtenerIdSocioPorKeycloakId(String keycloakId) {
        return restClient.get()
                .uri("/api/socios/keycloak/{keycloakId}/id", keycloakId)
                .retrieve()
                .body(Integer.class);
    }
}