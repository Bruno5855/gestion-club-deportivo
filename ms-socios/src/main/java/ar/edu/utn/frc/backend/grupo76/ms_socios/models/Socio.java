package ar.edu.utn.frc.backend.grupo76.ms_socios.models;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "SOCIOS")
@Getter @Setter @NoArgsConstructor 
public class Socio {

    @NotNull @Column(nullable = false)
    private String nombre;

    @NotNull @Column(nullable = false) 
    private String apellido;

    @NotNull @Column(nullable = false, unique = true) 
    private Integer dni;

    @NotNull @Column(nullable = false)
    private LocalDate fechaNacimiento;

    @NotNull @Column(nullable = false)
    private Genero genero;

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_socio")
    private Integer idSocio;

    @NotNull @Column(nullable = false) 
    private LocalDate fechaAlta;
    
    @ManyToOne @JoinColumn(name = "estado", referencedColumnName = "nombre") @NotNull 
    private EstadoSocio estado; 

    @OneToMany(mappedBy = "socio")
    private List<Cuota> cuotas;

    @NotNull @Column(nullable = false)
    private Integer idEquipo;

    @Column(unique = true)
    private String keycloakId;

    public int getEdad(LocalDate fechaActual) {
        
        if (fechaNacimiento == null) {
            return 0;
        }
        return Period.between(fechaNacimiento, fechaActual).getYears();
    }
}
