package ar.edu.utn.frc.backend.grupo76.ms_socios.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.CuotaResponseDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.services.CuotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/cuotas")
@Tag(name="Cuotas", description = "Operaciones para Cuotas")
public class CuotaController {

    private final CuotaService cuotaService;

    public CuotaController(CuotaService cuotaService) {
        this.cuotaService = cuotaService;
    }

    @GetMapping(value = "/{id}")
    @Operation(summary = "Listar cuota por Id", description = "Obtiene la cuota a través del id.")
    @PreAuthorize("hasRole('Administrador') or (hasRole('Socio') and @socioAccess.propiaCuota(#id, authentication))")
    public CuotaResponseDTO getDatos(@PathVariable Integer id) {
       return cuotaService.getDatos(id);
    }

    @PutMapping(value = "/{id}/paga")
    @Operation(summary = "Registrar pago de cuota")
    @PreAuthorize("hasRole('Administrador')")
    public CuotaResponseDTO registrarPago(@PathVariable Integer id) {
        LocalDate fechaPago = LocalDate.now();
        return cuotaService.pagarCuota(id, fechaPago);
    }

    @GetMapping(value = "")
    @Operation(summary = "Listar todas las cuotas")
    @PreAuthorize("hasRole('Administrador')")
    public List<CuotaResponseDTO> getCuotas() {
        return cuotaService.getCuotas();
    }

    @GetMapping(value = "/pendientes")
    @Operation(summary = "Listar cuotas pendientes", description = "Lista todas las cuotas que estan pendientes de pago")
    @PreAuthorize("hasRole('Administrador')")
    public List<CuotaResponseDTO> getCuotasPendientes() {
        return cuotaService.getCuotasPendientes();
    }

    @GetMapping(value = "/vencidas")
    @Operation(summary = "Listar cuotas vencidas", description = "Lista todas las cuotas que estan vencidas")
    @PreAuthorize("hasRole('Administrador')")
    public List<CuotaResponseDTO> getCuotasVencidas() {
        return cuotaService.getCuotasVencidas();
    }

    @PostMapping("/generar-periodo")
    @Operation(summary = "Generar cuotas del mes", description = "Activar proceso de generamiento de cuotas manualmente")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<Void> generarCuotasManualmente() {
        cuotaService.generarCuotasMensuales();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/validar-vencimientos")
    @Operation(summary = "Validar vencimientos de cuotas", description = "Valida los vencimientos de las cuotas y suspende al socio en caso de ser necesario")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<Void> validarCuotasVencidas() {
        cuotaService.validarVencimientos();
        return ResponseEntity.ok().build();
    }
}
