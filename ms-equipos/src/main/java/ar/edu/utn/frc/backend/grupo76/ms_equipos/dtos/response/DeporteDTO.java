package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter
public class DeporteDTO {
    private Integer id;
    private boolean activo;
    private String nombre;

    public DeporteDTO(Integer id, boolean activo, String nombre) {
        this.id = id;
        this.activo = activo;
        this.nombre = nombre;
    }
}
