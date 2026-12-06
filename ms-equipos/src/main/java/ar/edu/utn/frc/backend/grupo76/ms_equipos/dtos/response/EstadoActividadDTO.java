package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EstadoActividadDTO {
    private Integer id;
    private String nombre;
    private boolean activo;

    public EstadoActividadDTO(Integer id, String nombre, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.activo = activo;
    }
}
