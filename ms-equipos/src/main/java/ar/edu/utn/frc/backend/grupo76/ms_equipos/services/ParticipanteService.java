package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.SociosApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EquipoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SocioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.SociosEquipoDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Equipo;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Participante;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EquipoRepository;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.ParticipanteRepository;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import java.util.List;
import java.util.Optional;

@Service
public class ParticipanteService {
    private final ParticipanteRepository participanteRepository;
    private final EquipoRepository equipoRepository;
    private final SociosApiClient sociosApiClient;
    private final ConvocatoriaService convocatoriaService;

    public ParticipanteService(
            ParticipanteRepository participanteRepository,
            EquipoRepository equipoRepository,
            SociosApiClient sociosApiClient,
            ConvocatoriaService convocatoriaService) {
        this.participanteRepository = participanteRepository;
        this.equipoRepository = equipoRepository;
        this.sociosApiClient = sociosApiClient;
        this.convocatoriaService = convocatoriaService;
    }

    public List<Participante> findAll() {
        return participanteRepository.findAll();
    }

    public Optional<Participante> findById(Integer idSocio) {
        return participanteRepository.findById(idSocio);
    }

    public Participante save(Participante participante) {
        return participanteRepository.save(participante);
    }

    public void deleteById(Integer idSocio) {
        participanteRepository.deleteById(idSocio);
    }

    @Transactional
    public void deleteAllByEquipoId(Integer idEquipo) {
        participanteRepository.deleteAllByEquipoId(idEquipo);
    }

    public Equipo findEquipoByIdSocio(int idSocio) {
        return participanteRepository.findById(idSocio)
                .map(participante -> participante.getEquipo())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un socio participante con ID: " + idSocio));
    }

    @Transactional
    public void registerParticipante(int idSocio, int idEquipo) {
        Equipo equipo = equipoRepository.findActiveByIdForUpdate(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un equipo activo con ID: " + idEquipo));

        if (!participanteRepository.findById(idSocio).isEmpty()) {
            throw new ReglaDeNegocioException("El socio ya pertenece a un equipo");
        }

        Participante participante = new Participante();
        participante.setIdSocio(idSocio);
        participante.setEquipo(equipo);

        participanteRepository.save(participante);
    }

    @Transactional
    public void modificarEquipo(int idSocio, int idEquipo, int edad, String genero) {
        if (idSocio <= 0) {
            throw new ReglaDeNegocioException("El ID del socio debe ser un número positivo.");
        }

        Equipo equipoDestino = equipoRepository.findActiveByIdForUpdate(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un equipo activo con ID: " + idEquipo));

        Participante participante = participanteRepository.findByIdSocioForUpdate(idSocio)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un socio participante con ID: " + idSocio));

        if (participante.getEquipo().getId().equals(equipoDestino.getId())) {
            throw new ReglaDeNegocioException("El socio ya pertenece al equipo indicado.");
        }

        if (edad < equipoDestino.getEdadMinima()
                || edad > equipoDestino.getEdadMaxima()) {
            throw new ReglaDeNegocioException("El socio no cumple con la edad requerida para el equipo.");
        }

        if (!equipoDestino.getGenero().name().equalsIgnoreCase(genero)) {
            throw new ReglaDeNegocioException("El socio no cumple con el género requerido para el equipo.");
        }

        convocatoriaService.deleteUpcomingConvocatoriasBySocio(idSocio);
        participante.setEquipo(equipoDestino);
        participanteRepository.save(participante);
    }

    public EquipoDTO getEquipoBySocio(int idSocio) {
        Equipo equipo = findEquipoByIdSocio(idSocio);
        return new EquipoDTO(
                equipo.getId(),
                equipo.getAnio(),
                equipo.getGenero().name(),
                equipo.getCategoriaEdad().getNombre(),
                equipo.getDeporte().getNombre());
    }

    @Transactional
    public SociosEquipoDTO unregisterParticipante(int idSocio) {
        Participante participante = participanteRepository.findById(idSocio)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un socio participante con ID: " + idSocio));

        Equipo equipo = participante.getEquipo();
        List<SocioDTO> sociosRestantes = participanteRepository.findByEquipo_Id(equipo.getId()).stream()
                .map(participanteRestante -> participanteRestante.getIdSocio())
                .filter(idSocioEquipo -> !idSocioEquipo.equals(idSocio))
                .map(equipoId -> obtenerSocioPorId(equipoId))
                .toList();

        participanteRepository.delete(participante);
        return new SociosEquipoDTO(equipo.getId(), sociosRestantes);
    }

    public SocioDTO obtenerSocioPorId(int idSocio) {
        try {
            SocioDTO socio = sociosApiClient.obtenerSocioPorId(idSocio);
            if (socio == null) {
                throw new ServicioExternoException(
                        "El servicio de socios devolvió una respuesta vacía para el ID: " + idSocio);
            }
            return socio;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException("No existe un socio registrado con el ID: " + idSocio);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de socios: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de socios: " + ex.getMessage());
        }
    }
}