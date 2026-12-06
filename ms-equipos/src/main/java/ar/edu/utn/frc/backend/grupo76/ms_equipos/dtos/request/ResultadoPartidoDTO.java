package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class ResultadoPartidoDTO {
    @NotNull 
    @PositiveOrZero
    private Integer resultadoPropio;

    @NotNull 
    @PositiveOrZero
    private Integer resultadoRival;

    public ResultadoPartidoDTO(Integer resultadoPropio, Integer resultadoRival) {
        this.resultadoPropio = resultadoPropio;
        this.resultadoRival = resultadoRival;
    }
}
