package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EquipoAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EquipoDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.CategoriaEdad;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Deporte;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Entrenador;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Entrenamiento;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Equipo;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Genero;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Partido;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.CategoriaEdadRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.DeporteRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EntrenadorRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EntrenamientoConcretoRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EntrenamientoRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EquipoRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.PartidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@Service
public class EquipoService {
    private final EquipoRepository equipoRepository;
    private final CategoriaEdadRepository categoriaEdadRepository;
    private final DeporteRepository deporteRepository;
    private final EntrenamientoRepository entrenamientoRepository;
    private final EntrenamientoConcretoRepository entrenamientoConcretoRepository;
    private final PartidoRepository partidoRepository;
    private final ParticipanteService participanteService;
    private final EntrenadorRepository entrenadorRepository;

    public EquipoService(EquipoRepository equipoRepository, CategoriaEdadRepository categoriaEdadRepository,
            DeporteRepository deporteRepository, EntrenamientoRepository entrenamientoRepository,
            EntrenamientoConcretoRepository entrenamientoConcretoRepository, PartidoRepository partidoRepository,
            ParticipanteService participanteService,
            EntrenadorRepository entrenadorRepository) {
        this.equipoRepository = equipoRepository;
        this.categoriaEdadRepository = categoriaEdadRepository;
        this.deporteRepository = deporteRepository;
        this.entrenamientoRepository = entrenamientoRepository;
        this.entrenamientoConcretoRepository = entrenamientoConcretoRepository;
        this.partidoRepository = partidoRepository;
        this.participanteService = participanteService;
        this.entrenadorRepository = entrenadorRepository;
    }

    public List<Equipo> findAll() {
        return equipoRepository.findByActivoTrue();
    }

    public Optional<Equipo> findById(Integer id) {
        return equipoRepository.findById(id).filter(equipo -> equipo.isActivo());
    }

    public Optional<Equipo> findByIdIncludingInactive(Integer id) {
        return equipoRepository.findById(id);
    }

    public Equipo save(Equipo equipo) {
        return equipoRepository.save(equipo);
    }


    public List<Equipo> findByEntrenador_Id(int idEntrenador) {
        return equipoRepository.findByEntrenador_IdAndActivoTrue(idEntrenador);
    }

    public void validarEntrenadorAsignado(Equipo equipo) {
        if (equipo.getEntrenador() == null) {
            throw new ReglaDeNegocioException(
                    "El equipo con ID: " + equipo.getId() + " no tiene un entrenador asignado.");
        }
    }

    public List<Partido> getAllPartidos() {
        return partidoRepository.findAll();
    }

    public List<Entrenamiento> findAllEntrenamientosVigentes() {
        return entrenamientoRepository.findAllByVigenteTrue().stream()
                .filter(entrenamiento -> entrenamiento.getEquipo().isActivo())
                .toList();
    }

    public boolean puedeEquipo(int idEquipo, int idSocio, int edad, String genero) {

        Equipo equipo = findById(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));

        if (equipo.getEdadMinima() > edad || equipo.getEdadMaxima() < edad) {
            throw new ReglaDeNegocioException("El socio no cumple con la edad requerida para el equipo");
        }

        if (!equipo.getGenero().name().equalsIgnoreCase(genero)) {
            throw new ReglaDeNegocioException("El socio no cumple con el género requerido para el equipo");
        }

