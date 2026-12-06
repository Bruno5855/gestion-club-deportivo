package ar.edu.utn.frc.backend.grupo76.ms_equipos.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "PARTIDOS")
@NoArgsConstructor
@Getter
@Setter
public class Partido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    @NotNull
    private LocalDate fecha;

    @Column(nullable = false)
    @NotNull
    private LocalTime horaInicio;

    @Column(nullable = false)
    @NotNull
    private LocalTime horaFin;

    @Column(nullable = false)
    private boolean esLocal;

    @NotBlank
    @Column(nullable = false)
    private String rival;

    @PositiveOrZero
    private Integer resultadoPropio;

    @PositiveOrZero
    private Integer resultadoRival;

    @ManyToOne
    @JoinColumn(name = "id_estado", nullable = false)
    private EstadoActividad estado;

    @ElementCollection
    @CollectionTable(name = "PARTIDOS_MOTIVOS", joinColumns = @JoinColumn(name = "id_partido"))
    @Column(name = "motivos")
    private List<String> motivos;

    @ManyToOne
    @JoinColumn(name = "id_equipo", nullable = false)
    private Equipo equipo;

    @Column(nullable = true)
    private Integer idInstalacionDeportivaPrevista;

    @Column(nullable = false)
    private boolean controlClimatico4hRealizado = false;

    @Column(nullable = false)
    private boolean controlClimatico1hRealizado = false;

    @Column(nullable = false)
    private boolean suspendidoPorClima = false;

    @Column(nullable = false)
    private boolean cancelacionReservaPendiente = false;

    public boolean esFechaValidaParaRegistro() {
        LocalDateTime fechaHoraPartido = LocalDateTime.of(fecha, horaInicio);
        return !fechaHoraPartido.isBefore(
                LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba")).plusHours(24));
    }

    public String getNombreEstado() {
        return estado.getNombre();
    }
}
