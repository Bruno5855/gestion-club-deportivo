package ar.edu.utn.frc.backend.grupo76.ms_socios.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ar.edu.utn.frc.backend.grupo76.ms_socios.models.EstadoSocio;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.EstadoSocioRepository;

@Service
public class EstadoSocioService {

    private final EstadoSocioRepository estadoSocioRepository;

    public EstadoSocioService(EstadoSocioRepository estadoSocioRepository) {
        this.estadoSocioRepository = estadoSocioRepository;
    }

    public List<EstadoSocio> findAll() {
        return estadoSocioRepository.findAll();
    }

    public Optional<EstadoSocio> findById(String nombre) {
        return estadoSocioRepository.findById(nombre);
    }

    public EstadoSocio save(EstadoSocio estadoSocio) {
        return estadoSocioRepository.save(estadoSocio);
    }

    public void deleteById(String nombre) {
        estadoSocioRepository.deleteById(nombre);
    }
}
