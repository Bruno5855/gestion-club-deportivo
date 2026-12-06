package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class ConvocatoriaDTO {
    private Integer idPartido;
    private List<SocioConvocadoDTO> socios;
    
    public ConvocatoriaDTO(Integer idPartido, List<SocioConvocadoDTO> socios) {
        this.idPartido = idPartido;
        this.socios = socios;
    }
}
