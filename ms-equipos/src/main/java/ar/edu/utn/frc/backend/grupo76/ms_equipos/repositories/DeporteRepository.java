package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Deporte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeporteRepository extends JpaRepository<Deporte, Integer> {

    boolean existsByNombre(String nombre);
}
