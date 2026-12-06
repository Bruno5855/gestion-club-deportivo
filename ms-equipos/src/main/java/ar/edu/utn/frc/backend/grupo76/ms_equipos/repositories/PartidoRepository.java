package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Partido;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartidoRepository extends JpaRepository<Partido, Integer> {

    boolean existsByIdAndEquipo_Entrenador_KeycloakId(Integer id, String keycloakId);

    public List<Partido> findByEquipoId(int id);

    boolean existsByEquipo_Id(Integer idEquipo);

    List<Partido> findByCancelacionReservaPendienteTrue();

}
