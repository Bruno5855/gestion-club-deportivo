package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.SociosApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.ConvocatoriaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioConvocadoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioConvocatoriaDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Convocatoria;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Partido;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.ConvocatoriaRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.PartidoRepository;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class ConvocatoriaService {
    private final ConvocatoriaRepository convocatoriaRepository;
    private final PartidoRepository partidoRepository;
    private final SociosApiClient sociosApiClient;

    public ConvocatoriaService(
            ConvocatoriaRepository convocatoriaRepository,
            PartidoRepository partidoRepository,
            SociosApiClient sociosApiClient) {
        this.convocatoriaRepository = convocatoriaRepository;
        this.partidoRepository = partidoRepository;
        this.sociosApiClient = sociosApiClient;
    }

    public List<Convocatoria> findAll() {
        return convocatoriaRepository.findAll();
    }

    public Optional<Convocatoria> findById(Integer id) {
        return convocatoriaRepository.findById(id);
    }

    public Convocatoria save(Convocatoria convocatoria) {
        return convocatoriaRepository.save(convocatoria);
    }

    public void deleteById(Integer id) {
        convocatoriaRepository.deleteById(id);
    }

    @Transactional
    public void deleteUpcomingConvocatoriasBySocio(Integer idSocio) {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba"));
        List<Convocatoria> upcomingConvocatorias = convocatoriaRepository.findByIdSocio(idSocio).stream()
                .filter(convocatoria -> !LocalDateTime.of(
                        convocatoria.getPartido().getFecha(),
                        convocatoria.getPartido().getHoraInicio()).isBefore(now))
                .toList();

        convocatoriaRepository.deleteAll(upcomingConvocatorias);
    }

    public boolean existsBySocioIdAndPartidoId(int idSocio, int idPartido) {
        return convocatoriaRepository.existsByIdSocioAndPartido_Id(idSocio, idPartido);
    }

    @Transactional
    public ConvocatoriaDTO createConvocatoria(Integer idPartido, List<Integer> idSocios) {
        if (idPartido == null) {
            throw new ReglaDeNegocioException("El ID del partido debe ser proporcionado");
        }

        if (idSocios == null || idSocios.isEmpty()) {
            throw new ReglaDeNegocioException("La lista de socios no puede estar vacía");
        }

        if (idPartido <= 0) {
            throw new ReglaDeNegocioException("El ID del partido debe ser un número positivo");
        }

        if (idSocios.stream().anyMatch(Objects::isNull)) {
            throw new ReglaDeNegocioException("La lista no puede contener IDs de socios nulos");
        }

        if (new HashSet<>(idSocios).size() != idSocios.size()) {
            throw new ReglaDeNegocioException("La lista contiene socios repetidos");
        }


        Partido partido = partidoRepository.findById(idPartido)
                .orElseThrow(() -> new RecursoNoEncontradoException("Partido no encontrado"));
        
        if (partido.getEquipo().getEntrenador() == null) {
            throw new ReglaDeNegocioException("El equipo del partido no tiene un entrenador asignado");
        }
        
        if (!partido.getNombreEstado().equals("PROGRAMADO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden registrar convocatorias para partidos en estado PROGRAMADO");
        }

        if (!partido.esFechaValidaParaRegistro()) {
            throw new ReglaDeNegocioException(
                    "No se puede registrar la convocatoria, si el partido es dentro de menos de 24 horas");
        }

        for (Integer idSocio : idSocios) {
            validarSocioConvocable(idSocio);
        }
    
        if (idSocios.stream()
                .anyMatch(idSocio -> existsBySocioIdAndPartidoId(idSocio, idPartido))) {
            throw new ReglaDeNegocioException(
                    "Uno o más socios ya están convocados para este partido");
        }
        List<SocioConvocadoDTO> sociosConvocados = new ArrayList<>();
        for (Integer idSocio : idSocios) {
            SocioConvocadoDTO socioConvocadoDTO = obtenerSocioPorId(idSocio);
            String nombreEquipo = partido.getEquipo().getNombre();
            socioConvocadoDTO.setNombreEquipo(nombreEquipo);
            sociosConvocados.add(socioConvocadoDTO);

            Convocatoria convocatoria = new Convocatoria();
            convocatoria.setIdSocio(idSocio);
            convocatoria.setPartido(partido);
            save(convocatoria);
        }
        return new ConvocatoriaDTO(idPartido, sociosConvocados);
    }

    public SocioConvocatoriaDTO obtenerSocioParaConvocarPorId(int idSocio) {
        try {
            return sociosApiClient.obtenerSocioParaConvocarPorId(idSocio);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException("No existe un socio registrado con el ID: " + idSocio);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de socios: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de socios: " + ex.getMessage());
        }
    }

    public List<Integer> findPartidoIdsBySocioIdAndEquipoId(int idSocio, Integer id) {
        return convocatoriaRepository.findPartidoIdsBySocioIdAndEquipoId(idSocio, id);
    }

    @Transactional
    public ConvocatoriaDTO updateConvocatoria(Integer idPartido, List<Integer> idSocios) {
        if (idPartido == null) {
            throw new ReglaDeNegocioException("El ID del partido debe ser proporcionado");
        }
        if (idPartido <= 0) {
            throw new ReglaDeNegocioException("El ID del partido debe ser un número positivo");
        }

        if (idSocios == null) {
            throw new ReglaDeNegocioException("La lista de socios debe ser proporcionada");
        }

        if (idSocios.stream().anyMatch(Objects::isNull)) {
            throw new ReglaDeNegocioException("La lista no puede contener IDs de socios nulos");
        }

        if (new HashSet<>(idSocios).size() != idSocios.size()) {
            throw new ReglaDeNegocioException("La lista contiene socios repetidos");
        }


        Partido partido = partidoRepository.findById(idPartido)
                .orElseThrow(() -> new RecursoNoEncontradoException("Partido no encontrado"));

        if (!partido.getNombreEstado().equals("PROGRAMADO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden actualizar convocatorias para partidos en estado PROGRAMADO");
        }

        if (!partido.esFechaValidaParaRegistro()) {
            throw new ReglaDeNegocioException(
                    "No se puede actualizar la convocatoria, si el partido es dentro de menos de 24 horas");
        }

        for (Integer idSocio : idSocios) {
            validarSocioConvocable(idSocio);
        }

        List<Convocatoria> convocatoriasExistentes = convocatoriaRepository.findByPartido_Id(idPartido);
        convocatoriaRepository.deleteAll(convocatoriasExistentes);

        List<SocioConvocadoDTO> sociosConvocados = new ArrayList<>();
        for (Integer idSocio : idSocios) {
            SocioConvocadoDTO socioConvocadoDTO = obtenerSocioPorId(idSocio);
            String nombreEquipo = partido.getEquipo().getNombre();
            socioConvocadoDTO.setNombreEquipo(nombreEquipo);
            sociosConvocados.add(socioConvocadoDTO);

            Convocatoria convocatoria = new Convocatoria();
            convocatoria.setIdSocio(idSocio);
            convocatoria.setPartido(partido);
            save(convocatoria);
        }
        return new ConvocatoriaDTO(idPartido, sociosConvocados);
    }

    private void validarSocioConvocable(Integer idSocio) {

        if (idSocio == null) {
            throw new ReglaDeNegocioException("El ID del socio no puede ser nulo");
        }

        if (idSocio <= 0) {
            throw new ReglaDeNegocioException("El ID del socio debe ser un número positivo");
        }

        SocioConvocatoriaDTO socio = obtenerSocioParaConvocarPorId(idSocio);
        if (socio == null || !Boolean.TRUE.equals(socio.getPuedePartido())) {
            String motivo = socio == null ? "No se recibieron datos de elegibilidad." : socio.getMotivo();
            throw new ReglaDeNegocioException(
                    "El socio con ID " + idSocio + " no puede ser convocado para partidos. Motivo: " + motivo);
        }
    }

    public List<SocioConvocadoDTO> getSociosByIdPartido(Integer idPartido) {
    
        if (idPartido == null) {
            throw new ReglaDeNegocioException("El ID del partido debe ser proporcionado");
        }

        if (idPartido <= 0) {
            throw new ReglaDeNegocioException("El ID del partido debe ser un número positivo");
        }

        if (!partidoRepository.existsById(idPartido)) {
            throw new RecursoNoEncontradoException("Partido no encontrado");
        }

        if (!convocatoriaRepository.existsByPartido_Id(idPartido)) {
            throw new RecursoNoEncontradoException("No hay socios convocados para este partido");
        }

        List<Convocatoria> convocatorias = convocatoriaRepository.findByPartido_Id(idPartido);
        List<SocioConvocadoDTO> sociosConvocados = new ArrayList<>();
        for (Convocatoria convocatoria : convocatorias) {
            SocioConvocadoDTO socioConvocadoDTO = obtenerSocioPorId(convocatoria.getIdSocio());
            String nombreEquipo = convocatoria.getPartido().getEquipo().getNombre();
            socioConvocadoDTO.setNombreEquipo(nombreEquipo);
            sociosConvocados.add(socioConvocadoDTO);
        }
        return sociosConvocados;
    }

    public SocioConvocadoDTO obtenerSocioPorId(int idSocio) {
        try {
            return sociosApiClient.obtenerSocioConvocadoPorId(idSocio);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException("No existe un socio registrado con el ID: " + idSocio);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de socios: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de socios: " + ex.getMessage());
        }
    }

    public List<ConvocatoriaDTO> getAllConvocatorias() {
        Map<Integer, List<SocioConvocadoDTO>> sociosPorPartido = new LinkedHashMap<>();

        for (Convocatoria convocatoria : findAll()) {
            SocioConvocadoDTO socioConvocadoDTO = obtenerSocioPorId(convocatoria.getIdSocio());
            String nombreEquipo = convocatoria.getPartido().getEquipo().getNombre();
            socioConvocadoDTO.setNombreEquipo(nombreEquipo);

            Integer idPartido = convocatoria.getPartido().getId();
            if (!sociosPorPartido.containsKey(idPartido)) {
                sociosPorPartido.put(idPartido, new ArrayList<>());
            }
            sociosPorPartido.get(idPartido).add(socioConvocadoDTO);
        }

        return sociosPorPartido.entrySet().stream()
                .map(entry -> new ConvocatoriaDTO(entry.getKey(), entry.getValue()))
                .toList();
    }

    @Transactional
    public void deleteConvocatoriasByPartido(Integer idPartido) {
        if (idPartido == null) {
            throw new ReglaDeNegocioException("El ID del partido debe ser proporcionado");
        }

        if (idPartido <= 0) {
            throw new ReglaDeNegocioException("El ID del partido debe ser un número positivo");
        }


        Partido partido = partidoRepository.findById(idPartido)
                .orElseThrow(() -> new RecursoNoEncontradoException("Partido no encontrado"));

        if (!partido.getNombreEstado().equals("PROGRAMADO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden eliminar convocatorias para partidos en estado PROGRAMADO");
        }

        if (!partido.esFechaValidaParaRegistro()) {
            throw new ReglaDeNegocioException(
                    "No se puede eliminar la convocatoria, si el partido es dentro de menos de 24 horas");
        }

        convocatoriaRepository.deleteByPartido_Id(idPartido);
    }

    @Transactional
    public void deleteSocioConvocatoria(Integer idPartido, Integer idSocio) {
        if (idPartido == null || idSocio == null) {
            throw new ReglaDeNegocioException("El ID del partido y el ID del socio deben ser proporcionados");
        }

        if (idPartido <= 0 || idSocio <= 0) {
            throw new ReglaDeNegocioException("El ID del partido y el ID del socio deben ser números positivos");
        }


        Partido partido = partidoRepository.findById(idPartido)
                .orElseThrow(() -> new RecursoNoEncontradoException("Partido no encontrado"));

        if (!partido.getNombreEstado().equals("PROGRAMADO")) {
            throw new ReglaDeNegocioException(
                    "Solo se pueden eliminar convocatorias para partidos en estado PROGRAMADO");
        }

        if (!partido.esFechaValidaParaRegistro()) {
            throw new ReglaDeNegocioException(
                    "No se puede eliminar la convocatoria, si el partido es dentro de menos de 24 horas");
        }

        convocatoriaRepository.deleteByIdSocioAndPartido_Id(idSocio, idPartido);
    }

    @Transactional
    public void deleteAllConvocatoriasBySocio(Integer idSocio) {
        if (idSocio == null || idSocio <= 0) {
            throw new ReglaDeNegocioException("El ID del socio debe ser un número positivo");
        }

        LocalDateTime limite = LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba")).plusHours(24);
        List<Convocatoria> convocatoriasEliminables = convocatoriaRepository.findByIdSocio(idSocio).stream()
                .filter(convocatoria -> {
                    Partido partido = convocatoria.getPartido();
                    LocalDateTime fechaHoraPartido = LocalDateTime.of(
                            partido.getFecha(), partido.getHoraInicio());
                    return "PROGRAMADO".equals(partido.getNombreEstado())
                            && fechaHoraPartido.isAfter(limite);
                })
                .toList();

        convocatoriaRepository.deleteAll(convocatoriasEliminables);
    }
}
