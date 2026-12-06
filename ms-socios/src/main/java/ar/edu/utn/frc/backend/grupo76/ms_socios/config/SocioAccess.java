package ar.edu.utn.frc.backend.grupo76.ms_socios.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.SocioRepository;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.CuotaRepository;

@Component("socioAccess")
public class SocioAccess {
    private final SocioRepository socios;
    private final CuotaRepository cuotas;

    public SocioAccess(SocioRepository socios, CuotaRepository cuotas) {
        this.socios = socios;
        this.cuotas = cuotas;
    }

    private String sub(Authentication authentication) {
        return authentication instanceof JwtAuthenticationToken jwt ? jwt.getToken().getSubject() : null;
    }

    public boolean propioSocio(Integer id, Authentication authentication) {
        String subject = sub(authentication);
        return subject != null && socios.existsByIdSocioAndKeycloakId(id, subject);
    }

    public boolean propioDni(Integer dni, Authentication authentication) {
        String subject = sub(authentication);
        return subject != null && socios.existsByDniAndKeycloakId(dni, subject);
    }

    public boolean propiaCuota(Integer id, Authentication authentication) {
        String subject = sub(authentication);
        return subject != null && cuotas.existsByIdAndSocio_KeycloakId(id, subject);
    }
}
