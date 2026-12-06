package ar.edu.utn.frc.backend.grupo76.ms_socios.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "ESTADOS_SOCIOS")
@Getter @Setter @NoArgsConstructor 
public class EstadoSocio {

    @Id @Column(nullable = false)
    private String nombre;

    public EstadoSocio(String nombre) {
        this.nombre = nombre;
    }
}
