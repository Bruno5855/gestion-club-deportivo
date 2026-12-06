package ar.edu.utn.frc.backend.grupo76.ms_socios.dtos;

import java.time.LocalDate;
import java.time.Period;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class SocioPatchDTO {
    
    private String nombre;

    private String apellido;

    @Positive
    private Integer dni;

    @Past 
    private LocalDate fechaNacimiento;

    public int getEdad() {
        if (fechaNacimiento == null) {
            return 0;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }
}
