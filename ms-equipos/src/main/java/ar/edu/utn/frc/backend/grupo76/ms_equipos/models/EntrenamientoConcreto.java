package ar.edu.utn.frc.backend.grupo76.ms_equipos.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ENTRENAMIENTOS_CONCRETOS")
@NoArgsConstructor
@Getter
@Setter
public class EntrenamientoConcreto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_entrenamiento", referencedColumnName = "id", nullable = true)
    private Entrenamiento entrenamiento;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private LocalTime horaInicio;

    @Column(nullable = false)
    private LocalTime horaFin;

    @ManyToOne
    @JoinColumn(name = "id_estado", nullable = false)
    private EstadoActividad estado;

    @ElementCollection
    @CollectionTable(name = "ENTRENAMIENTO_MOTIVOS", joinColumns = @JoinColumn(name = "id_entrenamiento_concreto"))
    @Column(name = "motivos")
    private List<String> motivos;

    @ManyToOne
    @JoinColumn(name = "id_equipo", nullable = false)
    private Equipo equipo;

    @Column(name = "id_instalacion_deportiva", nullable = false)
    private Integer idInstalacionDeportiva;

    @Column(nullable = false)
    private boolean controlClimatico4hRealizado = false;

    @Column(nullable = false)
    private boolean controlClimatico1hRealizado = false;

    @Column(nullable = false)
    private boolean suspendidoPorClima = false;

    @Column(nullable = false)
    private boolean cancelacionReservaPendiente = false;
}
