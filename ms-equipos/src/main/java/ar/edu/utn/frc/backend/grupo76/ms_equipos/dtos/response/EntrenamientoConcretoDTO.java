package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class EntrenamientoConcretoDTO {
    private int id;   
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String genero;
    private String categoriaEdad;
    private String deporte;
    private String instalacionDeportiva;
    private String estado;
    private List<String> motivos;

    public EntrenamientoConcretoDTO(int id, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String genero, String categoriaEdad, String deporte, String instalacionDeportiva, String estado, List<String> motivos) {
        this.id = id;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.genero = genero;
        this.categoriaEdad = categoriaEdad;
        this.deporte = deporte;
        this.instalacionDeportiva = instalacionDeportiva;
        this.estado = estado;
        this.motivos = motivos;
    }
}
    