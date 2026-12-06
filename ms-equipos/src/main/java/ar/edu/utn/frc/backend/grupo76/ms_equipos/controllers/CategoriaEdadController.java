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
import org.springframework.web.bind.annotation.RestController;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.CategoriaEdadAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.CategoriaEdadDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.CategoriaEdadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/categorias-edad")
@Tag (name = "Categorias de Edad", description = "Operaciones sobre categorias de edad")
public class CategoriaEdadController {
    private final CategoriaEdadService categoriaEdadService;

    public CategoriaEdadController(CategoriaEdadService categoriaEdadService) {
        this.categoriaEdadService = categoriaEdadService;
    }

    @GetMapping ("")
    @Operation(
        summary = "Obtener todas las categorias de edad",
        description = "Devuelve una lista con todas las categorias de edad registradas en el sistema."
    )
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioEquipos', 'ServicioAgendas', 'ServicioSocios')")
    public ResponseEntity<List<CategoriaEdadDTO>> obtenerCategoriasEdad() {
        List<CategoriaEdadDTO> categoriasEdad = categoriaEdadService.getCategoriasEdad();
        return ResponseEntity.status(HttpStatus.OK).body(categoriasEdad);
    }

    @GetMapping ("{id}")
    @Operation(
        summary = "Obtener una categoria de edad por su ID",
        description = "Devuelve los detalles de una categoria de edad específica según su ID."
    )
    @PreAuthorize("hasAnyRole('Administrador', 'ServicioEquipos', 'ServicioAgendas', 'ServicioSocios')")
    public ResponseEntity<CategoriaEdadDTO> obtenerCategoriaEdadPorId(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(categoriaEdadService.getCategoriaEdadById(id));
    }

    @PostMapping ("")
    @Operation(
        summary = "Registrar una nueva categoria de edad",
        description = "Permite registrar una nueva categoria de edad en el sistema."
    )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<CategoriaEdadDTO> registrarCategoriaEdad(@Valid @RequestBody CategoriaEdadAltaDTO categoriaEdadDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaEdadService.createCategoriaEdad(categoriaEdadDTO));
    }

    @PutMapping ("{id}")
    @Operation (
        summary = "Actualizar una categoria de edad existente",
        description = "Permite actualizar los detalles de una categoria de edad existente según su ID."
    )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<CategoriaEdadDTO> actualizarCategoriaEdad(@PathVariable Integer id, @Valid @RequestBody CategoriaEdadAltaDTO categoriaEdadDTO) {
        return ResponseEntity.status(HttpStatus.OK).body(categoriaEdadService.updateCategoriaEdad(id, categoriaEdadDTO));
    }

    @PutMapping ("{id}/alta")
    @Operation (
        summary = "Dar de alta una categoria de edad",
        description = "Permite dar de alta una categoria de edad existente según su ID."
    )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<CategoriaEdadDTO> activarCategoriaEdad(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(categoriaEdadService.activateCategoriaEdad(id));
    }

    @PutMapping ("{id}/baja")
    @Operation (
        summary = "Dar de baja una categoria de edad",
        description = "Permite dar de baja una categoria de edad existente según su ID."
    )
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<CategoriaEdadDTO> desactivarCategoriaEdad(@PathVariable Integer id) {
        return ResponseEntity.status(HttpStatus.OK).body(categoriaEdadService.desactivateCategoriaEdad(id));
    }
}
