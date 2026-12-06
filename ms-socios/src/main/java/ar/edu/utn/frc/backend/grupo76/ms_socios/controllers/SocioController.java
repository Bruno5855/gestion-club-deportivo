package ar.edu.utn.frc.backend.grupo76.ms_socios.controllers;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.AltaSocioResponseDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.CuotaResponseDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.EstadoConvocatoriaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.ReporteSociosDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.SocioPatchDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.SocioRequestDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.SocioResponseDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.services.SocioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/socios")
@Tag(name="Socios", description = "Operaciones para Socios")
public class SocioController {

    private final SocioService socioService;

    public SocioController(SocioService socioService) {
        this.socioService = socioService;
    }

    @PostMapping
    @Operation(summary = "Registrar socio", description = "Registra un socio con todos sus atributos")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<AltaSocioResponseDTO> registrar(@Valid @RequestBody SocioRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(socioService.registrar(request));
    }

    @GetMapping(value = "/{idSocio}")
    @Operation(summary = "Consultar datos del socio", description = "Obtiene los datos de un socio mediante su número de socio")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos') or (hasRole('Socio') and @socioAccess.propioSocio(#idSocio, authentication))")
    public SocioResponseDTO getDatos(@PathVariable Integer idSocio) {
        return socioService.getDatos(idSocio);
    }

    @GetMapping(value = "/dni/{dni}")
    @Operation(summary = "Consultar datos del socio", description = "Obtiene los datos de un socio mediante su número de socio")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Socio') and @socioAccess.propioDni(#dni, authentication))")
    public SocioResponseDTO getDatosPorDni(@PathVariable Integer dni) {
        return socioService.getDatosPorDni(dni);
    }

    @PatchMapping(value = "/{idSocio}")
    @Operation(summary = "Modificar socio", description = "Actualiza los atributos informados de un socio existente")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Socio') and @socioAccess.propioSocio(#idSocio, authentication))")
    public SocioResponseDTO modificar( @PathVariable Integer idSocio, @Valid @RequestBody SocioPatchDTO request) {
        return socioService.modificar(idSocio, request);
    }

    @DeleteMapping(value = "/{idSocio}")
    @Operation(summary = "Dar de baja socio", description = "Da de baja a un socio mediante su número de socio")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer idSocio) {
        socioService.deleteById(idSocio);
        return ResponseEntity.noContent().build();
    }

    @PostMapping (value = "/{idSocio}/habilitar")
    @Operation(summary = "Habilitar socio", description = "Habilita a un socio mediante su número de socio")
    @PreAuthorize("hasRole('Administrador')")
    public SocioResponseDTO habilitar(@PathVariable Integer idSocio) {
        return socioService.habilitar(idSocio);
    }

    @GetMapping
    @Operation(summary = "Listar socios", description = "Obtiene la lista de todos los socios")
    @PreAuthorize("hasRole('Administrador')")
    public List<SocioResponseDTO> getTodos() {
        return socioService.findAll();
    }

    @GetMapping(value = "/{idSocio}/estado")
    @Operation(summary = "Consultar estado del socio", description = "Obtiene el estado actual de un socio mediante su número")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos') or (hasRole('Socio') and @socioAccess.propioSocio(#idSocio, authentication))")
    public String getEstado(@PathVariable Integer idSocio) {
        SocioResponseDTO socio = socioService.getDatos(idSocio);
        return socio.getEstadoSocio();
    }

    @GetMapping(value = "/{idSocio}/cuotas")
    @Operation(summary = "Consultar cuotas del socio", description = "Obtiene las cuotas asociadas a un socio mediante su número")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Socio') and @socioAccess.propioSocio(#idSocio, authentication))")
    public List<CuotaResponseDTO> getCuotas(@PathVariable Integer idSocio) {
        return socioService.getCuotas(idSocio);
    }

    @GetMapping(value = "/{idSocio}/estado-actividad")
    @Operation(summary = "Consultar habilitación para convocatoria", description = "Indica si un socio puede participar en partidos y entrenamientos, junto con el motivo")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos') or (hasRole('Socio') and @socioAccess.propioSocio(#idSocio, authentication))")
    public EstadoConvocatoriaDTO consultarConvocatoriaDeSocio(@PathVariable Integer idSocio) {
        return socioService.obtenerEstadoConvocatoria(idSocio);
    }

    @PatchMapping(value = "/{idSocio}/{idEquipo}")
    @Operation(summary = "Modificar equipo del socio", description = "Asocia un equipo nuevo a un socio mediante sus id's")
    @PreAuthorize("hasRole('Administrador')")
    public SocioResponseDTO modificarEquipoSocio(@PathVariable Integer idSocio, @PathVariable Integer idEquipo) {
        return socioService.modificarEquipoSocio(idSocio, idEquipo);
    }

    @GetMapping(value = "/keycloak/{keycloakId}/id")
    @Operation(summary = "Consultar id del socio por keycloakId", description = "Obtiene el id de un socio mediante su keycloakId")
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioEquipos')")
    public ResponseEntity<Integer> getIdSocioPorKeycloakId(@PathVariable String keycloakId) {
        return ResponseEntity.ok(socioService.getIdSocioByKeycloakId(keycloakId));
    }

    @GetMapping (value = "/equipos/{idEquipo}")
    @Operation(summary = "Consultar socios por equipo", description = "Obtiene la lista de socios asociados a un equipo mediante su id")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public List<SocioResponseDTO> getSociosPorEquipo(@PathVariable Integer idEquipo) {
        return socioService.getSociosPorEquipo(idEquipo);
    }

    @GetMapping (value ="/socios-inhabilitados")
    @Operation(summary = "Consultar socios inhabilitados", description = "Obtiene la lista de socios suspendidos e inactivos")
    @PreAuthorize("hasRole('Administrador') or hasRole('ServicioEquipos')")
    public List<SocioResponseDTO> getSociosInhabilitados() {
        return socioService.getSociosInhabilitados();
    }

    @GetMapping (value ="reporte")
    @Operation(summary = "Consultar reporte de socios", description = "Obtiene un reporte con la cantidad de socios suscriptos, activos, inactivos y suspendidos con el porcentaje de cada uno")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<ReporteSociosDTO> obtenerReporteSocios() {
        return ResponseEntity.ok(socioService.getReporteSocios());
    }
}