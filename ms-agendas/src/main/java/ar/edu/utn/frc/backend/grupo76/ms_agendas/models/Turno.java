package ar.edu.utn.frc.backend.grupo76.ms_agendas.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table (name = "TURNOS")
@Data 
public class Turno {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id;
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;

    private Integer idEntrenamiento;
    private Integer idPartido;

    @ManyToOne 
    @JoinColumn (name = "id_instalacion_deportiva", nullable = false)
    private InstalacionDeportiva instalacionDeportiva;

    @OneToMany (mappedBy = "turno")
    private List<CambioEstadoTurno> cambioEstados;

    @ManyToOne
    @JoinColumn (name = "id_agenda", nullable = false)
    private Agenda agenda;

    public EstadoTurno getEstadoActual() {
        if (cambioEstados == null || cambioEstados.isEmpty()) {
            return null;
        }
        for (CambioEstadoTurno cambio : cambioEstados) {
            if (cambio.esActual()) {
                return cambio.getEstado();
            }
        }
        return null;
    }

    public Boolean estaDisponible() {
        EstadoTurno estadoActual = getEstadoActual();
        return estadoActual != null && estadoActual.getNombre().equals("DISPONIBLE");
    }
}