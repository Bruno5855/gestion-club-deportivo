package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter 
public class SociosEquipoDTO {
    private int idEquipo;
    private List<SocioDTO> socios;

    public SociosEquipoDTO(int idEquipo, List<SocioDTO> socios) {
        this.idEquipo = idEquipo;
        this.socios = socios;
    }
}
