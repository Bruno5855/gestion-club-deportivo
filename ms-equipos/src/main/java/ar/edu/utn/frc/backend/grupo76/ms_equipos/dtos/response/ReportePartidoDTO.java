package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Setter 
@Getter 
public class ReportePartidoDTO {
    private Integer idEquipo;
    private String nombreEquipo;
    private Integer anio;
    private Integer partidosJugados;
    private Integer ganados;
    private Integer empatados;
    private Integer perdidos;
    private Integer golesAFavor;
    private Integer golesEnContra;
    private Integer diferenciaGoles;
    private Double porcentajeVictorias;

    public ReportePartidoDTO(Integer idEquipo, String nombreEquipo, Integer anio, Integer partidosJugados, Integer ganados, Integer empatados, Integer perdidos, Integer golesAFavor, Integer golesEnContra) {
        this.idEquipo = idEquipo;
        this.nombreEquipo = nombreEquipo;
        this.anio = anio;
        this.partidosJugados = partidosJugados;
        this.ganados = ganados;
        this.empatados = empatados;
        this.perdidos = perdidos;
        this.golesAFavor = golesAFavor;
        this.golesEnContra = golesEnContra;
        this.diferenciaGoles = golesAFavor - golesEnContra;
        this.porcentajeVictorias = (partidosJugados > 0) ? (double) ganados / partidosJugados * 100 : 0.0;
    }
}
