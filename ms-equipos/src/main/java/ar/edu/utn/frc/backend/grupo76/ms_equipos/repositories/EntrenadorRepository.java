package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Entrenador;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EntrenadorRepository extends JpaRepository<Entrenador, Integer> {

    boolean existsByIdAndKeycloakId(Integer id, String keycloakId);

    boolean existsByDni(Integer dni);

    boolean existsByDniAndIdNot(Integer dni, int idEntrenador);

    boolean existsByNombreAndApellido(String nombre, String apellido);

    boolean existsByNombreAndApellidoAndIdNot(String nombre, String apellido, int idEntrenador);

}
