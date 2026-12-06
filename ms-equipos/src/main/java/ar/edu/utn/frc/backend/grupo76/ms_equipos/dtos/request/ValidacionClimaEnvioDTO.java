
package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ValidacionClimaEnvioDTO {
    private Double precipitacionMm;
    private Double vientoKmh;
    private Double rafagasKmh;
    private Double sensacionTermicaC;
    private Integer codigoMetereologico;

    public  ValidacionClimaEnvioDTO(Double precipitacionMm, Double vientoKmh, Double rafagasKmh, Double sensacionTermicaC, Integer codigoMetereologico) {
        this.precipitacionMm = precipitacionMm;
        this.vientoKmh = vientoKmh;
        this.rafagasKmh = rafagasKmh;
        this.sensacionTermicaC = sensacionTermicaC;
        this.codigoMetereologico = codigoMetereologico;
    }
}
