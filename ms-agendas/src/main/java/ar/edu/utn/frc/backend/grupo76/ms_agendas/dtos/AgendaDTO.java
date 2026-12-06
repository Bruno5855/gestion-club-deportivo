package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.Mes;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class AgendaDTO {
    private Integer anio;
    private Mes mes;
    private Integer cantidadTurnos;
    private Integer cantidadTurnosDisponibles;
    private Integer cantidadTurnosReservados;
    private Integer cantidadTurnosCancelados;
    private Integer cantidadTurnosFinalizados;
}
