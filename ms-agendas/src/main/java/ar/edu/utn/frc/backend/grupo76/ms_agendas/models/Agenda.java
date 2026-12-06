package ar.edu.utn.frc.backend.grupo76.ms_agendas.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.Mes;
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
import lombok.Data;

@Entity 
@Table(name = "AGENDAS")
@Data 
public class Agenda {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer anio;

    @Enumerated (EnumType.STRING)
    @Column (nullable = false)
    private Mes mes;

    @ManyToOne 
    @JoinColumn (name = "id_instalacion_deportiva", nullable = false)
    private InstalacionDeportiva instalacionDeportiva;

    @OneToMany(mappedBy = "agenda")
    private List<Turno> turnos;

    @ManyToOne 
    @JoinColumn (name = "id_definicion_agenda", nullable = false)
    private DefinicionAgenda definicionAgenda;

    public Integer getCantidadTurnos() {
        return turnos == null ? 0 : turnos.size();
    }

    private Integer contarPorEstado(String nombre) {
        if (turnos == null) return 0;
        return (int) turnos.stream().filter(turno -> turno.getEstadoActual() != null
                && nombre.equals(turno.getEstadoActual().getNombre())).count();
    }

    public Integer getCantidadTurnosDisponibles() { return contarPorEstado("DISPONIBLE"); }
    public Integer getCantidadTurnosReservados() { return contarPorEstado("RESERVADO"); }
    public Integer getCantidadTurnosCancelados() { return contarPorEstado("CANCELADO"); }
    public Integer getCantidadTurnosFinalizados() { return contarPorEstado("FINALIZADO"); }

    public boolean estaDisponible(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        if (turnos == null || fecha == null || horaInicio == null || horaFin == null
                || !horaInicio.isBefore(horaFin)) return false;
        LocalTime cursor = horaInicio;
        var coincidentes = turnos.stream()
                .filter(turno -> fecha.equals(turno.getFecha()))
                .filter(turno -> turno.getHoraInicio().isBefore(horaFin)
                        && turno.getHoraFin().isAfter(horaInicio))
                .sorted(java.util.Comparator.comparing(Turno::getHoraInicio)).toList();
        if (coincidentes.isEmpty()) return false;
        for (Turno turno : coincidentes) {
            if (!cursor.equals(turno.getHoraInicio()) || turno.getEstadoActual() == null
                    || !"DISPONIBLE".equals(turno.getEstadoActual().getNombre())) return false;
            cursor = turno.getHoraFin();
        }
        return cursor.equals(horaFin);
    }
}
