package ar.edu.utn.frc.backend.grupo76.ms_equipos.controllers;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EstadoActividadDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.EstadoActividadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/estados-actividad")
@Tag(name = "Estados de Actividad", description = "Operaciones sobre estados de actividad")
public class EstadoActividadController {
    private final EstadoActividadService estadoActividadService;

    public EstadoActividadController(EstadoActividadService estadoActividadService) {
        this.estadoActividadService = estadoActividadService;
    }

    @GetMapping("")
    @Operation(
            summary = "Consultar estados de actividad",
            description = "Obtiene todos los estados de actividad, incluidos los inactivos.")
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioAgendas', 'ServicioSocios')")
    public ResponseEntity<List<EstadoActividadDTO>> obtenerEstadosActividad() {
        return ResponseEntity.status(HttpStatus.OK).body(estadoActividadService.getEstadosActividad());
    }

    @GetMapping("/{idEstado}")
    @Operation(
            summary = "Consultar estado de actividad por ID",
            description = "Obtiene el estado de actividad identificado por idEstado.")
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioAgendas', 'ServicioSocios')")
    public ResponseEntity<EstadoActividadDTO> obtenerEstadoActividadPorId(
            @PathVariable Integer idEstado) {
        return ResponseEntity.status(HttpStatus.OK).body(estadoActividadService.getEstadoActividadById(idEstado));
    }

    @PutMapping("/{idEstado}/alta")
    @Operation(
            summary = "Dar de alta estado de actividad",
            description = "Activa el estado de actividad identificado por idEstado.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EstadoActividadDTO> activarEstadoActividad(
            @PathVariable Integer idEstado) {
        return ResponseEntity.status(HttpStatus.OK).body(estadoActividadService.activateEstadoActividad(idEstado));
    }

    @PutMapping("/{idEstado}/baja")
    @Operation(
            summary = "Dar de baja estado de actividad",
            description = "Marca como inactivo el estado de actividad identificado por idEstado sin eliminar su registro.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EstadoActividadDTO> darDeBajaEstadoActividad(
            @PathVariable Integer idEstado) {
        return ResponseEntity.status(HttpStatus.OK).body(estadoActividadService.deactivateEstadoActividad(idEstado));
    }
}
