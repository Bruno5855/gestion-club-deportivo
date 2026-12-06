package ar.edu.utn.frc.backend.grupo76.ms_equipos.controllers;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.ConvocatoriaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioConvocadoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.ConvocatoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/convocatorias")
@Tag(name = "Convocatorias", description = "Operaciones sobre convocatorias")
public class ConvocatoriaController {
    private final ConvocatoriaService convocatoriaService;

    public ConvocatoriaController(ConvocatoriaService convocatoriaService) {
        this.convocatoriaService = convocatoriaService;
    }

    @PostMapping("/partidos/{idPartido}")
    @Operation(summary = "Registrar socios convocados a un partido", description = "Registra la lista de socios indicada para el partido identificado por idPartido. Valida que el partido y los socios cumplan las reglas de convocatoria.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#idPartido, authentication))")
    public ResponseEntity<ConvocatoriaDTO> registrarConvocatoria(
            @PathVariable int idPartido,
            @RequestBody List<Integer> idSocios) {
        return ResponseEntity.status(201).body(convocatoriaService.createConvocatoria(idPartido, idSocios));
    }

    @PutMapping("/partidos/{idPartido}")
    @Operation(summary = "Actualizar socios convocados a un partido", description = "Reemplaza la lista de socios convocados para el partido identificado por idPartido. Enviar una lista vacía elimina todos los convocados. Valida que el partido y los socios cumplan las reglas de convocatoria.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#idPartido, authentication))")
    public ResponseEntity<ConvocatoriaDTO> actualizarConvocatoria(
            @PathVariable Integer idPartido,
            @RequestBody List<Integer> idSocios) {
        return ResponseEntity.ok(convocatoriaService.updateConvocatoria(idPartido, idSocios));
    }

    @GetMapping("/partidos/{idPartido}")
    @Operation(summary = "Obtener socios convocados a un partido", description = "Obtiene la lista de socios convocados para el partido identificado por idPartido.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#idPartido, authentication))")
    public ResponseEntity<List<SocioConvocadoDTO>> obtenerConvocatoria(@PathVariable Integer idPartido) {
        return ResponseEntity.ok(convocatoriaService.getSociosByIdPartido(idPartido));
    }

    @GetMapping("")
    @Operation(summary = "Obtener todas las convocatorias", description = "Obtiene la lista de todas las convocatorias registradas.")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<ConvocatoriaDTO>> obtenerTodasConvocatorias() {
        return ResponseEntity.ok(convocatoriaService.getAllConvocatorias());
    }

    @DeleteMapping("/partidos/{idPartido}")
    @Operation(summary = "Eliminar las convocatorias de un partido", description = "Elimina todos los socios convocados al partido indicado. Devuelve 204 aunque no hubiera convocatorias. No elimina a los socios ni al partido.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#idPartido, authentication))")
    public ResponseEntity<Void> eliminarConvocatoriasDelPartido(
            @PathVariable Integer idPartido) {
        convocatoriaService.deleteConvocatoriasByPartido(idPartido);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/partidos/{idPartido}/socios/{idSocio}")
    @Operation(summary = "Eliminar un socio de la convocatoria", description = "Elimina la convocatoria del socio indicado para el partido. Devuelve 204 aunque la relación ya no exista. No elimina al socio ni al partido.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Entrenador') and @entrenadorAccess.propioPartido(#idPartido, authentication))")
    public ResponseEntity<Void> eliminarSocioConvocatoria(
            @PathVariable Integer idPartido,
            @PathVariable Integer idSocio) {
        convocatoriaService.deleteSocioConvocatoria(idPartido, idSocio);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping ("/socios/{idSocio}/convocatorias")
    @Operation(summary = "Eliminar convocatorias futuras de un socio", description = "Elimina las convocatorias de partidos PROGRAMADOS que comienzan en más de 24 horas. Conserva las convocatorias históricas y las que no se pueden modificar por estado o plazo. Devuelve 204 aunque no haya convocatorias eliminables.")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioSocios')")
    public ResponseEntity<Void> eliminarTodasConvocatoriasDeSocio(
            @PathVariable Integer idSocio) {
        convocatoriaService.deleteAllConvocatoriasBySocio(idSocio);
        return ResponseEntity.noContent().build();
    }
}