package ar.edu.utn.frc.backend.grupo76.ms_agendas.controllers;

import java.time.LocalTime;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.services.InstalacionDeportivaService;
import jakarta.validation.Valid;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.CrearInstalacionRequest;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.InstalacionDeportivaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.OcuparEntrenamientoRequest;

import org.springframework.web.bind.annotation.RequestBody;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.PronosticoHorarioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.ValidacionClimaticaDTO;

@Tag(name = "Instalaciones deportivas", description = "Gestión de instalaciones, disponibilidad, ocupaciones y validación climática.")
@RestController
@RequestMapping("/api/instalaciones-deportivas")
public class InstalacionDeportivaController {
    private final InstalacionDeportivaService instalacionDeportivaService;

    public InstalacionDeportivaController(InstalacionDeportivaService instalacionDeportivaService) {
        this.instalacionDeportivaService = instalacionDeportivaService;
    }

    @Operation(summary = "Crear una instalación deportiva", description = "Registra una cancha, pileta o gimnasio con sus características. Acceso: Administrador.")
    @ApiResponse(responseCode = "201", description = "Instalación deportiva creada")
    @PostMapping
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<InstalacionDeportivaDTO> save(@Valid @RequestBody CrearInstalacionRequest request) {
        InstalacionDeportivaDTO creada = instalacionDeportivaService.save(request);
        return ResponseEntity.status(201).body(creada);
    }

    @Operation(summary = "Listar instalaciones deportivas", description = "Devuelve todas las instalaciones deportivas registradas. Acceso: Administrador, Entrenador y Socio.")
    @ApiResponse(responseCode = "200", description = "Instalaciones deportivas obtenidas")
    @GetMapping
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<InstalacionDeportivaDTO>> findAll() {
        List<InstalacionDeportivaDTO> instalaciones = instalacionDeportivaService.findAll();
        return ResponseEntity.ok(instalaciones);
    }

    @Operation(summary = "Consultar una instalación deportiva", description = "Busca una instalación por identificador, con opción de incluir información del deporte asociado. Acceso: Administrador, Entrenador, Socio y ServicioEquipos.")
    @ApiResponse(responseCode = "200", description = "Instalación deportiva obtenida")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public ResponseEntity<InstalacionDeportivaDTO> findById(@Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id,
            @Parameter(description = "Indica si se debe incluir el deporte asociado", example = "true") @RequestParam(defaultValue = "true") boolean incluirDeporte) {
        InstalacionDeportivaDTO instalacion = instalacionDeportivaService.findById(id, incluirDeporte);
        return ResponseEntity.ok(instalacion);
    }

