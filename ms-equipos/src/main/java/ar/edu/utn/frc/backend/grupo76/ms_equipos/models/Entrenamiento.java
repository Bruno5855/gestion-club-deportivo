package ar.edu.utn.frc.backend.grupo76.ms_equipos.models;

import java.time.LocalTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table (name = "ENTRENAMIENTOS")
@NoArgsConstructor 
@Getter 
@Setter 
public class Entrenamiento {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column (nullable = false)
    private DiaSemana diaSemana;

    @Column (nullable = false)
    private LocalTime horaInicio;

    @Column (nullable = false)
    private LocalTime horaFin;

    @ManyToOne
    @JoinColumn(name = "id_equipo", nullable = false)
    private Equipo equipo;

    @Column (nullable = false)
    private Integer idInstalacionDeportivaPrevista;

    @Column (nullable = false)
    private boolean vigente;

    @OneToMany(mappedBy = "entrenamiento")
    private List<EntrenamientoConcreto> entrenamientosConcretos;
}
