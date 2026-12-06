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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EquipoAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EquipoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.EquipoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/equipos")
@Tag(name = "Equipos", description = "Operaciones sobre equipos")
public class EquipoController {
    private final EquipoService equipoService;

    public EquipoController(EquipoService equipoService) {
        this.equipoService = equipoService;
    }

    @GetMapping("/{idEquipo}/puede-equipo")
    @Operation(summary = "Verificar si un socio puede pertenecer a un equipo", description = "Verifica si un socio puede pertenecer a un equipo según su edad y género")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioSocios')")
    public ResponseEntity<Boolean> puedeEquipo(@RequestParam int idSocio, @RequestParam int edad,
            @RequestParam String genero, @PathVariable int idEquipo) {
        return ResponseEntity.status(HttpStatus.OK).body(equipoService.puedeEquipo(idEquipo, idSocio, edad, genero));
    }

    @PutMapping("/{idEquipo}/entrenador")
    @Operation(summary = "Asignar un entrenador a un equipo", description = "Asigna un entrenador a un equipo existente")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EquipoDTO> asignarEntrenador(@PathVariable Integer idEquipo,
            @RequestParam Integer idEntrenador) {
        return ResponseEntity.status(HttpStatus.OK).body(equipoService.assignEntrenador(idEquipo, idEntrenador));
    }

    @GetMapping("")
    @Operation(summary = "Obtener todos los equipos", description = "Obtiene una lista de todos los equipos existentes")
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioAgendas', 'ServicioSocios')")
    public ResponseEntity<List<EquipoDTO>> getAllEquipos() {
        return ResponseEntity.status(HttpStatus.OK).body(equipoService.getAllEquipos());
    }

    @GetMapping("/{idEquipo}")
    @Operation(summary = "Obtener un equipo por ID", description = "Obtiene un equipo específico por su ID")
    @PreAuthorize("""
            hasRole('Administrador')
            or (hasRole('Entrenador') and @entrenadorAccess.propioEquipo(#idEquipo, authentication))
            or (hasRole('Socio') and @participanteAccess.propioEquipo(#idEquipo, authentication))
            or hasRole('ServicioSocios')
            """)
    public ResponseEntity<EquipoDTO> getEquipoById(@PathVariable Integer idEquipo) {
        return ResponseEntity.status(HttpStatus.OK).body(equipoService.getEquipoById(idEquipo));
    }

    @PostMapping("")
    @Operation(summary = "Crear un nuevo equipo", description = "Crea un nuevo equipo con los datos proporcionados")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EquipoDTO> createEquipo(@Valid @RequestBody EquipoAltaDTO equipoAltaDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipoService.createEquipo(equipoAltaDTO));
    }

    @PutMapping("/{idEquipo}/baja")
    @Operation(summary = "Dar de baja un equipo por ID", description = "Da de baja lógicamente un equipo, elimina sus participantes y conserva sus partidos y entrenamientos ya creados.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<Void> desactivarEquipo(@PathVariable Integer idEquipo) {
        equipoService.deactivateEquipo(idEquipo);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PutMapping ("/{idEquipo}/alta")
    @Operation(summary = "Dar de alta un equipo por ID", description = "Da de alta un equipo que estaba dado de baja, si no tiene conflictos con otros equipos.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EquipoDTO> activarEquipo(@PathVariable Integer idEquipo) {
        EquipoDTO equipoDTO = equipoService.activateEquipo(idEquipo);
        return ResponseEntity.status(HttpStatus.OK).body(equipoDTO);
    }

    @PutMapping("/{idEquipo}")
    @Operation(summary = "Actualizar un equipo por ID", description = "Actualiza género, categoría y deporte. Estos datos no se pueden cambiar si el equipo tiene partidos o entrenamientos asociados.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<EquipoDTO> updateEquipo(@PathVariable Integer idEquipo,
            @Valid @RequestBody EquipoAltaDTO equipoAltaDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(equipoService.updateEquipo(idEquipo, equipoAltaDTO));
    }
}
