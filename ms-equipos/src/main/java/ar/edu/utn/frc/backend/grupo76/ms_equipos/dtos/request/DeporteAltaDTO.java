package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@Schema(description = "Datos necesarios para registrar o actualizar un deporte.")
public class DeporteAltaDTO {
    @NotBlank
    @Schema(description = "Nombre del deporte.", example = "Fútbol", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    public DeporteAltaDTO(String nombre) {
        this.nombre = nombre;
    }
}
