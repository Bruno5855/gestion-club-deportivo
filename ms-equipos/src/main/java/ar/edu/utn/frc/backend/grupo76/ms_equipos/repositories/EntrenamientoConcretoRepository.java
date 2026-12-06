package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.EntrenamientoConcreto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface EntrenamientoConcretoRepository extends JpaRepository<EntrenamientoConcreto, Integer> {

    boolean existsByIdAndEquipo_Entrenador_KeycloakId(Integer id, String keycloakId);

    List<EntrenamientoConcreto> findByEquipo_Id(Integer idEquipo);

    List<EntrenamientoConcreto> findByEquipo_Entrenador_Id(Integer idEntrenador);

    boolean existsByEquipo_Id(Integer idEquipo);

    boolean existsByEntrenamiento_IdAndFecha(Integer id, LocalDate fecha);

    List<EntrenamientoConcreto> findByCancelacionReservaPendienteTrue();

    @Query("""
            SELECT ec
            FROM EntrenamientoConcreto ec
            WHERE ec.estado.nombre = 'PROGRAMADO'
              AND (ec.fecha < :fecha OR (ec.fecha = :fecha AND ec.horaFin <= :hora))
            """)
    List<EntrenamientoConcreto> findProgramadosTerminados(
            @Param("fecha") LocalDate fecha,
            @Param("hora") LocalTime hora);
}
