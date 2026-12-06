package ar.edu.utn.frc.backend.grupo76.ms_equipos.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.DeporteAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.DeporteDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.DeporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/deportes")
@Tag (name = "Deportes", description = "Operaciones sobre deportes")
public class DeporteController {
    private final DeporteService deporteService;

    public DeporteController(DeporteService deporteService) {
        this.deporteService = deporteService;
    }

    @GetMapping ("/{id}")
        @Operation(
            summary = "Consultar un deporte por ID",
            description = "Obtiene los datos del deporte identificado por id."
        )
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioEquipos', 'ServicioAgendas', 'ServicioSocios')")
    public ResponseEntity<DeporteDTO> obtenerDeporteById(@PathVariable int id) {
        return ResponseEntity.status(HttpStatus.OK).body(deporteService.getDeporteById(id));
    }

    @GetMapping ("")
    @Operation(
            summary = "Consultar todos los deportes",
            description = "Obtiene los datos de todos los deportes."
        )
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioAgendas', 'ServicioSocios')")
    public ResponseEntity<List<DeporteDTO>> obtenerDeportes() {
        return ResponseEntity.status(HttpStatus.OK).body(deporteService.getAllDeportes());
    }

    @PostMapping ("")
    @Operation(
            summary = "Registrar un deporte",
            description = "Registra un deporte. El nombre debe ser único y no nulo."
        )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<DeporteDTO> registrarDeporte(@Valid @RequestBody DeporteAltaDTO deporteDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(deporteService.createDeporte(deporteDTO));
    }   
    
    @PutMapping ("/{id}/alta")
    @Operation(
            summary = "Activar un deporte",
            description = "Activa un deporte identificado por id."
        )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<DeporteDTO> activarDeporte(@PathVariable int id) {
        return ResponseEntity.status(HttpStatus.OK).body(deporteService.activateDeporte(id));
    }

    @PutMapping ("/{id}/baja")
    @Operation(
            summary = "Desactivar un deporte",
            description = "Desactiva un deporte identificado por id."
        )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<DeporteDTO> desactivarDeporte(@PathVariable int id) {
        return ResponseEntity.status(HttpStatus.OK).body(deporteService.deactivateDeporte(id));
    }

    @PutMapping ("/{id}")
    @Operation(
            summary = "Modificar un deporte",
            description = "Modifica los datos de un deporte identificado por id."
        )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<DeporteDTO> actualizarDeporte(@PathVariable int id, @Valid @RequestBody DeporteAltaDTO deporteDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(deporteService.updateDeporte(id, deporteDTO));
    }
}
