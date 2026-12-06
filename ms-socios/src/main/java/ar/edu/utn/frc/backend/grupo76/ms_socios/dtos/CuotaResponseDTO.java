
package ar.edu.utn.frc.backend.grupo76.ms_socios.dtos;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Cuota;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Mes;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({
    "idSocio",
    "nombreApellido",
    "id",
    "anio",
    "mes",
    "monto",
    "fechaCreacion",
    "fechaPago",
    "fechaVencimiento",
    "estado"
})
public class CuotaResponseDTO {

    private Integer id;
    private Integer anio;
    private Mes mes;
    private String estado;
    private Double monto;
    private LocalDate fechaCreacion;
    private LocalDate fechaPago;
    private LocalDate fechaVencimiento;
    private Integer idSocio;
    private String nombreApellido;

    
    public CuotaResponseDTO(Cuota cuota) {
        this.id = cuota.getId();
        this.anio = cuota.getAnio();
        this.mes = cuota.getMes();
        this.estado = cuota.getEstado().getNombre();
        this.monto = cuota.getMonto();
        this.fechaCreacion = cuota.getFechaCreacion();
        this.fechaPago = cuota.getFechaPago();
        this.fechaVencimiento = cuota.getFechaVencimiento();
        this.idSocio = cuota.getSocio().getIdSocio();
        this.nombreApellido = cuota.getSocio().getApellido() + ", " + cuota.getSocio().getNombre();
    }
}
