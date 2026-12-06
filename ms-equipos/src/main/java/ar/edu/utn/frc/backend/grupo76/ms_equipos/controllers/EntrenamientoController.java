package ar.edu.utn.frc.backend.grupo76.ms_equipos.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenamientoAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.EntrenamientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping ("/api/entrenamientos")
@Tag (name = "Entrenamientos", description = "Operaciones sobre entrenamientos")
public class EntrenamientoController {
    private final EntrenamientoService entrenamientoService;

    public EntrenamientoController(EntrenamientoService entrenamientoService) {
        this.entrenamientoService = entrenamientoService;
    }

    @PostMapping ("")
    @Operation(
            summary = "Registrar un entrenamiento",
            description = "Registra un entrenamiento recurrente para un equipo con entrenador asignado, para un día de la semana y con hora de inicio y fin. La diferencia entre ambas horas debe ser múltiplo de 30 minutos."
        )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EntrenamientoDTO> registrarEntrenamiento(@Valid @RequestBody EntrenamientoAltaDTO entrenamientoAlta) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entrenamientoService.createEntrenamiento(entrenamientoAlta));
    }

    @GetMapping ("")
    @Operation(
            summary = "Obtener entrenamientos",
            description = "Obtiene todos los entrenamientos vigentes de todos los equipos, con información del horario, equipo e instalación. Si no hay entrenamientos vigentes, devuelve una lista vacía."
        )
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioAgendas')")
    public ResponseEntity<List<EntrenamientoDTO>> obtenerEntrenamientos() {
        return ResponseEntity.ok(entrenamientoService.getEntrenamientos());
    }

    @GetMapping ("/{id}")
    @Operation(
            summary = "Obtener entrenamiento por ID",
            description = "Obtiene un entrenamiento vigente por su ID, con información del horario, equipo e instalación. Si no existe un entrenamiento con ese ID, devuelve un error 404."
        )
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioAgendas') or (hasRole('Entrenador') and @entrenadorAccess.propioEntrenamiento(#id, authentication))")
    public ResponseEntity<EntrenamientoDTO> obtenerEntrenamientoPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(entrenamientoService.getEntrenamientoById(id));
    }

    @PutMapping ("/{id}")
    @Operation(
            summary = "Actualizar entrenamiento",
            description = "Actualiza un entrenamiento vigente por su ID, con información del horario, equipo e instalación. La diferencia entre la hora de inicio y fin debe ser múltiplo de 30 minutos. Si no existe un entrenamiento con ese ID, devuelve un error 404."
        )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EntrenamientoDTO> actualizarEntrenamiento(@PathVariable Integer id, @Valid @RequestBody EntrenamientoAltaDTO entrenamientoAlta) {
        return ResponseEntity.ok(entrenamientoService.updateEntrenamiento(id, entrenamientoAlta));
    }   


}
