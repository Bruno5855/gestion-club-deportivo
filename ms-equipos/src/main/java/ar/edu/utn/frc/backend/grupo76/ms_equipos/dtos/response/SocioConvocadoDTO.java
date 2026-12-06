package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
@JsonIgnoreProperties(ignoreUnknown = true)
public class SocioConvocadoDTO {
    @JsonAlias("nroSocio")
    private Integer idSocio;
    private String nombre;
    private String apellido;
    private Integer dni;
    private String nombreEquipo;

    public SocioConvocadoDTO(Integer idSocio, String nombre, String apellido, Integer dni, String nombreEquipo) {
        this.idSocio = idSocio;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.nombreEquipo = nombreEquipo;
    }
}