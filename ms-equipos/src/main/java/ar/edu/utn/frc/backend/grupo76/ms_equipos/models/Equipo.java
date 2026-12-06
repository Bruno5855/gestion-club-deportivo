package ar.edu.utn.frc.backend.grupo76.ms_equipos.models;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity 
@Table (name = "EQUIPOS")
@NoArgsConstructor 
@Getter 
@Setter 
public class Equipo {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column (nullable = false)
    private Year anio;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean activo = true;

    @OneToMany (mappedBy = "equipo")
    private List<Entrenamiento> entrenamientos = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Genero genero;

    @ManyToOne
    @JoinColumn (name = "id_categoria_edad", nullable = false)
    private CategoriaEdad categoriaEdad;

    @ManyToOne 
    @JoinColumn (name = "id_deporte", nullable = false)
    private Deporte deporte;

    @ManyToOne
    @JoinColumn (name = "id_entrenador", nullable = true)
    private Entrenador entrenador;

    @OneToMany (mappedBy = "equipo")
    private List<Partido> partidos = new ArrayList<>();

    public void agregarEntrenamiento(Entrenamiento entrenamiento) {
        if (entrenamientos == null) {
            entrenamientos = new ArrayList<>();
        }
        entrenamientos.add(entrenamiento);
        entrenamiento.setEquipo(this);
    }

    public void agregarPartido(Partido partido) {
        if (partidos == null) {
            partidos = new ArrayList<>();
        }
        partidos.add(partido);
        partido.setEquipo(this);
    }

    public String getNombre() {
        return deporte.getNombre() + " " + categoriaEdad.getNombre() + " " + genero.name() + " " + anio;
    }

    public int getEdadMinima() {
        return categoriaEdad.getEdadMinima();
    }

    public int getEdadMaxima() {
        return categoriaEdad.getEdadMaxima();
    }
}
