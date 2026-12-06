package ar.edu.utn.frc.backend.grupo76.ms_socios.dtos;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Genero;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Socio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({
    "idSocio",
    "nombre",
    "apellido",
    "dni",
    "fechaNacimiento",
    "genero",
    "fechaAlta",
    "estadoSocio",
    "idEquipo"
})
public class SocioResponseDTO {
    private String nombre;
    private String apellido;
    private Integer dni;
    private LocalDate fechaNacimiento;
    private Genero genero;
    private Integer idSocio;
    private LocalDate fechaAlta;
    private String estadoSocio;
    private Integer idEquipo;

    public SocioResponseDTO(Socio socio) {
        this.nombre = socio.getNombre();
        this.apellido = socio.getApellido();
        this.dni = socio.getDni();
        this.fechaNacimiento = socio.getFechaNacimiento();
        this.genero = socio.getGenero();
        this.idSocio = socio.getIdSocio();
        this.fechaAlta = socio.getFechaAlta();
        this.estadoSocio = socio.getEstado().getNombre();
        this.idEquipo = socio.getIdEquipo();
    }
}
