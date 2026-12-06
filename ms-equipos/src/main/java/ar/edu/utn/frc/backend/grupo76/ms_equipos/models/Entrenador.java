package ar.edu.utn.frc.backend.grupo76.ms_equipos.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity 
@Table (name = "ENTRENADORES")
@NoArgsConstructor 
@Getter 
@Setter 
public class Entrenador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column (nullable = false, unique = true)
    private Integer dni;

    @Column(nullable = false)
    private boolean activo = true;

    @OneToMany(mappedBy = "entrenador")
    private List<Equipo> equipos;

    @Column(unique = true)
    private String keycloakId;
}