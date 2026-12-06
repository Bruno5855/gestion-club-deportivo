package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter 
@Setter 
public class CrearInstalacionRequest {
    @NotBlank(message = "El tipo de instalacion es obligatoria")
    @Pattern (
        regexp = "^(CANCHA|PILETA|GIMNASIO)$", 
        message = "El tipo de instalacion debe ser uno de los siguientes: CANCHA, PILETA o GIMNASIO"
    )
    private String tipo;
    @NotBlank (message = "El nombre de la instalacion es obligatorio")
    private String nombre;
    @NotNull (message = "El campo techada no puede ser nulo")
    private Boolean techada;

    @NotNull(message = "El campo cerrada no puede ser nulo")
    private Boolean cerrada;
    private Integer idDeporte;
}
