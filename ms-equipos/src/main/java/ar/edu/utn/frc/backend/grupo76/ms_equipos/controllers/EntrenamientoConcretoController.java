package ar.edu.utn.frc.backend.grupo76.ms_equipos.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenamientoConcretoReprogramacionDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenamientoConcretoAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoConcretoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.EntrenamientoConcretoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/entrenamientos-concretos")
@Tag(name = "Entrenamientos Concretos", description = "Operaciones sobre entrenamientos concretos")
public class EntrenamientoConcretoController {
    private final EntrenamientoConcretoService entrenamientoConcretoService;

    public EntrenamientoConcretoController(EntrenamientoConcretoService entrenamientoConcretoService) {
        this.entrenamientoConcretoService = entrenamientoConcretoService;
    }

    @GetMapping("/datos-agenda")
    @Operation(summary = "Consultar todos los entrenamientos para la agenda", description = "Obtiene los entrenamientos de todos los equipos con sus datos para la agenda.")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioAgendas')")
    public ResponseEntity<List<EntrenamientoAgendaDTO>> obtenerEntrenamientosAgenda() {
        return ResponseEntity.status(HttpStatus.OK).body(entrenamientoConcretoService.getEntrenamientosAgenda());
    }

    // PRUEBA
    @PostMapping("/generacion")
    @Operation(summary = "Generar entrenamientos concretos del mes siguiente a modo de prueba", description = "Genera los entrenamientos concretos del mes siguiente según los entrenamientos planificados de cada equipo.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<String> generarEntrenamientosConcretosDelMesSiguiente() {
        entrenamientoConcretoService.generateEntrenamientosConcretosDelMesSiguiente();
        return ResponseEntity.status(HttpStatus.OK).body("Entrenamientos concretos generados correctamente.");
    }

    @PatchMapping("/{id}/suspension")
    @Operation(summary = "Suspender entrenamiento concreto", description = "Suspende un entrenamiento concreto programado.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioConcreto(#id, authentication))")
    public ResponseEntity<EntrenamientoConcretoDTO> suspenderEntrenamientoConcreto(@PathVariable Integer id) {
        return ResponseEntity.ok(entrenamientoConcretoService.suspendEntrenamientoConcreto(id));
    }

    @PatchMapping("/{id}/cancelacion")
    @Operation(summary = "Cancelar entrenamiento concreto", description = "Cancela un entrenamiento concreto programado o suspendido.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioConcreto(#id, authentication))")
    public ResponseEntity<EntrenamientoConcretoDTO> cancelarEntrenamientoConcreto(@PathVariable Integer id) {
        return ResponseEntity.ok(entrenamientoConcretoService.cancelEntrenamientoConcreto(id));
    }

    @PatchMapping("/{id}/reprogramacion")
    @Operation(summary = "Reprogramar entrenamiento concreto", description = "Reprograma un entrenamiento concreto suspendido cuyo equipo tiene entrenador asignado. La nueva fecha debe ser futura y la duración positiva y múltiplo de 30 minutos.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioConcreto(#id, authentication))")
    public ResponseEntity<EntrenamientoConcretoDTO> reprogramarEntrenamientoConcreto(
            @PathVariable Integer id,
            @Valid @RequestBody EntrenamientoConcretoReprogramacionDTO dto) {
        return ResponseEntity.ok(entrenamientoConcretoService.rescheduleEntrenamientoConcreto(id, dto));
    }

    @GetMapping ("/socios/{idSocio}")
    @Operation(summary = "Consultar entrenamientos concretos por socio", description = "Obtiene todos los entrenamientos concretos en los que participa un socio.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Socio') and @participanteAccess.propioSocio(#idSocio, authentication))")
    public ResponseEntity<List<EntrenamientoConcretoDTO>> obtenerEntrenamientosConcretosPorSocio(@PathVariable Integer idSocio) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenamientoConcretoService.getEntrenamientosConcretosBySocio(idSocio));
    }

    @GetMapping ("/socios/{idSocio}/proximos")
    @Operation(summary = "Consultar próximos entrenamientos concretos por socio", description = "Obtiene los próximos entrenamientos concretos en los que participa un socio.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Socio') and @participanteAccess.propioSocio(#idSocio, authentication))")
    public ResponseEntity<List<EntrenamientoConcretoDTO>> obtenerProximosEntrenamientosConcretosPorSocio(@PathVariable Integer idSocio) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenamientoConcretoService.getProximosEntrenamientosConcretosBySocio(idSocio));
    }

    @GetMapping("/equipo/{idEquipo}")
    @Operation(summary = "Consultar entrenamientos concretos por equipo", description = "Obtiene todos los entrenamientos concretos en los que participa un equipo.")
    @PreAuthorize("hasRole('Administrador') or "
            + "(hasRole('Entrenador') and @entrenadorAccess.propioEquipo(#idEquipo, authentication)) or "
            + "(hasRole('Socio') and @participanteAccess.propioEquipo(#idEquipo, authentication))")
    public ResponseEntity<List<EntrenamientoConcretoDTO>> obtenerEntrenamientosConcretosPorEquipo(
            @PathVariable Integer idEquipo) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(entrenamientoConcretoService.getEntrenamientosConcretosByEquipo(idEquipo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar entrenamiento concreto por ID", description = "Obtiene un entrenamiento concreto por su ID.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioConcreto(#id, authentication))")
    public ResponseEntity<EntrenamientoConcretoDTO> obtenerEntrenamientoConcretoPorId(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(entrenamientoConcretoService.getEntrenamientoConcretoById(id));
    }

    @GetMapping("")
    @Operation(summary = "Consultar todos los entrenamientos concretos", description = "Obtiene todos los entrenamientos concretos.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<EntrenamientoConcretoDTO>> getAllEntrenamientosConcretos() {
        return ResponseEntity.ok(entrenamientoConcretoService.getEntrenamientosConcretos());
    }

    @PostMapping("/extra")
    @Operation(summary = "Crear entrenamiento concreto extra", description = "Crea un entrenamiento concreto extra para un equipo con entrenador asignado, en una fecha y horario específicos.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioEquipo(#entrenamientoExtraDTO.idEquipo, authentication))")
    public ResponseEntity<EntrenamientoConcretoDTO> crearEntrenamientoConcretoExtra(
            @Valid @RequestBody EntrenamientoConcretoAltaDTO entrenamientoExtraDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(entrenamientoConcretoService.createEntrenamientoConcretoExtra(entrenamientoExtraDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar entrenamiento concreto", description = "Actualiza un entrenamiento concreto existente con nuevos datos. La fecha y hora deben ser futuras y la duración positiva y múltiplo de 30 minutos.")
    @PreAuthorize("""
            hasRole('Administrador')
            or (hasRole('Entrenador')
                and @entrenadorAccess.propioConcreto(#id, authentication)
                and @entrenadorAccess.propioEquipo(#entrenamientoExtraDTO.idEquipo, authentication))
            """)
    public ResponseEntity<EntrenamientoConcretoDTO> actualizarEntrenamientoConcreto(
            @PathVariable Integer id,
            @Valid @RequestBody EntrenamientoConcretoAltaDTO entrenamientoExtraDTO) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(entrenamientoConcretoService.updateEntrenamientoConcreto(id, entrenamientoExtraDTO));
    }
}