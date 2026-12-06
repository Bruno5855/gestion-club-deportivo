package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
public class EntrenadorUsuarioDTO {
    private EntrenadorDTO entrenador;
    private String username;
    private String passwordTemporal;

    public EntrenadorUsuarioDTO(EntrenadorDTO entrenador, String username, String passwordTemporal) {
        this.entrenador = entrenador;
        this.username = username;
        this.passwordTemporal = passwordTemporal;
    }
}
