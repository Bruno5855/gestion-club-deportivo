package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InstalacionDeportivaDTO {
    private String nombre;
    private String tipo;
    private boolean techada;
    private boolean cerrada;
    private String deporte;

    public InstalacionDeportivaDTO(String nombre, String tipo, boolean techada, boolean cerrada, String deporte) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.techada = techada;
        this.cerrada = cerrada;
        this.deporte = deporte;
    }
}
