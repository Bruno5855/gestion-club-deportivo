package ar.edu.utn.frc.backend.grupo76.ms_agendas.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.DetalleDefinicionAgenda;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.DetalleDefinicionAgendaRepository;

@Service
public class DetalleDefinicionAgendaService {
    private final DetalleDefinicionAgendaRepository detalleDefinicionAgendaRepository;

    public DetalleDefinicionAgendaService(DetalleDefinicionAgendaRepository detalleDefinicionAgendaRepository) {
        this.detalleDefinicionAgendaRepository = detalleDefinicionAgendaRepository;
    }

    public List<DetalleDefinicionAgenda> findAll() {
        return detalleDefinicionAgendaRepository.findAll();
    }

    public Optional<DetalleDefinicionAgenda> findById(Integer id) {
        return detalleDefinicionAgendaRepository.findById(id);
    }

    public DetalleDefinicionAgenda save(DetalleDefinicionAgenda detalleDefinicionAgenda) {
        return detalleDefinicionAgendaRepository.save(detalleDefinicionAgenda);
    }

    public void deleteById(Integer id) {
        detalleDefinicionAgendaRepository.deleteById(id);
    }
}
