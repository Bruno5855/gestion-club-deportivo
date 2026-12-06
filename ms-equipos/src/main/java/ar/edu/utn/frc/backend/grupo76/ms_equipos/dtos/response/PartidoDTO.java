package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PartidoDTO {
    private Integer id;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private boolean esLocal;
    private String rival;
    private Integer resultadoPropio;
    private Integer resultadoRival;
    private String estado;
    private List<String> motivos;
    private String equipo;
    private String instalacionDeportiva;

    public PartidoDTO(Integer id, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, boolean esLocal, String rival, Integer resultadoPropio, Integer resultadoRival, String estado, List<String> motivos, String equipo, String instalacionDeportiva) {
        this.id = id;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.esLocal = esLocal;
        this.rival = rival;
        this.resultadoPropio = resultadoPropio;
        this.resultadoRival = resultadoRival;
        this.estado = estado;
        this.motivos = motivos;
        this.equipo = equipo;
        this.instalacionDeportiva = instalacionDeportiva;
    }
}
