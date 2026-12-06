package ar.edu.utn.frc.backend.grupo76.ms_equipos.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.ClimaApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.ValidacionClimaEnvioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.ReporteClimaActividades1h4h;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.ControlClimaticoService;

@RestController
@RequestMapping("/api/clima")
public class ClimaController {

    private final ControlClimaticoService controlClimaticoService;
    private final ClimaApiClient climaApiClient;

    public ClimaController(
            ControlClimaticoService controlClimaticoService,
            ClimaApiClient climaApiClient) {
        this.controlClimaticoService = controlClimaticoService;
        this.climaApiClient = climaApiClient;
    }

    // PRUEBA
    @PostMapping("/prueba/controlar-actividades")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<ReporteClimaActividades1h4h> ejecutarControlActividades() {
        return ResponseEntity.ok().body(controlClimaticoService.controlarActividades());
    }

    // PRUEBA
    @GetMapping("/prueba/obtener-pronostico/{fechaHoraInicio}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<ValidacionClimaEnvioDTO> obtenerPronostico(@PathVariable LocalDateTime fechaHoraInicio) {
        return ResponseEntity.ok().body(climaApiClient.obtenerPronostico(fechaHoraInicio));
    }
}