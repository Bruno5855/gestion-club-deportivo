package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter; 
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor
public class EntrenamientoConcretoAltaDTO {
    @NotNull(message = "La fecha es obligatoria.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "uuuu-M-d")
    private LocalDate fecha;

    @NotNull(message = "La hora de inicio es obligatoria.")
    private LocalTime horaInicio;

    @NotNull(message = "La hora de fin es obligatoria.")
    private LocalTime horaFin;

    @NotNull(message = "El equipo es obligatorio.")
    @Positive(message = "El ID del equipo debe ser positivo.")
    private Integer idEquipo;

    @NotNull(message = "La instalación es obligatoria.")
    @Positive(message = "El ID de la instalación debe ser positivo.")
    private Integer idInstalacion;

    @JsonIgnore
    @AssertTrue(message = "La fecha y hora de inicio del entrenamiento deben ser futuras.")
    public boolean isFechaHoraInicioFutura() {
        return fecha == null
                || horaInicio == null
                || LocalDateTime.of(fecha, horaInicio)
                        .isAfter(LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba")));
    }

    public EntrenamientoConcretoAltaDTO(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, Integer idEquipo, Integer idInstalacion) {
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.idEquipo = idEquipo;
        this.idInstalacion = idInstalacion;
    }

}
