package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import java.time.LocalDate;
import java.time.LocalTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Fecha y horario para reprogramar un entrenamiento concreto.")
public class EntrenamientoConcretoReprogramacionDTO {

    @NotNull
    @Future
    @Schema(description = "Nueva fecha futura del entrenamiento.", example = "2026-11-15", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fecha;

    @NotNull
    @Schema(description = "Nueva hora de inicio.", example = "18:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime horaInicio;

    @NotNull
    @Schema(description = "Nueva hora de finalización.", example = "20:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime horaFin;
}
