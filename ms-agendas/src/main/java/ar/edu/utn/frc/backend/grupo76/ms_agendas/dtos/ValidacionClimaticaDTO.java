package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class ValidacionClimaticaDTO {
    private boolean compatible;
    private List<String> motivos;
}
