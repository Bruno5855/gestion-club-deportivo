package ar.edu.utn.frc.backend.grupo76.ms_equipos.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "PARTICIPANTES")
@NoArgsConstructor 
@Getter 
@Setter 
public class Participante {

    @Id
    private Integer idSocio;

    @ManyToOne 
    @JoinColumn (name = "id_equipo", nullable = false)
    private Equipo equipo;
}
