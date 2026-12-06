package ar.edu.utn.frc.backend.grupo76.ms_socios.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "ESTADOS_CUOTAS")
@Getter @Setter @NoArgsConstructor 
public class EstadoCuota {

    @Id @Column(nullable = false)
    private String nombre;

    public EstadoCuota(String nombre) {
        this.nombre = nombre;
    }
}
