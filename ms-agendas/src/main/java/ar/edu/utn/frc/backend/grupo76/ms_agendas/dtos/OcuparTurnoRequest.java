package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class OcuparTurnoRequest {
    private Integer idUsuario;
    private Integer idEntrenamiento;
    private Integer idPartido;
}
