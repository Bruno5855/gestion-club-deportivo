package ar.edu.utn.frc.backend.grupo76.ms_agendas.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.AgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.services.AgendaService;

@Tag(name = "Agendas", description = "Consulta y generación de agendas mensuales de las instalaciones deportivas.")
@RestController
@RequestMapping("/api/agendas")
public class AgendaController {
    private final AgendaService agendaService;

    public AgendaController(AgendaService agendaService) {
        this.agendaService = agendaService;
    }

    @Operation(summary = "Listar agendas de una instalación", description = "Devuelve todas las agendas registradas para la instalación. Acceso: Administrador, Entrenador y Socio.")
    @ApiResponse(responseCode = "200", description = "Agendas obtenidas correctamente")
    @GetMapping("/instalaciones-deportivas/{idInstalacion}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<AgendaDTO>> findAllByInstalacionDeportiva(@Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer idInstalacion) {
        return ResponseEntity.ok(agendaService.findAllByInstalacionDeportiva(idInstalacion));
    }

    @Operation(summary = "Listar agendas activas de una instalación", description = "Consulta las agendas activas de la instalación deportiva. Acceso: Administrador, Entrenador y Socio.")
    @ApiResponse(responseCode = "200", description = "Agendas activas obtenidas correctamente")
    @GetMapping ("/instalaciones-deportivas/{idInstalacion}/activas")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<AgendaDTO>> findAllActivasByInstalacionDeportiva(@Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer idInstalacion) {
        return ResponseEntity.ok(agendaService.findAllActivasByInstalacionDeportiva(idInstalacion));
    }

    //Endpoint para probar la generacion de agendas mensuales automaticas.
    @Operation(summary = "Generar agendas mensuales", description = "Genera las agendas y sus turnos para el mes indicado en las instalaciones con una definición vigente. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Agendas mensuales generadas correctamente")
    @PostMapping("/generar-agendas-mensuales")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<String> generarAgendasMensuales(@Parameter(description = "Mes para el que se generarán las agendas (1 a 12)", example = "11") @RequestParam Integer mesSeleccionado) {
        agendaService.generarAgendasMensuales(mesSeleccionado);
        return ResponseEntity.ok("Agendas mensuales generadas correctamente.");
    }

    
}
