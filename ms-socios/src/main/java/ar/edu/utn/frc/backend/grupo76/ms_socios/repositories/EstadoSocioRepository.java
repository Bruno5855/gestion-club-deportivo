package ar.edu.utn.frc.backend.grupo76.ms_socios.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.EstadoSocio;

@Repository
public interface EstadoSocioRepository extends JpaRepository<EstadoSocio, String> {
}
