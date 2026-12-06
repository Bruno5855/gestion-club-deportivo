package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PartidoSocioDTO {
    private Integer idPartido;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private String rival;
    private boolean local;
    private String estado;
    private boolean esConvocado;
    private String nombreEquipo;
    private Integer resultadoLocal;
    private Integer resultadoVisitante;
    private List<String> motivos;

    public PartidoSocioDTO(Integer idPartido, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String rival, boolean local, String estado, boolean esConvocado, String nombreEquipo, Integer resultadoLocal, Integer resultadoVisitante, List<String> motivos) {
        this.idPartido = idPartido;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.rival = rival;
        this.local = local;
        this.estado = estado;
        this.esConvocado = esConvocado;
        this.nombreEquipo = nombreEquipo;
        this.resultadoLocal = resultadoLocal;
        this.resultadoVisitante = resultadoVisitante;
        this.motivos = motivos;
    }
}