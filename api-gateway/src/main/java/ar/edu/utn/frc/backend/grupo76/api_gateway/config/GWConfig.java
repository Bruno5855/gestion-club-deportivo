package ar.edu.utn.frc.backend.grupo76.api_gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GWConfig {

        @Bean
        public RouteLocator configurarRutas(
                        RouteLocatorBuilder builder,
                        @Value("${club.gateway.url-socios}") String uriSocios,
                        @Value("${club.gateway.url-equipos}") String uriEquipos,
                        @Value("${club.gateway.url-agendas}") String uriAgendas) {

                return builder.routes()
                                .route("ms-socios", ruta -> ruta
                                                .path(
                                                                "/api/socios/**",
                                                                "/api/cuotas/**")
                                                .uri(uriSocios))

                                .route("ms-equipos", ruta -> ruta
                                                .path(
                                                                "/api/categorias-edad/**",
                                                                "/api/convocatorias/**",
                                                                "/api/deportes/**",
                                                                "/api/entrenadores/**",
                                                                "/api/entrenamientos-concretos/**",
                                                                "/api/entrenamientos/**",
                                                                "/api/equipos/**",
                                                                "/api/estados-actividad/**",
                                                                "/api/participantes/**",
                                                                "/api/partidos/**",
                                                                "/api/clima/**")
                                                .uri(uriEquipos))

                                .route("ms-agendas", ruta -> ruta
                                                .path(
                                                                "/api/instalaciones-deportivas/**",
                                                                "/api/agendas/**",
                                                                "/api/definiciones-agenda/**",
                                                                "/api/turnos/**")
                                                .uri(uriAgendas))
                                .route("docs-agendas", r -> r
                                                .path("/docs/agendas")
                                                .filters(f -> f.setPath("/v3/api-docs"))
                                                .uri(uriAgendas))

                                .route("docs-equipos", r -> r
                                                .path("/docs/equipos")
                                                .filters(f -> f.setPath("/v3/api-docs"))
                                                .uri(uriEquipos))

                                .route("docs-socios", r -> r
                                                .path("/docs/socios")
                                                .filters(f -> f.setPath("/v3/api-docs"))
                                                .uri(uriSocios))

                                .build();
        }
}