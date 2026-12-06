package ar.edu.utn.frc.backend.grupo76.ms_socios.repositories;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Cuota;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Mes;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Socio;

@Repository
public interface CuotaRepository extends JpaRepository<Cuota, Integer> {
    List<Cuota> findBySocio_IdSocio(Integer idSocio);

    boolean existsByIdAndSocio_KeycloakId(Integer id, String keycloakId);

    long countBySocio_IdSocioAndEstado_Nombre(Integer idSocio, String estadoNombre);
 
    List<Cuota> findByEstadoNombre(String string);

    boolean existsBySocioAndMesAndAnio(Socio socio, Mes mes, Integer anio);

    @Query("""
    select c.socio.idSocio from Cuota c where c.anio = :anio and c.mes = :mes
    """)
    Set<Integer> findSocioIdWithCuota( @Param("anio") Integer anio, @Param("mes") Mes mes);
}
