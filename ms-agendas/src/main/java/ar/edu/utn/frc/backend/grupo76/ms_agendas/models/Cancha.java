package ar.edu.utn.frc.backend.grupo76.ms_agendas.models;

import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "canchas")
@PrimaryKeyJoinColumn (name = "id")
@Getter 
@Setter 
public class Cancha extends InstalacionDeportiva {
    private Integer idDeporte;

    @Override 
    public boolean estaDisponibleDefinicion(String diaSemana, LocalTime horaInicio, LocalTime horaFin, Integer idDeporte) {
        if (this.idDeporte != null && !this.idDeporte.equals(idDeporte)) {
            return false; // La cancha no es del deporte solicitado
        }
        return super.estaDisponibleDefinicion(diaSemana, horaInicio, horaFin, idDeporte);
    }
}
