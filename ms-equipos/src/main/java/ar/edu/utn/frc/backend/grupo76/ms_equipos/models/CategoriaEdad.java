package ar.edu.utn.frc.backend.grupo76.ms_equipos.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "CATEGORIAS_EDAD")
@NoArgsConstructor 
@Getter 
@Setter
public class CategoriaEdad {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column (nullable = false, unique = true)
    private String nombre;

    @Column (nullable = false)
    private Integer edadMinima;

    @Column (nullable = false)
    private Integer edadMaxima;

    @Column (nullable = false)
    private boolean activa;
}
