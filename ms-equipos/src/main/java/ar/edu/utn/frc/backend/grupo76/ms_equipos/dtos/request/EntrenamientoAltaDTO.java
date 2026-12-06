package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import java.time.LocalTime;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.DiaSemana;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@Schema(description = "Datos necesarios para registrar un entrenamiento recurrente semanal.")
public class EntrenamientoAltaDTO {

    @NotNull
    @Schema(description = "Día de la semana en que se realiza el entrenamiento.", example = "LUNES", requiredMode = Schema.RequiredMode.REQUIRED)
    private DiaSemana diaSemana;

    @NotNull
    @Schema(description = "Hora de inicio del entrenamiento.", example = "18:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime horaInicio;

    @NotNull
    @Schema(description = "Hora de finalización del entrenamiento.", example = "19:30:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime horaFin;

    @NotNull 
    @Positive 
    @Schema(description = "Identificador de un equipo existente.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer idEquipo;

    @NotNull 
    @Positive
    @Schema(description = "Identificador de una instalación deportiva existente.", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer idInstalacionDeportivaPrevista;

    public EntrenamientoAltaDTO(DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin, Integer idEquipo, Integer idInstalacionDeportivaPrevista) {
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.idEquipo = idEquipo;
        this.idInstalacionDeportivaPrevista = idInstalacionDeportivaPrevista;
    }
}
