package ar.edu.utn.frc.backend.grupo76.ms_socios.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Socio;

@Repository
public interface SocioRepository extends JpaRepository<Socio, Integer> {

    boolean existsByIdSocioAndKeycloakId(Integer idSocio, String keycloakId);

    boolean existsByDniAndKeycloakId(Integer dni, String keycloakId);

    boolean existsByDni(Integer dni);

    boolean existsByDniAndIdSocioNot(Integer dni, Integer idSocio);
    
    List<Socio> findByEstado_Nombre(String nombreEstado);

    Optional<Socio> findByDni(Integer dni);

    Optional<Socio> findByKeycloakId(String keycloakId);

    long countByEstado_Nombre(String nombreEstado);
}