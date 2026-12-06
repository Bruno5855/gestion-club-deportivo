package ar.edu.utn.frc.backend.grupo76.ms_equipos.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.*;

@Component("entrenadorAccess")
public class EntrenadorAccess {
    private final EntrenadorRepository entrenadores;
    private final EquipoRepository equipos;
    private final PartidoRepository partidos;
    private final EntrenamientoRepository entrenamientos;
    private final EntrenamientoConcretoRepository concretos;

    public EntrenadorAccess(EntrenadorRepository entrenadores, EquipoRepository equipos,
            PartidoRepository partidos, EntrenamientoRepository entrenamientos,
            EntrenamientoConcretoRepository concretos) {
        this.entrenadores = entrenadores;
        this.equipos = equipos;
        this.partidos = partidos;
        this.entrenamientos = entrenamientos;
        this.concretos = concretos;
    }

    private String sub(Authentication auth) {
        return auth instanceof JwtAuthenticationToken jwt ? jwt.getToken().getSubject() : null;
    }

    public boolean propioEntrenador(Integer id, Authentication auth) {
        String sub = sub(auth);
        return sub != null && entrenadores.existsByIdAndKeycloakId(id, sub);
    }
    public boolean propioEquipo(Integer id, Authentication auth) {
        String sub = sub(auth);
        return sub != null && equipos.existsByIdAndEntrenador_KeycloakId(id, sub);
    }
    public boolean propioPartido(Integer id, Authentication auth) {
        String sub = sub(auth);
        return sub != null && partidos.existsByIdAndEquipo_Entrenador_KeycloakId(id, sub);
    }
    public boolean propioEntrenamiento(Integer id, Authentication auth) {
        String sub = sub(auth);
        return sub != null && entrenamientos.existsByIdAndEquipo_Entrenador_KeycloakId(id, sub);
    }
    public boolean propioConcreto(Integer id, Authentication auth) {
        String sub = sub(auth);
        return sub != null && concretos.existsByIdAndEquipo_Entrenador_KeycloakId(id, sub);
    }
}
