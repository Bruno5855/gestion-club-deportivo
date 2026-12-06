package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@AllArgsConstructor
@NoArgsConstructor 
public class ValidacionClimaticaDTO {
    private Boolean compatible;
    private List<String> motivos;
}
