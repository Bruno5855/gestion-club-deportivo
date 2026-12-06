package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.time.LocalTime;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.DiaSemana;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class DetalleDefinicionAgendaDTO {
    @NotNull
    private LocalTime horaInicio;
    @NotNull
    private LocalTime horaFin;
    @NotNull
    private DiaSemana diaSemana;
}
