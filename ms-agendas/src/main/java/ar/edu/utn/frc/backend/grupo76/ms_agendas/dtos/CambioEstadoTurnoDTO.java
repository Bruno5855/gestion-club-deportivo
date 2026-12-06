package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class CambioEstadoTurnoDTO {
    private String estado;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;
}
