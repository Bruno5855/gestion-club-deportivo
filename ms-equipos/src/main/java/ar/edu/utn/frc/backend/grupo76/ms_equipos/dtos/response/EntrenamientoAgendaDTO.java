package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class EntrenamientoAgendaDTO {
    private int id;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int idInstalacionDeportiva;
    private String estado;

    public EntrenamientoAgendaDTO(int id, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, int idInstalacionDeportiva, String estado) {
        this.id = id;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.idInstalacionDeportiva = idInstalacionDeportiva;
        this.estado = estado;
    }
}
