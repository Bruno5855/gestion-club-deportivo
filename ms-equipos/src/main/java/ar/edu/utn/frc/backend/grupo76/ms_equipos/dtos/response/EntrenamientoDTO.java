package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.time.LocalTime;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.DiaSemana;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class EntrenamientoDTO {
    private Integer id;
    private DiaSemana diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String nombreEquipo;
    private InstalacionDeportivaDTO instalacionDeportivaPrevista;

    public EntrenamientoDTO(Integer id, DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin, String nombreEquipo, InstalacionDeportivaDTO instalacionDeportivaPrevista) {
        this.id = id;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.nombreEquipo = nombreEquipo;
        this.instalacionDeportivaPrevista = instalacionDeportivaPrevista;
    }
}
