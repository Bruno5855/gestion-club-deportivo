package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.time.LocalTime;

public record ParametrosTurno(
    LocalTime horaInicio,
    int duracionTurno,
    int cantidadTurnos
) {}
