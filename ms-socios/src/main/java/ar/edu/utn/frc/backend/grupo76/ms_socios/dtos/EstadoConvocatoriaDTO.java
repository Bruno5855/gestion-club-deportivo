package ar.edu.utn.frc.backend.grupo76.ms_socios.dtos;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Socio;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EstadoConvocatoriaDTO {

    private Integer idSocio;
    private String estadoSocio;
    private Boolean puedePartido;
    private Boolean puedeEntrenamiento;
    private String motivo;

    public EstadoConvocatoriaDTO(Socio socio, String estadoSocio, boolean puedePartido, boolean puedeEntrenamiento, String motivo) {
        this.idSocio = socio.getIdSocio();
        this.estadoSocio = estadoSocio;
        this.puedePartido = puedePartido;
        this.puedeEntrenamiento = puedeEntrenamiento;
        this.motivo = motivo;
    }
}