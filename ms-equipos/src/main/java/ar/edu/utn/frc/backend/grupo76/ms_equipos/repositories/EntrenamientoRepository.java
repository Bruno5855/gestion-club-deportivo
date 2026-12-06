package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Entrenamiento;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EntrenamientoRepository extends JpaRepository<Entrenamiento, Integer> {

    boolean existsByIdAndEquipo_Entrenador_KeycloakId(Integer id, String keycloakId);

    List<Entrenamiento> findByEquipo_Id(Integer idEquipo);

    List<Entrenamiento> findAllByVigenteTrue();

    boolean existsByEquipo_Id(Integer idEquipo);

    @Modifying
    @Query("UPDATE Entrenamiento entrenamiento SET entrenamiento.vigente = false "
            + "WHERE entrenamiento.equipo.id = :idEquipo AND entrenamiento.vigente = true")
    int desactivarVigentesByEquipoId(@Param("idEquipo") Integer idEquipo);
}
