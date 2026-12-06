package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.time.Year;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EquipoDTO {
    private int id;
    private Year anio;
    private String genero;
    private String categoriaEdad;
    private String deporte;

    public EquipoDTO(int id, Year anio, String genero, String categoriaEdad, String deporte) {
        this.id = id;
        this.anio = anio;
        this.genero = genero;
        this.categoriaEdad = categoriaEdad;
        this.deporte = deporte;
    }
}  
