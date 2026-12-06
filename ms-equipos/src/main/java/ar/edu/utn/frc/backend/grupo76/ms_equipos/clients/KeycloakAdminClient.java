package ar.edu.utn.frc.backend.grupo76.ms_equipos.clients;

import java.net.URI;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;

@Component
public class KeycloakAdminClient {

    private final RestClient restClient;
    private final String realm;
    private final String clientId;
    private final String clientSecret;

    private final SecureRandom random = new SecureRandom();

    public record CuentaCreada(
            String keycloakId,
            String username,
            String passwordTemporal
    ) {}

    private record TokenResponse(String access_token) {}

    private record RolResponse(String id, String name) {}

    public KeycloakAdminClient(
            @Value("${keycloak.admin.url}") String url,
            @Value("${keycloak.admin.realm}") String realm,
            @Value("${keycloak.admin.client-id}") String clientId,
            @Value("${keycloak.admin.client-secret}") String clientSecret) {

        this.restClient = RestClient.builder()
                .baseUrl(url)
                .build();

        this.realm = realm;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    private String obtenerToken() {

        var form = new LinkedMultiValueMap<String, String>();

        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);

        try {
            TokenResponse response = restClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token",
                            realm)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(TokenResponse.class);

            if (response == null || response.access_token() == null) {
                throw new ServicioExternoException(
                        "Keycloak no devolvió un token administrativo.");
            }

            return response.access_token();

        } catch (RestClientException ex) {
            throw new ServicioExternoException(
                    "No se pudo obtener el token administrativo de Keycloak.");
        }
    }

    public CuentaCreada crearCuenta(
            String username,
            String nombre,
            String apellido,
            String rol) {

        String token = obtenerToken();

        Map<String, Object> usuario = new java.util.HashMap<>();

        usuario.put("username", username);
        usuario.put("firstName", nombre);
        usuario.put("lastName", apellido);
        usuario.put("enabled", true);

        String keycloakId;

        try {
            ResponseEntity<Void> response = restClient.post()
                    .uri("/admin/realms/{realm}/users", realm)
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(usuario)
                    .retrieve()
                    .toBodilessEntity();

            URI location = response.getHeaders().getLocation();

            if (location == null) {
                throw new ServicioExternoException(
                        "Keycloak no devolvió el ID del usuario.");
            }

            String path = location.getPath();
            keycloakId = path.substring(path.lastIndexOf('/') + 1);

            if (keycloakId.isBlank()) {
                throw new ServicioExternoException(
                        "Keycloak devolvió un ID de usuario vacío.");
            }

        } catch (HttpClientErrorException.Conflict ex) {
            throw new RecursoDuplicadoException(
                    "Ya existe una cuenta en Keycloak con esos datos.");

        } catch (RestClientException ex) {
            throw new ServicioExternoException(
                    "Error al crear el usuario en Keycloak.");
        }

        try {
            asignarRol(token, keycloakId, rol);

            String password = generarPasswordTemporal();

            establecerPasswordTemporal(
                    token, keycloakId, password);

            return new CuentaCreada(
                    keycloakId, username, password);

        } catch (RuntimeException ex) {
            try {
                eliminarUsuario(keycloakId);
            } catch (RuntimeException cleanupEx) {
                ex.addSuppressed(cleanupEx);
            }

            throw ex;
        }
    }

    private void asignarRol(
            String token,
            String keycloakId,
            String nombreRol) {

        try {
            RolResponse rol = restClient.get()
                    .uri("/admin/realms/{realm}/roles/{rol}",
                            realm, nombreRol)
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .body(RolResponse.class);

            if (rol == null || rol.id() == null) {
                throw new ServicioExternoException(
                        "No existe el rol " + nombreRol
                                + " en Keycloak.");
            }

            restClient.post()
                    .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm",
                            realm, keycloakId)
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(rol))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException ex) {
            throw new ServicioExternoException(
                    "No se pudo asignar el rol " + nombreRol);
        }
    }

    private String generarPasswordTemporal() {

        byte[] bytes = new byte[24];
        random.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes) + "Aa1!";
    }

    private void establecerPasswordTemporal(
            String token,
            String keycloakId,
            String password) {

        try {
            restClient.put()
                    .uri("/admin/realms/{realm}/users/{id}/reset-password",
                            realm, keycloakId)
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "type", "password",
                            "value", password,
                            "temporary", true
                    ))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException ex) {
            throw new ServicioExternoException(
                    "No se pudo establecer la contraseña temporal.");
        }
    }

    public void eliminarUsuario(String keycloakId) {

        try {
            restClient.delete()
                    .uri("/admin/realms/{realm}/users/{id}",
                            realm, keycloakId)
                    .headers(h -> h.setBearerAuth(obtenerToken()))
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException ex) {
            throw new ServicioExternoException(
                    "No se pudo eliminar el usuario de Keycloak.");
        }
    }
}