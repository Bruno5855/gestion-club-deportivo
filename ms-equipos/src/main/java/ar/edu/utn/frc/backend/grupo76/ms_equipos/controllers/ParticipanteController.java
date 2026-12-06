package ar.edu.utn.frc.backend.grupo76.ms_equipos.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EquipoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SociosEquipoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.ParticipanteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/participantes")
@Tag(name = "Participante", description = "Operaciones sobre participantes")
public class ParticipanteController {
    private final ParticipanteService participanteService;

    public ParticipanteController(ParticipanteService participanteService) {
        this.participanteService = participanteService;
    }

    @PostMapping("")
    @Operation(summary = "Registrar un participante", description = "Registra un nuevo participante en un equipo")
    @PreAuthorize("hasRole('ServicioSocios')")
    public ResponseEntity<Void> registrarParticipante(
            @RequestParam int idSocio,
            @RequestParam int idEquipo) {

        participanteService.registerParticipante(idSocio, idEquipo);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PutMapping("/socios/{idSocio}")
    @Operation(summary = "Modificar el equipo de un socio", description = "Actualiza el equipo del socio y elimina sus convocatorias a partidos que aún no comenzaron")
    @PreAuthorize("hasRole('ServicioSocios')")
    public ResponseEntity<Void> modificarEquipo(
            @PathVariable int idSocio,
            @RequestParam int idEquipo,
            @RequestParam int edad,
            @RequestParam String genero) {
        participanteService.modificarEquipo(idSocio, idEquipo, edad, genero);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/socios/{idSocio}")
    @Operation(summary = "Obtener el equipo de un socio", description = "Obtiene el equipo al que pertenece un socio")
    @PreAuthorize("""
            hasRole('Administrador')
            or hasRole('ServicioSocios')
            or (hasRole('Socio') and @participanteAccess.propioSocio(#idSocio, authentication))
            """)
    public ResponseEntity<EquipoDTO> obtenerEquipoPorSocio(
            @PathVariable int idSocio) {

        return ResponseEntity.ok(
                participanteService.getEquipoBySocio(idSocio));
    }

    @DeleteMapping("/socios/{idSocio}")
    @Operation(summary = "Eliminar el socio de un equipo", description = "Elimina el socio del equipo al que pertenece")
    @PreAuthorize("hasRole('ServicioSocios')")
    public ResponseEntity<SociosEquipoDTO> eliminarParticipante(@PathVariable int idSocio) {
        SociosEquipoDTO sociosEquipoDTO = participanteService.unregisterParticipante(idSocio);
        return ResponseEntity.ok(sociosEquipoDTO);
    }
}
