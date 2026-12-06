package ar.edu.utn.frc.backend.grupo76.ms_agendas.models;

import java.time.LocalTime;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.DiaSemana;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "DETALLES_DEFINICIONES_AGENDAS")
@Data
public class DetalleDefinicionAgenda {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DiaSemana diaSemana;

    private LocalTime horaInicio;
    private LocalTime horaFin;

    @ManyToOne
    @JoinColumn(name = "id_definicion_agenda", nullable = false)
    private DefinicionAgenda definicionAgenda;

    public Integer cantidadDeTurnos(Integer duracionTurno) {
        int minutosTotales = (horaFin.getHour() * 60 + horaFin.getMinute())
                - (horaInicio.getHour() * 60 + horaInicio.getMinute());
        return minutosTotales / duracionTurno;
    }

    public boolean estaDisponible(
            LocalTime horaInicio,
            LocalTime horaFin) {

        if (horaInicio == null || horaFin == null) {
            return false;
        }

        if (!horaInicio.isBefore(horaFin)) {
            return false;
        }

        if (horaInicio.isBefore(this.horaInicio)
                || horaFin.isAfter(this.horaFin)) {
            return false;
        }

        return true;
    }
}
