package ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.Mes;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Agenda;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Turno;

public interface TurnoRepository extends JpaRepository<Turno, Integer> {
    List<Turno> findByAgenda(Agenda agenda);

    List<Turno> findByAgenda_MesAndAgenda_Anio(Mes mes, Integer anio);

    List<Turno> findByIdEntrenamiento(Integer idEntrenamiento);

    List<Turno> findByIdPartido(Integer idPartido);

    @Query("""
            SELECT DISTINCT t
            FROM Turno t
            JOIN t.cambioEstados c
            WHERE c.fechaHoraFin IS NULL
              AND c.estado.nombre IN ('DISPONIBLE', 'RESERVADO')
              AND (
                  t.fecha < :fechaActual
                  OR (
                      t.fecha = :fechaActual
                      AND t.horaFin <= :horaActual
                  )
              )
            """)
    List<Turno> findTurnosPendientesDeFinalizar(
            @Param("fechaActual") LocalDate fechaActual,
            @Param("horaActual") LocalTime horaActual);
}
