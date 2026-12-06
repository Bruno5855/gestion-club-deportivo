package ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class PronosticoHorarioDTO {
    private Double precipitacionMm;
    private Double vientoKmh;
    private Double rafagasKmh;
    private Double sensacionTermicaC;
    private Integer codigoMetereologico;
}
