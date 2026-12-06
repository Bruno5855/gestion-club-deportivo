package ar.edu.utn.frc.backend.grupo76.ms_agendas.models;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.ParametrosTurno;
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
@Table (name = "DEFINICIONES_AGENDAS")
@Data 
public class DefinicionAgenda {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id;
    private Integer duracionTurno;
    private Boolean vigente;

    @ManyToOne 
    @JoinColumn (name = "id_instalacion_deportiva", nullable = false)
    private InstalacionDeportiva instalacionDeportiva;

    @OneToMany (mappedBy = "definicionAgenda")
    private List<DetalleDefinicionAgenda> detalleDefinicionAgenda;

    public Map<String, ParametrosTurno> obtenerCantidadDeTurnosPorDia() {
        Map<String, ParametrosTurno> cantidadTurnosPorDia = new HashMap<>();
        detalleDefinicionAgenda.forEach(detalle -> {
            ParametrosTurno parametros = new ParametrosTurno(detalle.getHoraInicio(), this.duracionTurno, detalle.cantidadDeTurnos(this.duracionTurno));
            cantidadTurnosPorDia.put(detalle.getDiaSemana().name(), parametros);
        });
        return cantidadTurnosPorDia;
    }

    public boolean estaDisponibleDefinicion(String diaSemana, LocalTime horaInicio, LocalTime horaFin) {
        for (DetalleDefinicionAgenda detalle : detalleDefinicionAgenda) {
            if (detalle.getDiaSemana().name().equalsIgnoreCase(diaSemana)) {
                return detalle.estaDisponible(horaInicio, horaFin);
            }
        }
        return false; // No hay definición para el día especificado
    }
}
