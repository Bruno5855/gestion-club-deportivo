package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@Schema(description = "Datos necesarios para registrar o actualizar un entrenador.")
public class EntrenadorAltaDTO {

    @NotBlank
    @Schema(description = "Nombre del entrenador.", example = "Martín", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotBlank
    @Schema(description = "Apellido del entrenador.", example = "Pérez", requiredMode = Schema.RequiredMode.REQUIRED)
    private String apellido;

    @NotNull
    @Positive
    @Schema(description = "DNI del entrenador.", example = "30123456", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer dni;

    public EntrenadorAltaDTO(String nombre, String apellido, Integer dni) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
    }
}
