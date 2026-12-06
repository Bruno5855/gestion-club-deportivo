package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor
public class EquipoAltaDTO {

    @NotBlank(message = "El género es obligatorio.")
    @Pattern(regexp = "MASCULINO|FEMENINO", message = "El género debe ser MASCULINO o FEMENINO.")
    private String genero;

    @NotNull(message = "La categoría de edad es obligatoria.")
    @Positive(message = "El ID de la categoría de edad debe ser positivo.")
    private Integer idCategoriaEdad;

    @NotNull(message = "El deporte es obligatorio.")
    @Positive(message = "El ID del deporte debe ser positivo.")
    private Integer idDeporte;

    public EquipoAltaDTO(String genero, Integer idCategoriaEdad, Integer idDeporte) {
        this.genero = genero;
        this.idCategoriaEdad = idCategoriaEdad;
        this.idDeporte = idDeporte;
    }
}
