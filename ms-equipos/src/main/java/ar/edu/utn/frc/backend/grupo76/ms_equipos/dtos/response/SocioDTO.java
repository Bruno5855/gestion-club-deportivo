package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class SocioDTO {
    @JsonAlias("nroSocio")
    private Integer idSocio;
    private String nombre;
    private String apellido;
    private Integer dni;

    public SocioDTO(Integer idSocio, String nombre, String apellido, Integer dni) {
        this.idSocio = idSocio;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
    }
}