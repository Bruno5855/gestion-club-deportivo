package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@Schema(description = "Datos necesarios para crear o actualizar una categoría de edad.")
public class CategoriaEdadAltaDTO {

    @NotBlank
    @Schema(description = "Nombre identificador de la categoría.", example = "Sub-18", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @NotNull
    @PositiveOrZero
    @Schema(description = "Edad mínima incluida en la categoría.", example = "16", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer edadMinima;

    @NotNull
    @PositiveOrZero
    @Schema(description = "Edad máxima incluida en la categoría.", example = "18", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer edadMaxima;

    public CategoriaEdadAltaDTO(String nombre, Integer edadMinima, Integer edadMaxima) {
        this.nombre = nombre;
        this.edadMinima = edadMinima;
        this.edadMaxima = edadMaxima;
    }
}
