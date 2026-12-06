package ar.edu.utn.frc.backend.grupo76.ms_socios.dtos;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@Builder
@NoArgsConstructor 
public class AltaSocioResponseDTO {
    private SocioResponseDTO socio;
    private String username;
    private String passwordTemporal;


    public AltaSocioResponseDTO(SocioResponseDTO socio, String username, String passwordTemporal) {
        this.socio = socio;
        this.username = username;
        this.passwordTemporal = passwordTemporal;
    }
}
