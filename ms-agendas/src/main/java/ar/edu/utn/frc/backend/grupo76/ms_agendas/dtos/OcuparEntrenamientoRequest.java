package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data 
public class OcuparEntrenamientoRequest {
    @NotNull
    private LocalDate fecha;
    @NotNull
    private LocalTime horaInicio;
    @NotNull
    private LocalTime horaFin;
    @NotNull @Positive
    private Integer idDeporte;
    @NotNull @Positive
    private Integer idEntrenamiento;
}
