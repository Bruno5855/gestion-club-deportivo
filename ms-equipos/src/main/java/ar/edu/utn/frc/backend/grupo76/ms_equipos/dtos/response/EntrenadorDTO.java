package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class EntrenadorDTO {
    private Integer id;
    private String nombre;
    private String apellido;
    private Integer dni;
    private boolean activo;

    public EntrenadorDTO(Integer id, String nombre, String apellido, Integer dni, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.activo = activo;
    }
}

