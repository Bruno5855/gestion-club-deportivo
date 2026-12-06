package ar.edu.utn.frc.backend.grupo76.ms_agendas.models;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "gimnasios")
@PrimaryKeyJoinColumn (name = "id")
@Getter 
@Setter 
public class Gimnasio extends InstalacionDeportiva {
    
}
