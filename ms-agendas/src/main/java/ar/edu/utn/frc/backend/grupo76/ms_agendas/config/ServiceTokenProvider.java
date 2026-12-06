package ar.edu.utn.frc.backend.grupo76.ms_agendas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class ServiceTokenProvider {
    private final RestClient keycloak;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    public ServiceTokenProvider(
            @Value("${keycloak.service.url}") String url,
            @Value("${keycloak.service.realm}") String realm,
            @Value("${keycloak.service.client-id}") String clientId,
            @Value("${keycloak.service.client-secret}") String clientSecret) {
        this.keycloak = RestClient.builder().baseUrl(url).build();
        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    private record TokenResponse(String access_token) {}

    // Token propio del microservicio (client_credentials), no del usuario.
    public String obtenerToken() {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        TokenResponse respuesta = keycloak.post()
                .uri("/realms/{realm}/protocol/openid-connect/token", realm)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(TokenResponse.class);

        if (respuesta == null || respuesta.access_token() == null || respuesta.access_token().isBlank()) {
            throw new IllegalStateException("Keycloak no devolvio un token de servicio");
        }
        return respuesta.access_token();
    }
}
