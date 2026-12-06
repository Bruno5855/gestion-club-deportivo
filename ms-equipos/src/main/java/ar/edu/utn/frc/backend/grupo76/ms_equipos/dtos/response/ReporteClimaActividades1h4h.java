package ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReporteClimaActividades1h4h {
    private Integer cantidadCandidatosPartidos1h;
    private Integer cantidadModificadosPartidos1h;
    private Integer cantidadCandidatosPartidos4h;
    private Integer cantidadModificadosPartidos4h;
    private Integer cantidadCandidatosEntrenamientos1h;
    private Integer cantidadModificadosEntrenamientos1h;
    private Integer cantidadCandidatosEntrenamientos4h;
    private Integer cantidadModificadosEntrenamientos4h;

    public ReporteClimaActividades1h4h(Integer cantidadCandidatosPartidos1h, Integer cantidadModificadosPartidos1h,
            Integer cantidadCandidatosPartidos4h, Integer cantidadModificadosPartidos4h,
            Integer cantidadCandidatosEntrenamientos1h, Integer cantidadModificadosEntrenamientos1h,
            Integer cantidadCandidatosEntrenamientos4h, Integer cantidadModificadosEntrenamientos4h) {
        this.cantidadCandidatosPartidos1h = cantidadCandidatosPartidos1h;
        this.cantidadModificadosPartidos1h = cantidadModificadosPartidos1h;
        this.cantidadCandidatosPartidos4h = cantidadCandidatosPartidos4h;
        this.cantidadModificadosPartidos4h = cantidadModificadosPartidos4h;
        this.cantidadCandidatosEntrenamientos1h = cantidadCandidatosEntrenamientos1h;
        this.cantidadModificadosEntrenamientos1h = cantidadModificadosEntrenamientos1h;
        this.cantidadCandidatosEntrenamientos4h = cantidadCandidatosEntrenamientos4h;
        this.cantidadModificadosEntrenamientos4h = cantidadModificadosEntrenamientos4h;
    }
}