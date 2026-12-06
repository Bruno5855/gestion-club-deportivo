package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.CategoriaEdad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaEdadRepository extends JpaRepository<CategoriaEdad, Integer> {

    boolean existsByNombre(String nombre);

    boolean existsByNombreAndIdNot(String nombre, Integer id);
}
