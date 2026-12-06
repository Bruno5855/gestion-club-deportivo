package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class CrearDefinicionAgendaRequest {
    @NotNull 
    private Integer duracionTurno;
    @NotNull 
    private Boolean vigente;
    @NotNull 
    private Integer idInstalacionDeportiva;
    @Valid @NotEmpty
    private List<DetalleDefinicionAgendaDTO> detalles;
}