        return true;
    }

    @Transactional
    public EquipoDTO assignEntrenador(Integer idEquipo, Integer idEntrenador) {

        if (idEntrenador == null || idEquipo == null) {
            throw new ReglaDeNegocioException("El id del entrenador o del equipo no puede ser nulo");
        }

        if (idEntrenador <= 0 || idEquipo <= 0) {
            throw new ReglaDeNegocioException("El id del entrenador o del equipo no puede ser menor o igual a cero");
        }

        Equipo equipo = equipoRepository.findActiveByIdForUpdate(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));

        Entrenador entrenador = entrenadorRepository.findById(idEntrenador)
                .orElseThrow(() -> new RecursoNoEncontradoException("Entrenador no encontrado"));

        long cantidadEquipos = equipoRepository.countByEntrenadorIdAndActivoTrue(entrenador.getId());

        if (cantidadEquipos >= 3 &&
                (equipo.getEntrenador() == null ||
                        !equipo.getEntrenador().getId().equals(entrenador.getId()))) {

            throw new ReglaDeNegocioException(
                    "El entrenador ya tiene asignado el máximo de equipos");
        }

        equipo.setEntrenador(entrenador);

        equipoRepository.save(equipo);
        return new EquipoDTO(equipo.getId(), equipo.getAnio(), equipo.getGenero().name(),
                equipo.getCategoriaEdad().getNombre(), equipo.getDeporte().getNombre());
    }

    public List<EquipoDTO> getAllEquipos() {
        List<Equipo> equipos = findAll();
        return equipos.stream()
                .map(equipo -> new EquipoDTO(equipo.getId(), equipo.getAnio(), equipo.getGenero().name(),
                        equipo.getCategoriaEdad().getNombre(), equipo.getDeporte().getNombre()))
                .toList();
    }

    public EquipoDTO getEquipoById(Integer idEquipo) {
        Equipo equipo = findById(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Equipo no encontrado"));

        return new EquipoDTO(equipo.getId(), equipo.getAnio(), equipo.getGenero().name(),
                equipo.getCategoriaEdad().getNombre(), equipo.getDeporte().getNombre());
    }

    public EquipoDTO createEquipo(EquipoAltaDTO equipoAltaDTO) {
        CategoriaEdad categoriaEdad = categoriaEdadRepository.findById(equipoAltaDTO.getIdCategoriaEdad())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la categoría de edad con el ID: " + equipoAltaDTO.getIdCategoriaEdad()));
        Deporte deporte = deporteRepository.findById(equipoAltaDTO.getIdDeporte())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el deporte con el ID: " + equipoAltaDTO.getIdDeporte()));
        validarReferenciasActivas(categoriaEdad, deporte);

        Equipo equipo = new Equipo();
        equipo.setAnio(Year.now(ZoneId.of("America/Argentina/Cordoba")));
        equipo.setGenero(Genero.valueOf(equipoAltaDTO.getGenero()));
        equipo.setCategoriaEdad(categoriaEdad);
        equipo.setDeporte(deporte);

        Equipo equipoGuardado = equipoRepository.save(equipo);
        return new EquipoDTO(equipoGuardado.getId(), equipoGuardado.getAnio(),
                equipoGuardado.getGenero().name(), equipoGuardado.getCategoriaEdad().getNombre(),
                equipoGuardado.getDeporte().getNombre());
    }

    @Transactional
    public void deactivateEquipo(Integer idEquipo) {

        Equipo equipo = equipoRepository.findActiveByIdForUpdate(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un equipo activo con el ID: " + idEquipo));

        participanteService.deleteAllByEquipoId(idEquipo);
        entrenamientoRepository.desactivarVigentesByEquipoId(idEquipo);
        equipo.setActivo(false);
        equipoRepository.save(equipo);
    }

    @Transactional
    public EquipoDTO updateEquipo(Integer idEquipo, EquipoAltaDTO equipoAltaDTO) {

        Equipo equipo = equipoRepository.findActiveByIdForUpdate(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un equipo activo con el ID: " + idEquipo));

        CategoriaEdad categoriaEdad = categoriaEdadRepository.findById(equipoAltaDTO.getIdCategoriaEdad())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la categoría de edad con el ID: " + equipoAltaDTO.getIdCategoriaEdad()));
        Deporte deporte = deporteRepository.findById(equipoAltaDTO.getIdDeporte())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el deporte con el ID: " + equipoAltaDTO.getIdDeporte()));

        Genero genero = Genero.valueOf(equipoAltaDTO.getGenero());
        boolean cambiaCategoria = !equipo.getCategoriaEdad().getId().equals(categoriaEdad.getId());
        boolean cambiaDeporte = !equipo.getDeporte().getId().equals(deporte.getId());
        boolean cambiaIdentidad = equipo.getGenero() != genero || cambiaCategoria || cambiaDeporte;
        if (cambiaIdentidad && tieneActividades(idEquipo)) {
            throw new ReglaDeNegocioException(
                    "No se puede cambiar el género, la categoría o el deporte de un equipo con actividades asociadas.");
        }
        if (cambiaCategoria && !categoriaEdad.isActiva()) {
            throw new ReglaDeNegocioException("No se puede asignar una categoría de edad inactiva a un equipo.");
        }
        if (cambiaDeporte && !deporte.isActivo()) {
            throw new ReglaDeNegocioException("No se puede asignar un deporte inactivo a un equipo.");
        }

        equipo.setGenero(genero);
        equipo.setCategoriaEdad(categoriaEdad);
        equipo.setDeporte(deporte);

        Equipo equipoActualizado = equipoRepository.save(equipo);
        return new EquipoDTO(equipoActualizado.getId(), equipoActualizado.getAnio(),
                equipoActualizado.getGenero().name(), equipoActualizado.getCategoriaEdad().getNombre(),
                equipoActualizado.getDeporte().getNombre());
    }

    private void validarReferenciasActivas(CategoriaEdad categoriaEdad, Deporte deporte) {
        if (!categoriaEdad.isActiva()) {
            throw new ReglaDeNegocioException("No se puede asignar una categoría de edad inactiva a un equipo.");
        }
        if (!deporte.isActivo()) {
            throw new ReglaDeNegocioException("No se puede asignar un deporte inactivo a un equipo.");
        }
    }

    private boolean tieneActividades(Integer idEquipo) {
        return partidoRepository.existsByEquipo_Id(idEquipo)
                || entrenamientoRepository.existsByEquipo_Id(idEquipo)
                || entrenamientoConcretoRepository.existsByEquipo_Id(idEquipo);
    }

    public EquipoDTO activateEquipo(Integer idEquipo) {
        Equipo equipo = equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un equipo con el ID: " + idEquipo));

        if (equipo.isActivo()) {
            throw new ReglaDeNegocioException("El equipo ya está activo.");
        }

        equipo.setActivo(true);
        Equipo equipoActivado = equipoRepository.save(equipo);

        return new EquipoDTO(equipoActivado.getId(), equipoActivado.getAnio(),
                equipoActivado.getGenero().name(), equipoActivado.getCategoriaEdad().getNombre(),
                equipoActivado.getDeporte().getNombre());
    }
}