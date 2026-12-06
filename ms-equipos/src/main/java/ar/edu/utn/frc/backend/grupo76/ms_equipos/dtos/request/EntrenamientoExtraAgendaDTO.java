package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class EntrenamientoExtraAgendaDTO {
    private Integer idEntrenamiento;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer idDeporte;

    public EntrenamientoExtraAgendaDTO(
            Integer idEntrenamiento,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin,
            Integer idDeporte) {
        this.idEntrenamiento = idEntrenamiento;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.idDeporte = idDeporte;
    }
}
