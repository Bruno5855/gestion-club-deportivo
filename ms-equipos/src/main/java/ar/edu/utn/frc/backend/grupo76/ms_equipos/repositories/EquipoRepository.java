package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Equipo;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipoRepository extends JpaRepository<Equipo, Integer> {
    boolean existsByIdAndEntrenador_KeycloakId(Integer id, String keycloakId);

    List<Equipo> findByActivoTrue();

    List<Equipo> findByEntrenador_IdAndActivoTrue(int idEntrenador);

    long countByEntrenadorIdAndActivoTrue(Integer id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT equipo FROM Equipo equipo WHERE equipo.id = :idEquipo AND equipo.activo = true")
    Optional<Equipo> findActiveByIdForUpdate(@Param("idEquipo") Integer idEquipo);
}
