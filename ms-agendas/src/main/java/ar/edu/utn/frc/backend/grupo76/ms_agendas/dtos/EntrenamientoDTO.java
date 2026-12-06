package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter 
@Setter 
public class EntrenamientoDTO {
    private Integer id;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private Integer idInstalacionDeportiva;

    public EntrenamientoDTO(Integer id, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Integer idInstalacionDeportiva) {
        this.id = id;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.idInstalacionDeportiva = idInstalacionDeportiva;
    }
}
