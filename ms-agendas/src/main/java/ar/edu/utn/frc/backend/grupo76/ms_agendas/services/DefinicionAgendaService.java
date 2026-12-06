package ar.edu.utn.frc.backend.grupo76.ms_agendas.services;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.CrearDefinicionAgendaRequest;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.DefinicionAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.DetalleDefinicionAgendaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.DefinicionAgenda;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.DetalleDefinicionAgenda;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.InstalacionDeportiva;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.DefinicionAgendaRepository;
import jakarta.transaction.Transactional;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;

@Service
public class DefinicionAgendaService {
    private final DefinicionAgendaRepository definicionAgendaRepository;
    private final DetalleDefinicionAgendaService detalleDefinicionAgendaService;
    private final InstalacionDeportivaService instalacionDeportivaService;

    public DefinicionAgendaService(DefinicionAgendaRepository definicionAgendaRepository,
                                  DetalleDefinicionAgendaService detalleDefinicionAgendaService,
                                  InstalacionDeportivaService instalacionDeportivaService) {
        this.definicionAgendaRepository = definicionAgendaRepository;
        this.detalleDefinicionAgendaService = detalleDefinicionAgendaService;
        this.instalacionDeportivaService = instalacionDeportivaService;
    }

    public List<DefinicionAgenda> findAll() {
        return definicionAgendaRepository.findAll();
    }

    public Optional<DefinicionAgenda> findById(Integer id) {
        return definicionAgendaRepository.findById(id);
    }

    public DefinicionAgendaDTO obtenerDefinicionAgendaVigentePorInstalacionDeportiva(Integer idInstalacionDeportiva) {
        if (!instalacionDeportivaService.existsById(idInstalacionDeportiva)) {
            throw new RecursoNoEncontradoException(
                    "La instalación deportiva con ID "
                    + idInstalacionDeportiva + " no existe.");
        }

        DefinicionAgenda definicionAgenda = definicionAgendaRepository.findByInstalacionDeportiva_IdAndVigente(idInstalacionDeportiva, true);
        if (definicionAgenda == null) {
            throw new RecursoNoEncontradoException(
                    "No existe una definición de agenda vigente para la instalación deportiva con ID "
                    + idInstalacionDeportiva);
        }
        return new DefinicionAgendaDTO(
                definicionAgenda.getId(),
                definicionAgenda.getDuracionTurno(),
                definicionAgenda.getVigente(),
                definicionAgenda.getInstalacionDeportiva().getNombre());

    }

        public List<DefinicionAgendaDTO> obtenerDefinicionesAgendaPorInstalacionDeportiva(Integer idInstalacionDeportiva) {
        if (!instalacionDeportivaService.existsById(idInstalacionDeportiva)) {
            throw new RecursoNoEncontradoException(
                    "La instalación deportiva con ID "
                    + idInstalacionDeportiva + " no existe.");
        }

        List<DefinicionAgenda> definicionesAgenda = definicionAgendaRepository.findByInstalacionDeportiva_Id(idInstalacionDeportiva);
        if (definicionesAgenda.isEmpty()) {
            throw new RecursoNoEncontradoException(
                    "No existen definiciónes de agenda vigente para la instalación deportiva con ID "
                    + idInstalacionDeportiva);
        }
        return definicionesAgenda.stream()
                .map(definicionAgenda -> new DefinicionAgendaDTO(
                        definicionAgenda.getId(),
                        definicionAgenda.getDuracionTurno(),
                        definicionAgenda.getVigente(),
                        definicionAgenda.getInstalacionDeportiva().getNombre()))
                .toList();

    }

    @Transactional
    public DefinicionAgendaDTO actualizarVigencia(Integer id) {
        DefinicionAgenda definicionAgenda = definicionAgendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una definición de agenda con ID " + id));

        if (!Boolean.TRUE.equals(definicionAgenda.getVigente())
                && existeDefinicionAgendaVigenteParaInstalacionDeportiva(definicionAgenda.getInstalacionDeportiva().getId())) {
            throw new ReglaDeNegocioException("Ya existe una definición vigente para esta instalación.");
        }
        definicionAgenda.setVigente(true);
        definicionAgendaRepository.save(definicionAgenda);

        return new DefinicionAgendaDTO(
                definicionAgenda.getId(),
                definicionAgenda.getDuracionTurno(),
                definicionAgenda.getVigente(),
                definicionAgenda.getInstalacionDeportiva().getNombre());
    }

    public DefinicionAgendaDTO actualizarNoVigencia(Integer id) {
        DefinicionAgenda definicionAgenda = definicionAgendaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una definición de agenda con ID " + id));

        definicionAgenda.setVigente(false);
        definicionAgendaRepository.save(definicionAgenda);

        return new DefinicionAgendaDTO(
                definicionAgenda.getId(),
                definicionAgenda.getDuracionTurno(),
                definicionAgenda.getVigente(),
                definicionAgenda.getInstalacionDeportiva().getNombre());
    }

