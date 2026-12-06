package ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Convocatoria;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Integer> {

    public boolean existsByIdSocioAndPartido_Id(int idSocio, int idPartido);

    @Query("""
            SELECT c.partido.id
            FROM Convocatoria c
            WHERE c.idSocio = :idSocio
              AND c.partido.equipo.id = :idEquipo
            """)
    List<Integer> findPartidoIdsBySocioIdAndEquipoId(
            @Param("idSocio") Integer idSocio,
            @Param("idEquipo") Integer idEquipo);

    public List<Convocatoria> findByPartido_Id(int idPartido);

    public List<Convocatoria> findByIdSocio(Integer idSocio);

    public boolean existsByPartido_Id(Integer idPartido);

    public void deleteByPartido_Id(Integer idPartido);

    public void deleteByIdSocioAndPartido_Id(Integer idSocio, Integer idPartido);

    public void deleteByIdSocio(Integer idSocio);
}