    @Operation(summary = "Eliminar una instalación deportiva", description = "Elimina una instalación deportiva por su identificador. Acceso: Administrador.")
    @ApiResponse(responseCode = "204", description = "Instalación deportiva eliminada")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<Void> deleteById(@Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id) {
        instalacionDeportivaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Actualizar una instalación deportiva", description = "Modifica los datos de una instalación deportiva existente. Acceso: Administrador.")
    @ApiResponse(responseCode = "200", description = "Instalación deportiva actualizada")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<InstalacionDeportivaDTO> update(@Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id,
            @Valid @RequestBody CrearInstalacionRequest request) {
        InstalacionDeportivaDTO updated = instalacionDeportivaService.update(id, request);
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Consultar disponibilidad por definición", description = "Comprueba la disponibilidad de la instalación según el día, el intervalo horario y el deporte solicitado. Acceso: Administrador y ServicioEquipos.")
    @ApiResponse(responseCode = "200", description = "Disponibilidad consultada")
    @GetMapping("/{id}/disponibilidad")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public ResponseEntity<Boolean> obtenerDisponibilidadPorDefinicion(@Parameter(description = "Día de la semana, por ejemplo LUNES", example = "LUNES") @RequestParam String diaSemana,
            @Parameter(description = "Hora de inicio en formato HH:mm:ss", example = "18:00:00") @RequestParam LocalTime horaInicio, @Parameter(description = "Hora de fin en formato HH:mm:ss", example = "19:00:00") @RequestParam LocalTime horaFin, @Parameter(description = "Identificador del deporte", example = "1") @RequestParam Integer idDeporte,
            @Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id) {
        Boolean disponible = instalacionDeportivaService.estaDisponibleDefinicion(id, diaSemana, horaInicio, horaFin,
                idDeporte);
        return ResponseEntity.ok(disponible);
    }

    @Operation(summary = "Ocupar turnos para un entrenamiento", description = "Asigna los turnos de la instalación correspondientes al entrenamiento, fecha y horario indicados. Acceso: Administrador y ServicioEquipos.")
    @ApiResponse(responseCode = "204", description = "Turnos ocupados para el entrenamiento")
    @PutMapping("/{id}/ocupaciones/entrenamiento")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public ResponseEntity<Void> ocuparPorEntrenamiento(
            @Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id,
            @Valid @RequestBody OcuparEntrenamientoRequest request) {
        instalacionDeportivaService.ocuparPorEntrenamiento(
                id,
                request.getFecha(),
                request.getHoraInicio(),
                request.getHoraFin(),
                request.getIdDeporte(),
                request.getIdEntrenamiento());

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Cancelar turnos de un entrenamiento", description = "Cancela los turnos vinculados con el entrenamiento indicado en una instalación deportiva. Acceso: Administrador y ServicioEquipos.")
    @ApiResponse(responseCode = "204", description = "Ocupación por entrenamiento cancelada")
    @PutMapping("/{id}/ocupaciones/entrenamiento/{idEntrenamiento}/cancelado")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public ResponseEntity<Void> cancelarPorEntrenamiento(
            @Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id,
            @Parameter(description = "Identificador del entrenamiento", example = "10") @PathVariable Integer idEntrenamiento) {

        instalacionDeportivaService.cancelarPorEntrenamiento(id, idEntrenamiento);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Cancelar turnos de un partido", description = "Cancela los turnos vinculados con el partido indicado en una instalación deportiva. Acceso: Administrador y ServicioEquipos.")
    @ApiResponse(responseCode = "204", description = "Ocupación por partido cancelada")
    @PutMapping("/{id}/ocupaciones/partido/{idPartido}/cancelado")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public ResponseEntity<Void> cancelarPorPartido(
            @Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id,
            @Parameter(description = "Identificador del partido", example = "10") @PathVariable Integer idPartido) {

        instalacionDeportivaService.cancelarPorPartido(id, idPartido);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Liberar turnos de un entrenamiento", description = "Libera los turnos ocupados por el entrenamiento indicado en una instalación deportiva. Acceso: Administrador y ServicioEquipos.")
    @ApiResponse(responseCode = "204", description = "Ocupación por entrenamiento liberada")
    @PutMapping("/{id}/ocupaciones/entrenamiento/{idEntrenamiento}/liberado")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public ResponseEntity<Void> liberarPorEntrenamiento(
            @Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id,
            @Parameter(description = "Identificador del entrenamiento", example = "10") @PathVariable Integer idEntrenamiento) {

        instalacionDeportivaService.liberarPorEntrenamiento(
                id, idEntrenamiento);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Liberar turnos de un partido", description = "Libera los turnos ocupados por el partido indicado en una instalación deportiva. Acceso: Administrador y ServicioEquipos.")
    @ApiResponse(responseCode = "204", description = "Ocupación por partido liberada")
    @PutMapping("/{id}/ocupaciones/partido/{idPartido}/liberado")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public ResponseEntity<Void> liberarPorPartido(
            @Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id,
            @Parameter(description = "Identificador del partido", example = "10") @PathVariable Integer idPartido) {

        instalacionDeportivaService.liberarPorPartido(
                id, idPartido);

        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Validar compatibilidad climática", description = "Evalúa si las características de la instalación permiten utilizarla bajo las condiciones climáticas informadas. Acceso: Administrador y ServicioEquipos.")
    @ApiResponse(responseCode = "200", description = "Compatibilidad climática evaluada")
    @PostMapping("/{id}/validacion-climatica")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public ResponseEntity<ValidacionClimaticaDTO> validarSoportaClima(
            @Parameter(description = "Identificador de la instalación deportiva", example = "1") @PathVariable Integer id,
            @Valid @RequestBody PronosticoHorarioDTO request) {

        ValidacionClimaticaDTO response = instalacionDeportivaService.validarSoportaClima(id, request);

        return ResponseEntity.ok(response);
    }
}