    @Transactional
    public DefinicionAgendaDTO save(CrearDefinicionAgendaRequest request) {

        if (!instalacionDeportivaService.existsById(request.getIdInstalacionDeportiva())) {
            throw new RecursoNoEncontradoException(
                    "La instalación deportiva con ID "
                    + request.getIdInstalacionDeportiva() + " no existe.");
        }

        if (existeDefinicionAgendaVigenteParaInstalacionDeportiva(request.getIdInstalacionDeportiva()) && request.getVigente()) {
            throw new RecursoDuplicadoException(
                    "Ya existe una definición de agenda vigente para la instalación deportiva con ID "
                    + request.getIdInstalacionDeportiva());
        }

        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new ReglaDeNegocioException("La definición requiere al menos un detalle semanal.");
        }
        if (!hayConsistenciaEnDetalles(request.getDetalles(), request.getDuracionTurno())) {
            throw new ReglaDeNegocioException("Hay inconsistencias en los detalles de la definición de agenda.");
        }
        if (haySuperposicionHoraria(request.getDetalles())) {
            throw new ReglaDeNegocioException(
                    "Hay superposición horaria en los detalles de la definición de agenda.");
        }

        if (!hayConsistenciaEnDetalles(request.getDetalles(), request.getDuracionTurno())) {
            throw new ReglaDeNegocioException(
                    "Hay inconsistencias en los detalles de la definición de agenda.");
        }

        if (request.getDuracionTurno() < 30) {
            throw new ReglaDeNegocioException(
                    "La duración del turno no puede ser menor a 30.");
        }

        InstalacionDeportiva instalacion =instalacionDeportivaService.findInstalacionById(request.getIdInstalacionDeportiva());

        DefinicionAgenda definicion = new DefinicionAgenda();
        definicion.setDuracionTurno(request.getDuracionTurno());
        definicion.setVigente(request.getVigente());
        definicion.setInstalacionDeportiva(instalacion);

        DefinicionAgenda definicionGuardada = definicionAgendaRepository.save(definicion);

        crearDetalles(request.getDetalles(), definicionGuardada);

        return new DefinicionAgendaDTO(
                definicionGuardada.getId(),
                definicionGuardada.getDuracionTurno(),
                definicionGuardada.getVigente(),
                definicionGuardada.getInstalacionDeportiva().getNombre());
    }

    private void crearDetalles(List<DetalleDefinicionAgendaDTO> detallesDTO, DefinicionAgenda definicion) {

        for (DetalleDefinicionAgendaDTO detalleDTO : detallesDTO) {

            DetalleDefinicionAgenda detalle = new DetalleDefinicionAgenda();

            detalle.setDiaSemana(detalleDTO.getDiaSemana());
            detalle.setHoraInicio(detalleDTO.getHoraInicio());
            detalle.setHoraFin(detalleDTO.getHoraFin());
            detalle.setDefinicionAgenda(definicion);

            detalleDefinicionAgendaService.save(detalle);
        }
    }

    public boolean existeDefinicionAgendaVigenteParaInstalacionDeportiva(Integer idInstalacionDeportiva) {
        return definicionAgendaRepository.existsByInstalacionDeportiva_IdAndVigente(idInstalacionDeportiva, true);
    }

    public boolean haySuperposicionHoraria(List<DetalleDefinicionAgendaDTO> detalles) {
        for (int i = 0; i < detalles.size(); i++) {
        for (int j = i + 1; j < detalles.size(); j++) {

            DetalleDefinicionAgendaDTO d1 = detalles.get(i);
            DetalleDefinicionAgendaDTO d2 = detalles.get(j);

            if (d1.getDiaSemana().equals(d2.getDiaSemana()) &&
                d1.getHoraInicio().isBefore(d2.getHoraFin()) &&
                d2.getHoraInicio().isBefore(d1.getHoraFin())) {

                return true;
            }
        }
    }
    return false;
    }

    public boolean hayConsistenciaEnDetalles(
        List<DetalleDefinicionAgendaDTO> detalles,
        Integer duracionTurno) {

        if (detalles == null || detalles.isEmpty() || duracionTurno == null || duracionTurno < 30 || duracionTurno > 120 || duracionTurno % 30 != 0) {
            return false;
        }

        for (DetalleDefinicionAgendaDTO detalle : detalles) {
            if (detalle == null || detalle.getDiaSemana() == null) return false;
            LocalTime horaInicio = detalle.getHoraInicio();
            LocalTime horaFin = detalle.getHoraFin();

            if (horaInicio == null || horaFin == null) {
                return false;
            }

            // La hora de fin debe ser posterior a la de inicio
            if (!horaFin.isAfter(horaInicio)) {
                return false;
            }

            // Calculamos la duración del intervalo en minutos
            long minutosDisponibles = Duration.between(horaInicio, horaFin).toMinutes();

            // Debe entrar al menos un turno completo
            if (minutosDisponibles < duracionTurno) {
                return false;
            }

            // El intervalo debe ser divisible por la duración del turno
            if (minutosDisponibles % duracionTurno != 0) {
                return false;
            }

            // El intervalo debe ser divisible por 30 minutos
            if (minutosDisponibles % 30 != 0) {
                return false;
            }

            // La hora de inicio debe ser múltiplo de 30 minutos
            if (horaInicio.getMinute() % 30 != 0) {
                return false;
            }

            // La hora de fin debe ser múltiplo de 30 minutos
            if (horaFin.getMinute() % 30 != 0) {
                return false;
            }

            // La duración del turno debe ser múltiplo de 30 minutos
            if (duracionTurno % 30 != 0) {
                return false;
            }

            // La duración del turno no puede ser mayor a la duración del intervalo
            if (duracionTurno > minutosDisponibles) {
                return false;
            }

            // La duración del turno no puede ser menor a 30 minutos
            if (duracionTurno < 30) {
                return false;
            }

            // La duracion del turno no puede ser mayor a 120 minutos
            if (duracionTurno > 120) {
                return false;
            }
        }

        return true;
    }
}