package ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.enums.Mes;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Agenda;

public interface AgendaRepository extends JpaRepository<Agenda, Integer> {
        public List<Agenda> findAllByInstalacionDeportiva_Id(Integer idInstalacion);

        @Query("""
                        SELECT a
                        FROM Agenda a
                        WHERE a.instalacionDeportiva.id = :idInstalacion
                        AND a.anio = :anioActual
                        AND (a.mes = :mesActual OR a.mes = :mesSiguiente)
                        """)
        List<Agenda> findByInstalacionDeportivaAndActuales(
                        @Param("idInstalacion") Integer idInstalacion,
                        @Param("anioActual") Integer anioActual,
                        @Param("mesActual") Mes mesActual,
                        @Param("mesSiguiente") Mes mesSiguiente);

        boolean existsByInstalacionDeportivaIdAndAnioAndMes(
                        Integer idInstalacion,
                        Integer anio,
                        Mes mes);
        
        Agenda findByInstalacionDeportiva_IdAndAnioAndMes(
                        Integer idInstalacion,
                        Integer anio,
                        Mes mes);

}
