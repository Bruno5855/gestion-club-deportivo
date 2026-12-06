package ar.edu.utn.frc.backend.grupo76.ms_equipos.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.SociosApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.ParticipanteRepository;

@Component("participanteAccess")
public class ParticipanteAccess {

    private static final Logger logger =
            LoggerFactory.getLogger(ParticipanteAccess.class);

    private final ParticipanteRepository participantes;
    private final SociosApiClient sociosApiClient;

    public ParticipanteAccess(
            ParticipanteRepository participantes,
            SociosApiClient sociosApiClient) {

        this.participantes = participantes;
        this.sociosApiClient = sociosApiClient;
    }

    private Integer obtenerIdSocioAutenticado(Authentication authentication) {

        if (!(authentication instanceof JwtAuthenticationToken jwt)) {
            return null;
        }

        String keycloakId = jwt.getToken().getSubject();

        if (keycloakId == null || keycloakId.isBlank()) {
            return null;
        }

        try {
            return sociosApiClient.obtenerIdSocioPorKeycloakId(keycloakId);

        } catch (RestClientException ex) {
            logger.error(
                    "Error al consultar ms-socios para obtener el socio autenticado",
                    ex
            );
            return null;
        }
    }

    public boolean propioSocio(Integer idSocio, Authentication authentication) {

        if (idSocio == null) {
            return false;
        }

        Integer idSocioAutenticado =
                obtenerIdSocioAutenticado(authentication);

        return idSocioAutenticado != null
                && idSocioAutenticado.equals(idSocio);
    }

    public boolean propioEquipo(Integer idEquipo, Authentication authentication) {

        if (idEquipo == null) {
            return false;
        }

        Integer idSocioAutenticado =
                obtenerIdSocioAutenticado(authentication);

        return idSocioAutenticado != null
                && participantes.existsByIdSocioAndEquipo_Id(
                        idSocioAutenticado,
                        idEquipo
                );
    }
}