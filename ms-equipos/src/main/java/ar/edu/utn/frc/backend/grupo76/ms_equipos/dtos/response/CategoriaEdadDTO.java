package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class CategoriaEdadDTO {
    private Integer id;
    private String nombre;
    private String rangoEdad;
    private boolean activo;

    public CategoriaEdadDTO(Integer id, String nombre, String rangoEdad, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.rangoEdad = rangoEdad;
        this.activo = activo;
    }
}
