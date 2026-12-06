package ar.edu.utn.frc.backend.grupo76.ms_equipos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient agendasRestClient(@Value("${app.agendas.base-url}") String baseUrl, ServiceTokenProvider tokens) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestInterceptor((request, body, execution) -> {
                    request.getHeaders().setBearerAuth(tokens.obtenerToken());
                    return execution.execute(request, body);
                })
                .build();
    }

    @Bean
    public RestClient sociosRestClient(@Value("${app.socios.base-url}") String baseUrl, ServiceTokenProvider tokens) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestInterceptor((request, body, execution) -> {
                    request.getHeaders().setBearerAuth(tokens.obtenerToken());
                    return execution.execute(request, body);
                })
                .build();
    }

    @Bean
    public RestClient climaRestClient(@Value("${app.clima.base-url}") String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }
}