package ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.DefinicionAgenda;

public interface DefinicionAgendaRepository extends JpaRepository<DefinicionAgenda, Integer> {
    public boolean existsByInstalacionDeportiva_IdAndVigente(Integer idInstalacionDeportiva, boolean vigente);
    public DefinicionAgenda findByInstalacionDeportiva_IdAndVigente(Integer idInstalacionDeportiva, boolean vigente);
    public List<DefinicionAgenda> findByInstalacionDeportiva_Id(Integer idInstalacionDeportiva);
}
