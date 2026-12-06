package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class SocioConvocatoriaDTO {

    private Integer idSocio;
    private String estadoSocio;
    private Boolean puedePartido;
    private Boolean puedeEntrenamiento;
    private String motivo;

    public SocioConvocatoriaDTO(Integer idSocio, String estadoSocio, Boolean puedePartido, Boolean puedeEntrenamiento, String motivo) {
        this.idSocio = idSocio;
        this.estadoSocio = estadoSocio;
        this.puedePartido = puedePartido;
        this.puedeEntrenamiento = puedeEntrenamiento;
        this.motivo = motivo;
    }
}