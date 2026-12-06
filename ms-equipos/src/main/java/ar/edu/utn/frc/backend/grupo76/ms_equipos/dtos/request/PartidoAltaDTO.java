package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@Schema(description = "Datos necesarios para programar un partido.")
public class PartidoAltaDTO {
    @NotNull
    @Future
    @Schema(description = "Fecha futura en que se jugará el partido.", example = "2026-11-15", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fecha;

    @NotNull
    @Schema(description = "Hora de inicio del partido.", example = "18:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime horaInicio;

    @NotNull
    @Schema(description = "Hora de finalización del partido.", example = "20:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalTime horaFin;

    @NotNull
    @Schema(description = "Indica si el partido se juega en condición de local.", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean esLocal;

    @NotBlank
    @Schema(description = "Nombre del equipo rival.", example = "Club Ejemplo", requiredMode = Schema.RequiredMode.REQUIRED)
    private String rival;

    @NotNull
    @Positive
    @Schema(description = "Identificador de un equipo existente.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer idEquipo;

    @Positive
    @Schema(description = "Identificador de la instalación deportiva prevista.", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer idInstalacionDeportivaPrevista;

    public PartidoAltaDTO(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Boolean esLocal, String rival, Integer idEquipo, Integer idInstalacionDeportivaPrevista) {
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.esLocal = esLocal;
        this.rival = rival;
        this.idEquipo = idEquipo;
        this.idInstalacionDeportivaPrevista = idInstalacionDeportivaPrevista;
    }
}
