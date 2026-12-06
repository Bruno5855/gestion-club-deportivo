package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor 
@Getter 
@Setter 
public class DefinicionAgendaDTO {
    private Integer id;
    private Integer duracionTurno;
    private Boolean vigente;
    private String nombreInstalacionDeportiva;
}
