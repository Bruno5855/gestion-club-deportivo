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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.CambioEstadoTurnoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.TurnoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.services.TurnoService;

@Tag(name = "Turnos", description = "Consultas, ocupación y cambios de estado de los turnos deportivos.")
@RestController
@RequestMapping("/api/turnos")
public class TurnoController {
    private final TurnoService turnoService;

    public TurnoController(TurnoService turnoService) {
        this.turnoService = turnoService;
    }

    @Operation(summary = "Listar turnos de una instalación por mes", description = "Consulta los turnos de una instalación deportiva para el mes solicitado. Acceso: Administrador, Entrenador y Socio.")
    @ApiResponse(responseCode = "200", description = "Turnos obtenidos correctamente")
    @GetMapping("/instalaciones-deportivas/{idInstalacion}")
    @PreAuthorize("hasAnyRole('Administrador')")
    public ResponseEntity<List<TurnoDTO>> obtenerTurnosByInstalacionDeportivaYMes(@Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer idInstalacion,
            @Parameter(description = "Mes a consultar (1 a 12)", example = "11") @RequestParam Integer mes) {
        return ResponseEntity.ok(turnoService.findByInstalacionDeportivaAndMes(idInstalacion, mes));
    }

    @Operation(summary = "Consultar un turno", description = "Obtiene los datos y el estado actual de un turno por identificador. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Turno obtenido correctamente")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Administrador')")
    public ResponseEntity<TurnoDTO> obtenerTurnoById(@Parameter(description = "Identificador del turno", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(turnoService.findById(id));
    }

    @Operation(summary = "Consultar el historial de estados de un turno", description = "Lista los cambios de estado registrados para el turno. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Historial de estados obtenido")
    @GetMapping("/{id}/historial-estado")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<CambioEstadoTurnoDTO>> obtenerHistorialEstadoTurno(@Parameter(description = "Identificador del turno", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(turnoService.obtenerHistorialEstados(id));
    }

    @Operation(summary = "Cancelar un turno", description = "Cancela el turno identificado y devuelve su estado actualizado. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Turno cancelado")
    @PutMapping("/{id}/cancelado")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<TurnoDTO> cancelarTurno(@Parameter(description = "Identificador del turno", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(turnoService.cancelarTurno(id));
    }

    @Operation(summary = "Liberar un turno", description = "Libera el turno identificado y devuelve su estado actualizado. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Turno liberado")
    @PutMapping("/{id}/liberado")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<TurnoDTO> liberarTurno(@Parameter(description = "Identificador del turno", example = "1") @PathVariable Integer id) {
        return ResponseEntity.ok(turnoService.liberarTurno(id));
    }

    @Operation (summary = "Obtener turnos de un entrenamiento", description = "Consulta los turnos asociados a un entrenamiento específico. Acceso: Administrador")
    @ApiResponse(responseCode = "200", description = "Turnos obtenidos correctamente")
    @GetMapping("/entrenamientos/{idEntrenamiento}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<TurnoDTO>> obtenerTurnosByEntrenamiento(@Parameter(description = "Identificador del entrenamiento", example = "1") @PathVariable Integer idEntrenamiento) {
        return ResponseEntity.ok(turnoService.findByEntrenamiento(idEntrenamiento));
    }

    @Operation (summary = "Obtener turnos de un partido", description = "Consulta los turnos asociados a un partido específico. Acceso: Administrador")
    @ApiResponse(responseCode = "200", description = "Turnos obtenidos correctamente")
    @GetMapping("/partidos/{idPartido}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<TurnoDTO>> obtenerTurnosByPartido(@Parameter(description = "Identificador del partido", example = "1") @PathVariable Integer idPartido) {
        return ResponseEntity.ok(turnoService.findByPartido(idPartido));
    }

}
