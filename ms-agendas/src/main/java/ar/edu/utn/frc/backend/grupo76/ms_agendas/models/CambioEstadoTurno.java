package ar.edu.utn.frc.backend.grupo76.ms_agendas.models;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity 
@Table (name = "CAMBIOS_ESTADO_TURNOS")
@Data 
public class CambioEstadoTurno {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id;
    
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;

    @ManyToOne 
    @JoinColumn (name = "id_estado", nullable = false)
    private EstadoTurno estado;

    @ManyToOne 
    @JoinColumn (name = "id_turno", nullable = false)
    private Turno turno;

    public boolean esActual() {
        return fechaHoraFin == null;
    }
}
