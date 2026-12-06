package ar.edu.utn.frc.backend.grupo76.ms_socios.models;

import java.time.LocalDate;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table(name = "CUOTAS", uniqueConstraints = {@UniqueConstraint(name = "uk_cuotas_socio_anio_mes", columnNames = {"socio_id", "anio", "mes"})})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder 
public class Cuota {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column (unique = true)
    private Integer id;

    private Integer anio;

    private Mes mes;

    @ManyToOne @JoinColumn (name = "estado", referencedColumnName = "nombre") @NotNull 
    private EstadoCuota estado;

    private Double monto;

    private LocalDate fechaCreacion;
    private LocalDate fechaPago;
    private LocalDate fechaVencimiento;

    @ManyToOne @JoinColumn(name = "socio_id", nullable = false, referencedColumnName = "id_socio")
    private Socio socio;

}
