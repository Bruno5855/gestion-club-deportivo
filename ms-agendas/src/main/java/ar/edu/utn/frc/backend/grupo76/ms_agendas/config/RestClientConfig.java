package ar.edu.utn.frc.backend.grupo76.ms_agendas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient equiposRestClient(@Value("${app.equipos.base-url}") String baseUrl, ServiceTokenProvider tokens) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestInterceptor((request, body, execution) -> {
                    request.getHeaders().setBearerAuth(tokens.obtenerToken());
                    return execution.execute(request, body);
                })
                .build();
    }
}
