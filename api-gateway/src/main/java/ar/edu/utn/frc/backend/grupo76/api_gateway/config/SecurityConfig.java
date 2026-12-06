
package ar.edu.utn.frc.backend.grupo76.api_gateway.config;

import java.nio.charset.StandardCharsets;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        ServerAuthenticationEntryPoint authenticationEntryPoint =
                (exchange, exception) ->
                        responderError(
                                exchange,
                                HttpStatus.UNAUTHORIZED,
                                "No estás autenticado. Debés proporcionar un token válido."
                        );

        ServerAccessDeniedHandler accessDeniedHandler =
                (exchange, exception) ->
                        responderError(
                                exchange,
                                HttpStatus.FORBIDDEN,
                                "No tenés permisos para acceder a este recurso."
                        );

        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)

                .authorizeExchange(auth -> auth
                        .pathMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/docs/**"
                        ).permitAll()
                        .anyExchange().authenticated()
                )

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .build();
    }

    private Mono<Void> responderError(
            ServerWebExchange exchange,
            HttpStatus status,
            String mensaje) {

        ServerHttpResponse response = exchange.getResponse();

        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        if (status == HttpStatus.UNAUTHORIZED) {
            response.getHeaders().set(
                    HttpHeaders.WWW_AUTHENTICATE, "Bearer"
            );
        }

        String json = """
                {
                    "status": %d,
                    "error": "%s",
                    "message": "%s"
                }
                """.formatted(
                        status.value(),
                        status.getReasonPhrase(),
                        mensaje
                );

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        return response.writeWith(
                Mono.just(response.bufferFactory().wrap(bytes))
        );
    }
}