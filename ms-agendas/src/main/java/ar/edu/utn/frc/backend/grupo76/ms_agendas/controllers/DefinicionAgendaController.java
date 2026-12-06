package ar.edu.utn.frc.backend.grupo76.ms_agendas.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.CrearDefinicionAgendaRequest;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.DefinicionAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.services.DefinicionAgendaService;
import jakarta.validation.Valid;

@Tag(name = "Definiciones de agenda", description = "Administración de las reglas horarias y vigencia de las agendas.")
@RestController
@RequestMapping("/api/definiciones-agenda")
public class DefinicionAgendaController {
    private final DefinicionAgendaService definicionAgendaService;

    public DefinicionAgendaController(DefinicionAgendaService definicionAgendaService) {
        this.definicionAgendaService = definicionAgendaService;
    }

    @Operation(summary = "Crear una definición de agenda", description = "Registra la duración de los turnos, la vigencia y los detalles horarios de una instalación. Acceso: Administrador.")
    @ApiResponse(responseCode = "201", description = "Definición de agenda creada")
    @PostMapping 
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<DefinicionAgendaDTO> crearDefinicionAgenda(@Valid @RequestBody CrearDefinicionAgendaRequest definicionAgenda) {
        return ResponseEntity.status(201).body(definicionAgendaService.save(definicionAgenda));
    }


    @Operation(summary = "Activar una definición de agenda", description = "Marca la definición como vigente, verificando que la instalación no tenga otra definición vigente. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Definición de agenda activada")
    @PatchMapping("{id}/vigente")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<DefinicionAgendaDTO> actualizarVigenciaDefinicionAgenda(@Parameter(description = "Identificador de la definición de agenda", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(definicionAgendaService.actualizarVigencia(id));
    }

    @Operation(summary = "Desactivar una definición de agenda", description = "Marca la definición de agenda indicada como no vigente. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Definición de agenda desactivada")
    @PatchMapping("{id}/no-vigente")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<DefinicionAgendaDTO> actualizarNoVigenciaDefinicionAgenda(@Parameter(description = "Identificador de la definición de agenda", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(definicionAgendaService.actualizarNoVigencia(id));
    }

    @Operation(summary = "Consultar la definición vigente", description = "Obtiene la definición de agenda vigente de una instalación deportiva. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Definición vigente obtenida")
    @GetMapping("/instalaciones-deportivas/{idInstalacionDeportiva}/vigente")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<DefinicionAgendaDTO> obtenerDefinicionAgendaVigentePorInstalacionDeportiva(@Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer idInstalacionDeportiva) {
        return ResponseEntity.ok(definicionAgendaService.obtenerDefinicionAgendaVigentePorInstalacionDeportiva(idInstalacionDeportiva));
    }

    @Operation(summary = "Listar definiciones de una instalación", description = "Obtiene todas las definiciones de agenda asociadas a una instalación deportiva. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Definiciones de agenda obtenidas")
    @GetMapping("/instalaciones-deportivas/{idInstalacionDeportiva}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<DefinicionAgendaDTO>> obtenerDefinicionAgendaPorInstalacionDeportiva(@Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer idInstalacionDeportiva) {
        return ResponseEntity.ok(definicionAgendaService.obtenerDefinicionesAgendaPorInstalacionDeportiva(idInstalacionDeportiva));
    }
   
}
