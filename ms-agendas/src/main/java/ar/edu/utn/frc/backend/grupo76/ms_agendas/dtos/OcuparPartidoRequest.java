package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class OcuparPartidoRequest {

    @NotNull
    private LocalDate fecha;

    @NotNull
    private LocalTime horaInicio;

    @NotNull
    private LocalTime horaFin;

    @NotNull
    @Positive
    private Integer idDeporte;

    @NotNull
    @Positive
    private Integer idPartido;
}
