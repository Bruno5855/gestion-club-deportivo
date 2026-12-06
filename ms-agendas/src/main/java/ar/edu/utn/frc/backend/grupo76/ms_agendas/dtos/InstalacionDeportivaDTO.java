package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class InstalacionDeportivaDTO {
    private Integer id;
    private String nombre;
    private String tipo;
    private Boolean techada;
    private Boolean cerrada;
    private String deporte;
}
