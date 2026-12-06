package ar.edu.utn.frc.backend.grupo76.ms_equipos.controllers;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.EntrenadorService;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenadorAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenadorDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenadorUsuarioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoConcretoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EquipoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.PartidoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/entrenadores")
@Tag(name = "Entrenadores", description = "Operaciones sobre entrenadores")
@Validated
public class EntrenadorController {
    private final EntrenadorService entrenadorService;

    public EntrenadorController(EntrenadorService entrenadorService) {
        this.entrenadorService = entrenadorService;
    }

    @GetMapping("/{id}/equipos")
    @Operation(summary = "Consultar equipos de un entrenador", description = "Obtiene los equipos asociados al entrenador identificado por idEntrenador. El identificador debe ser positivo.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioEntrenador(#id, authentication))")
    public ResponseEntity<List<EquipoDTO>> obtenerEquiposPorIdEntrenador(@PathVariable @Positive int id) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenadorService.getEquiposByIdEntrenador(id));
    }

    @GetMapping("/{id}/entrenamientos")
    @Operation(summary = "Consultar entrenamientos de un entrenador", description = "Obtiene los entrenamientos de los equipos asociados al entrenador identificado por idEntrenador. El identificador debe ser positivo.")
    @PreAuthorize("""
            hasRole('Administrador')
            or (hasRole('Entrenador')
                and @entrenadorAccess.propioEntrenador(#id, authentication))
            """)
    public ResponseEntity<List<EntrenamientoConcretoDTO>> obtenerEntrenamientosPorIdEntrenador(
            @PathVariable @Positive int id) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenadorService.getEntrenamientosByIdEntrenador(id));
    }

    @GetMapping("/{id}/partidos")
    @Operation(summary = "Consultar partidos de un entrenador", description = "Obtiene los partidos de los equipos asociados al entrenador identificado por idEntrenador. El identificador debe ser positivo.")
    @PreAuthorize("""
            hasRole('Administrador')
            or (hasRole('Entrenador')
                and @entrenadorAccess.propioEntrenador(#id, authentication))
            """)
    public ResponseEntity<List<PartidoDTO>> obtenerPartidosPorIdEntrenador(@PathVariable @Positive int id) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenadorService.getPartidosByIdEntrenador(id));
    }

    @GetMapping("{idEntrenador}/equipos/{idEquipo}/partidos")
    @Operation(summary = "Consultar partidos de un equipo de un entrenador", description = "Obtiene los partidos del equipo identificado por idEquipo asociado al entrenador identificado por idEntrenador. Ambos identificadores deben ser positivos.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioEntrenador(#idEntrenador, authentication) and hasRole('Entrenador') and @entrenadorAccess.propioEquipo(#idEquipo, authentication))")
    public ResponseEntity<List<PartidoDTO>> obtenerPartidosPorIdEntrenadorYIdEquipo(
            @PathVariable @Positive int idEntrenador, @PathVariable @Positive int idEquipo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(entrenadorService.getPartidosByIdEntrenadorAndIdEquipo(idEntrenador, idEquipo));
    }

    @GetMapping("{idEntrenador}/equipos/{idEquipo}/entrenamientos")
    @Operation(summary = "Consultar entrenamientos de un equipo de un entrenador", description = "Obtiene los entrenamientos del equipo identificado por idEquipo asociado al entrenador identificado por idEntrenador. Ambos identificadores deben ser positivos.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioEntrenador(#idEntrenador, authentication) and hasRole('Entrenador') and @entrenadorAccess.propioEquipo(#idEquipo, authentication))")
    public ResponseEntity<List<EntrenamientoConcretoDTO>> obtenerEntrenamientosPorIdEntrenadorYIdEquipo(
            @PathVariable @Positive int idEntrenador, @PathVariable @Positive int idEquipo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(entrenadorService.getEntrenamientosByIdEntrenadorAndIdEquipo(idEntrenador, idEquipo));
    }

    @GetMapping("")
    @Operation(summary = "Consultar entrenadores", description = "Obtiene todos los entrenadores registrados en el sistema.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<EntrenadorDTO>> obtenerEntrenadores() {
        return ResponseEntity.status(HttpStatus.OK).body(entrenadorService.getAllEntrenadores());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar entrenador por ID", description = "Obtiene la información del entrenador identificado por idEntrenador. El identificador debe ser positivo.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioEntrenador(#id, authentication))")
    public ResponseEntity<EntrenadorDTO> obtenerEntrenadorById(@PathVariable @Positive int id) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenadorService.getEntrenadorById(id));
    }

    @PostMapping("")
    @Operation(summary = "Registrar un nuevo entrenador", description = "Registra un nuevo entrenador en el sistema con la información proporcionada.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EntrenadorUsuarioDTO> registrarEntrenador(
            @Valid @RequestBody EntrenadorAltaDTO entrenadorAltaDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(entrenadorService.createEntrenador(entrenadorAltaDTO));
    }

    @PutMapping("/{id}/alta")
    @Operation(summary = "Activar un entrenador", description = "Activa al entrenador identificado por idEntrenador. El identificador debe ser positivo."

    )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EntrenadorDTO> activarEntrenador(@PathVariable @Positive int id) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenadorService.activateEntrenador(id));
    }

    @PutMapping("/{id}/baja")
    @Operation(summary = "Desactivar un entrenador", description = "Desactiva al entrenador identificado por idEntrenador. El identificador debe ser positivo.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EntrenadorDTO> desactivarEntrenador(@PathVariable @Positive int id) {
        ;
        return ResponseEntity.status(HttpStatus.OK).body(entrenadorService.desactivateEntrenador(id));
    }

    @PutMapping("/{id}/actualizar")
    @Operation(summary = "Actualizar información de un entrenador", description = "Actualiza la información del entrenador identificado por idEntrenador con los datos proporcionados. El identificador debe ser positivo.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EntrenadorDTO> actualizarEntrenador(@PathVariable @Positive int id,
            @Valid @RequestBody EntrenadorAltaDTO entrenadorAltaDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenadorService.updateEntrenador(id, entrenadorAltaDTO));

    }
}
