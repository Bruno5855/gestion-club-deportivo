package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.EstadoTurno;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class TurnoDTO {
    private Integer id;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;

    private Integer idEntrenamiento;
    private Integer idPartido;

    private EstadoTurno estadoActual;
}
