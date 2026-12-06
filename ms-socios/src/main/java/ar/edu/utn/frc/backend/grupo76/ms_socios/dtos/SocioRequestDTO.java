package ar.edu.utn.frc.backend.grupo76.ms_socios.dtos;

import java.time.LocalDate;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Genero;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SocioRequestDTO {

    @NotBlank
    private String nombre;

    @NotBlank
    private String apellido;

    @NotNull @Positive
    private Integer dni;

    @NotNull @Past
    private LocalDate fechaNacimiento;

    @NotNull 
    private Genero genero;

    @NotNull @Positive
    private Integer idEquipo;
}
