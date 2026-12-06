package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.CategoriaEdadAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.CategoriaEdadDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.CategoriaEdad;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.CategoriaEdadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaEdadService {
    private final CategoriaEdadRepository categoriaEdadRepository;
    public CategoriaEdadService(CategoriaEdadRepository categoriaEdadRepository) {
        this.categoriaEdadRepository = categoriaEdadRepository;
    }

    public List<CategoriaEdad> findAll() {
        return categoriaEdadRepository.findAll();
    }

    public Optional<CategoriaEdad> findById(Integer id) {
        return categoriaEdadRepository.findById(id);
    }

    public CategoriaEdad save(CategoriaEdad categoriaEdad) {
        return categoriaEdadRepository.save(categoriaEdad);
    }

    public void deleteById(Integer id) {
        categoriaEdadRepository.deleteById(id);
    }

    public List<CategoriaEdadDTO> getCategoriasEdad() {
        return categoriaEdadRepository.findAll().stream()
                .map(categoria -> new CategoriaEdadDTO(
                        categoria.getId(),
                        categoria.getNombre(),
                        categoria.getEdadMinima() + " - " + categoria.getEdadMaxima(),
                        categoria.isActiva()
                ))
                .toList();
    }

    public CategoriaEdadDTO getCategoriaEdadById(Integer id) {
        return categoriaEdadRepository.findById(id)
                .map(categoria -> new CategoriaEdadDTO(
                        categoria.getId(),
                        categoria.getNombre(),
                        categoria.getEdadMinima() + " - " + categoria.getEdadMaxima(),
                        categoria.isActiva()
                ))
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría de edad no encontrada"));
    }

    @Transactional
    public CategoriaEdadDTO createCategoriaEdad(CategoriaEdadAltaDTO categoriaEdadDTO) {

        if (categoriaEdadDTO.getEdadMinima() > categoriaEdadDTO.getEdadMaxima()) {
            throw new ReglaDeNegocioException("La edad mínima no puede ser mayor que la edad máxima");
        }

        if (categoriaEdadRepository.existsByNombre(categoriaEdadDTO.getNombre())) {
            throw new RecursoDuplicadoException("Ya existe una categoría de edad con ese nombre");
        }

        if (categoriaEdadRepository.findAll().stream()
                .anyMatch(categoria -> categoria.getEdadMinima() <= categoriaEdadDTO.getEdadMaxima() &&
                        categoria.getEdadMaxima() >= categoriaEdadDTO.getEdadMinima())) {
            throw new ReglaDeNegocioException("El rango de edad se superpone con otra categoría existente");
        }

        CategoriaEdad nuevaCategoriaEdad = new CategoriaEdad();

        nuevaCategoriaEdad.setNombre(categoriaEdadDTO.getNombre());
        nuevaCategoriaEdad.setEdadMinima(categoriaEdadDTO.getEdadMinima());
        nuevaCategoriaEdad.setEdadMaxima(categoriaEdadDTO.getEdadMaxima());
        nuevaCategoriaEdad.setActiva(true);

        categoriaEdadRepository.save(nuevaCategoriaEdad);
        return new CategoriaEdadDTO(
                nuevaCategoriaEdad.getId(),
                nuevaCategoriaEdad.getNombre(),
                nuevaCategoriaEdad.getEdadMinima() + " - " + nuevaCategoriaEdad.getEdadMaxima(),
                nuevaCategoriaEdad.isActiva()
        );
    }

    @Transactional
    public CategoriaEdadDTO updateCategoriaEdad(Integer id, CategoriaEdadAltaDTO categoriaEdadDTO) {

        CategoriaEdad categoriaEdadExistente = categoriaEdadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la categoría de edad con el ID proporcionado"));

        if (categoriaEdadDTO.getEdadMinima() > categoriaEdadDTO.getEdadMaxima()) {
            throw new ReglaDeNegocioException("La edad mínima no puede ser mayor que la edad máxima");
        }

        if (categoriaEdadRepository.existsByNombreAndIdNot(categoriaEdadDTO.getNombre(), id)) {
            throw new RecursoDuplicadoException("Ya existe una categoría de edad con ese nombre");
        }

        if (categoriaEdadRepository.findAll().stream()
                .anyMatch(categoria -> categoria.getEdadMinima() <= categoriaEdadDTO.getEdadMaxima() &&
                        categoria.getEdadMaxima() >= categoriaEdadDTO.getEdadMinima() &&
                        !categoria.getId().equals(id))) {
            throw new ReglaDeNegocioException("El rango de edad se superpone con otra categoría existente");
        }

        categoriaEdadExistente.setNombre(categoriaEdadDTO.getNombre());
        categoriaEdadExistente.setEdadMinima(categoriaEdadDTO.getEdadMinima());
        categoriaEdadExistente.setEdadMaxima(categoriaEdadDTO.getEdadMaxima());
        categoriaEdadRepository.save(categoriaEdadExistente);

        return new CategoriaEdadDTO(
                categoriaEdadExistente.getId(),
                categoriaEdadExistente.getNombre(),
                categoriaEdadExistente.getEdadMinima() + " - " + categoriaEdadExistente.getEdadMaxima(),
                categoriaEdadExistente.isActiva()
        );
    }

    @Transactional
    public CategoriaEdadDTO activateCategoriaEdad(Integer id) {

        CategoriaEdad categoriaEdadExistente = categoriaEdadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la categoría de edad con el ID proporcionado"));

        if (categoriaEdadExistente.isActiva()) {
            throw new ReglaDeNegocioException("La categoría de edad ya está activa");
        }

        categoriaEdadExistente.setActiva(true);
        categoriaEdadRepository.save(categoriaEdadExistente);

        return new CategoriaEdadDTO(
                categoriaEdadExistente.getId(),
                categoriaEdadExistente.getNombre(),
                categoriaEdadExistente.getEdadMinima() + " - " + categoriaEdadExistente.getEdadMaxima(),
                categoriaEdadExistente.isActiva()
        );
    }

    @Transactional
    public CategoriaEdadDTO desactivateCategoriaEdad(Integer id) {

        CategoriaEdad categoriaEdadExistente = categoriaEdadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la categoría de edad con el ID proporcionado"));

        if (!categoriaEdadExistente.isActiva()) {
            throw new ReglaDeNegocioException("La categoría de edad ya está desactivada");
        }

        categoriaEdadExistente.setActiva(false);
        categoriaEdadRepository.save(categoriaEdadExistente);

        return new CategoriaEdadDTO(
                categoriaEdadExistente.getId(),
                categoriaEdadExistente.getNombre(),
                categoriaEdadExistente.getEdadMinima() + " - " + categoriaEdadExistente.getEdadMaxima(),
                categoriaEdadExistente.isActiva()
        );
    }
}
