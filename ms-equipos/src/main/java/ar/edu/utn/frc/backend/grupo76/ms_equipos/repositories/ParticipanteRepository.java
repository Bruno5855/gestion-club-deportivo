package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Participante;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ParticipanteRepository extends JpaRepository<Participante, Integer> {
    List<Participante> findByEquipo_Id(Integer idEquipo);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT participante FROM Participante participante WHERE participante.idSocio = :idSocio")
    Optional<Participante> findByIdSocioForUpdate(@Param("idSocio") Integer idSocio);

    @Modifying
    @Query("DELETE FROM Participante participante WHERE participante.equipo.id = :idEquipo")
    int deleteAllByEquipoId(@Param("idEquipo") Integer idEquipo);

    boolean existsByIdSocioAndEquipo_Id(Integer idSocio, Integer idEquipo);
}