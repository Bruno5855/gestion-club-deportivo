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

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.PartidoAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.PartidoReprogramacionDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.ResultadoPartidoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.PartidoAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.PartidoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.PartidoSocioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.ReportePartidoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.PartidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/partidos")
@Tag(name = "Partidos", description = "Operaciones sobre partidos")
public class PartidoController {
    private final PartidoService partidoService;

    public PartidoController(PartidoService partidoService) {
        this.partidoService = partidoService;
    }

    @GetMapping("/socios/{idSocio}")
    @Operation(summary = "Consultar partidos del equipo de un socio", description = "Obtiene los partidos asociados al equipo al que pertenece idSocio e indica si el socio está convocado en cada partido.")
    @PreAuthorize("""
            hasRole('Administrador')
            or (hasRole('Socio') and @participanteAccess.propioSocio(#idSocio, authentication))
            """)
    public ResponseEntity<List<PartidoSocioDTO>> obtenerPartidosByEquipoId(@PathVariable int idSocio) {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.getPartidosBySocioId(idSocio));
    }

    @GetMapping("/datos-agenda")
    @Operation(summary = "Consultar partidos programados para la agenda", description = "Obtiene los partidos en estado Programado de todos los equipos con sus datos para la agenda.")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioAgendas')")
    public ResponseEntity<List<PartidoAgendaDTO>> obtenerPartidosAgenda() {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.getPartidosAgenda());
    }

    @PostMapping("")
    @Operation(summary = "Registrar un partido", description = "Registra un partido. La fecha debe ser futura, la duración debe ser positiva y múltiplo de 30 minutos, y el equipo debe existir.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioEquipo(#dto.idEquipo, authentication))")
    public ResponseEntity<PartidoDTO> registrarPartido(@Valid @RequestBody PartidoAltaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(partidoService.createPartido(dto));
    }

    @PutMapping("/{id}/resultado")
    @Operation(summary = "Registrar resultado de un partido", description = "Registra el resultado de un partido con los datos indicados.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#id, authentication))")
    public ResponseEntity<PartidoDTO> registrarResultado(
            @PathVariable Integer id,
            @Valid @RequestBody ResultadoPartidoDTO resultado) {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.registerResultado(id, resultado));
    }

    @GetMapping("")
    @Operation(summary = "Consultar todos los partidos", description = "Obtiene todos los partidos.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<PartidoDTO>> getAllPartidos() {
        return ResponseEntity.ok(partidoService.getAllPartidos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar partido por ID", description = "Obtiene un partido por su ID.")
    @PreAuthorize("""
            hasRole('Administrador')
            or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#id, authentication))
            """)
    public ResponseEntity<PartidoDTO> obtenerPartidoPorId(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.getPartidoById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar partido", description = "Actualiza los datos de un partido. La fecha debe ser futura, la duración debe ser positiva y múltiplo de 30 minutos, y el equipo debe existir.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<PartidoDTO> actualizarPartido(@PathVariable Integer id,
            @Valid @RequestBody PartidoAltaDTO dto) {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.updatePartido(id, dto));
    }

    @PatchMapping("/{id}/suspension")
    @Operation(summary = "Suspender partido", description = "Suspende un partido por su ID.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#id, authentication))")
    public ResponseEntity<PartidoDTO> suspenderPartido(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.suspendPartido(id));
    }

    @PatchMapping("/{id}/cancelacion")
    @Operation(summary = "Cancelar partido", description = "Cancela un partido programado o suspendido.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#id, authentication))")
    public ResponseEntity<PartidoDTO> cancelarPartido(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.cancelPartido(id));
    }

    @PatchMapping("/{id}/reprogramacion")
    @Operation(summary = "Reprogramar partido", description = "Reprograma un partido suspendido o cancelado por su ID. La nueva fecha debe ser futura y la duración debe ser positiva y múltiplo de 30 minutos.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#id, authentication))")
    public ResponseEntity<PartidoDTO> reprogramarPartido(
            @PathVariable Integer id,
            @Valid @RequestBody PartidoReprogramacionDTO dto) {
        return ResponseEntity.ok(partidoService.reschedulePartido(id, dto));
    }

    @GetMapping("/equipo/{idEquipo}")
    @Operation(summary = "Consultar partidos por equipo", description = "Obtiene todos los partidos en los que participa un equipo.")
    @PreAuthorize("""
            hasRole('Administrador')
            or (hasRole('Entrenador') and @entrenadorAccess.propioEquipo(#idEquipo, authentication))
            or (hasRole('Socio') and @participanteAccess.propioEquipo(#idEquipo, authentication))
            """)
    public ResponseEntity<List<PartidoDTO>> obtenerPartidosPorEquipo(@PathVariable Integer idEquipo) {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.getPartidosByEquipo(idEquipo));
    }

    @GetMapping("/reporte/equipos/{idEquipo}/periodo/{anio}")
    @Operation(summary = "Consultar reporte de partidos de un equipo", description = "Devuelve las estadísticas de los partidos realizados por un equipo durante un año determinado.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<ReportePartidoDTO> generarReportePartidosEquipoAnio(@PathVariable Integer idEquipo, @PathVariable Integer anio) {
        return ResponseEntity.status(HttpStatus.OK).body(partidoService.getReportePartidosEquipoAnio(idEquipo, anio));
    }

}