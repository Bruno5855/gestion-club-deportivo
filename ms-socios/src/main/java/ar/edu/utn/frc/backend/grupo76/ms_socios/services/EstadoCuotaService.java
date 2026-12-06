package ar.edu.utn.frc.backend.grupo76.ms_socios.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.EstadoCuota;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.EstadoCuotaRepository;

@Service
public class EstadoCuotaService {

    private final EstadoCuotaRepository estadoCuotaRepository;

    public EstadoCuotaService(EstadoCuotaRepository estadoCuotaRepository) {
        this.estadoCuotaRepository = estadoCuotaRepository;
    }

    public List<EstadoCuota> findAll() {
        return estadoCuotaRepository.findAll();
    }

    public Optional<EstadoCuota> findById(String nombre) {
        return estadoCuotaRepository.findById(nombre);
    }

    public EstadoCuota save(EstadoCuota estadoCuota) {
        return estadoCuotaRepository.save(estadoCuota);
    }

    public void deleteById(String nombre) {
        estadoCuotaRepository.deleteById(nombre);
    }
}
