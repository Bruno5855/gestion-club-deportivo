package ar.edu.utn.frc.backend.grupo76.ms_agendas.services;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.clients.EquiposApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.CrearInstalacionRequest;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.DeporteDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.EntrenamientoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.InstalacionDeportivaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.PartidoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.PronosticoHorarioDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.dtos.ValidacionClimaticaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Cancha;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Gimnasio;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.InstalacionDeportiva;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.models.Pileta;
import ar.edu.utn.frc.backend.grupo76.ms_agendas.repositories.InstalacionDeportivaRepository;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;

@Service
public class InstalacionDeportivaService {
    private final InstalacionDeportivaRepository instalacionDeportivaRepository;
    private final EquiposApiClient equiposApiClient;
    private final AgendaService agendaService;

    public InstalacionDeportivaService(InstalacionDeportivaRepository repository, EquiposApiClient equiposApiClient,
            AgendaService agendaService) {
        this.instalacionDeportivaRepository = repository;
        this.equiposApiClient = equiposApiClient;
        this.agendaService = agendaService;
    }

    public List<InstalacionDeportivaDTO> findAll() {
        List<InstalacionDeportiva> instalaciones = instalacionDeportivaRepository.findAll();
        if (instalaciones.isEmpty()) {
            throw new RecursoNoEncontradoException("No se encontraron instalaciones deportivas");
        }
        return instalaciones.stream().map(instalacion -> {
            InstalacionDeportivaDTO dto = new InstalacionDeportivaDTO();
            dto.setId(instalacion.getId());
            dto.setNombre(instalacion.getNombre());
            dto.setTipo(instalacion.getClass().getSimpleName().toUpperCase());
            dto.setTechada(instalacion.getTechada());
            dto.setCerrada(instalacion.getCerrada());
            if (instalacion instanceof Cancha) {
                DeporteDTO deporte = consultarDeporteValido(((Cancha) instalacion).getIdDeporte());
                dto.setDeporte(deporte.getNombre());
            } else {
                dto.setDeporte(null);
            }
            return dto;
        }).toList();
    }

    public InstalacionDeportivaDTO findById(Integer id, boolean incluirDeporte) {
        return instalacionDeportivaRepository.findById(id)
                .map(instalacion -> {
                    InstalacionDeportivaDTO dto = new InstalacionDeportivaDTO();
                    dto.setId(instalacion.getId());
                    dto.setNombre(instalacion.getNombre());
                    dto.setTipo(instalacion.getClass().getSimpleName().toUpperCase());
                    dto.setTechada(instalacion.getTechada());
                    dto.setCerrada(instalacion.getCerrada());
                    if (instalacion instanceof Cancha && incluirDeporte) {
                        DeporteDTO deporte = consultarDeporteValido(((Cancha) instalacion).getIdDeporte());
                        dto.setDeporte(deporte.getNombre());
                    } else {
                        dto.setDeporte(null);
                    }
                    return dto;
                })
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la instalación con ID: " + id));
    }

    public InstalacionDeportiva findInstalacionById(Integer id) {
        return instalacionDeportivaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la instalación con ID: " + id));
    }

    public boolean existsById(Integer id) {
        return instalacionDeportivaRepository.existsById(id);
    }

    public InstalacionDeportivaDTO save(CrearInstalacionRequest request) {
        validarCerradaYTechada(request);
        InstalacionDeportiva instalacion;

        switch (request.getTipo()) {
            case "CANCHA" -> {
                Cancha cancha = new Cancha();
                // Chequear que el idDeporte no sea null
                if (request.getIdDeporte() == null) {
                    throw new ReglaDeNegocioException("El idDeporte es obligatorio para una cancha");
                }
                // Chequear que el idDeporte exista en el ms-equipos
                consultarDeporteValido(request.getIdDeporte());
                cancha.setIdDeporte(request.getIdDeporte());
                instalacion = cancha;
            }
            case "PILETA" -> {
                Pileta pileta = new Pileta();
                instalacion = pileta;
            }
            case "GIMNASIO" -> {
                Gimnasio gimnasio = new Gimnasio();
                instalacion = gimnasio;
            }
            default -> throw new ReglaDeNegocioException(
                    "Tipo de instalación inválido");
        }
    
        instalacion.setNombre(request.getNombre());
        instalacion.setTechada(request.getTechada());
        instalacion.setCerrada(request.getCerrada());

        InstalacionDeportiva instalacionCreada = instalacionDeportivaRepository.save(instalacion);
        InstalacionDeportivaDTO dto = new InstalacionDeportivaDTO();
        dto.setId(instalacionCreada.getId());
        dto.setNombre(instalacionCreada.getNombre());
        dto.setTipo(request.getTipo());
        dto.setTechada(instalacionCreada.getTechada());
        dto.setCerrada(instalacionCreada.getCerrada());
        if (instalacionCreada instanceof Cancha) {
            DeporteDTO deporte = consultarDeporteValido(((Cancha) instalacionCreada).getIdDeporte());
            dto.setDeporte(deporte.getNombre());
        } else {
            dto.setDeporte(null);
        }
        return dto;
    }

    private void validarCerradaYTechada(CrearInstalacionRequest request) {
        if (Boolean.TRUE.equals(request.getCerrada())
                && !Boolean.TRUE.equals(request.getTechada())) {
            throw new ReglaDeNegocioException(
                    "Una instalación cerrada también debe ser techada.");
        }
    }

    private DeporteDTO consultarDeporteValido(Integer idDeporte) {

        if (idDeporte == null || idDeporte <= 0) {
            throw new ReglaDeNegocioException(
                    "El ID del deporte debe ser un número positivo.");
        }

        try {
            DeporteDTO deporte = equiposApiClient.obtenerDeportePorId(idDeporte);
            if (deporte == null) {
                throw new ServicioExternoException(
                        "ms-equipos devolvió una respuesta vacía al consultar el deporte con ID " + idDeporte);
            }

            return deporte;

        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe un deporte registrado con ID " + idDeporte);

        } catch (HttpClientErrorException ex) {

            throw new ServicioExternoException(
                    "ms-equipos rechazó la consulta del deporte "
                            + idDeporte + ". Código HTTP: "
                            + ex.getStatusCode().value());

        } catch (HttpServerErrorException ex) {

            throw new ServicioExternoException(
                    "ms-equipos presentó un error interno "
                            + "al consultar el deporte " + idDeporte
                            + ". Código HTTP: "
                            + ex.getStatusCode().value());

        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No fue posible establecer comunicación "
                            + "con ms-equipos al consultar el deporte "
                            + idDeporte);
        }
    }

    public void deleteById(Integer id) {
        if (!instalacionDeportivaRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No se encontró la instalación con ID: " + id);
        }
        instalacionDeportivaRepository.deleteById(id);
    }

    public InstalacionDeportivaDTO update(Integer id, CrearInstalacionRequest request) {
        validarCerradaYTechada(request);
        InstalacionDeportiva instalacionExistente = instalacionDeportivaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la instalación con ID: " + id));

        // Actualizar los campos de la instalación existente
        instalacionExistente.setNombre(request.getNombre());
        instalacionExistente.setTechada(request.getTechada());
        instalacionExistente.setCerrada(request.getCerrada());

        // Si el tipo de instalación ha cambiado, lanzar excepcion -> no se puede
        // cambiar el tipo de instalación
        if (!instalacionExistente.getClass().getSimpleName().equalsIgnoreCase(request.getTipo())) {
            throw new ReglaDeNegocioException("No se puede cambiar el tipo de instalación");
        }

        // Si el tipo de instalacion es cancha, actualizar el idDeporte
        if (instalacionExistente instanceof Cancha cancha) {
            // Chequear que el idDeporte no sea nulo
            if (request.getIdDeporte() == null) {
                throw new ReglaDeNegocioException("El idDeporte es obligatorio para una cancha");
            }
            consultarDeporteValido(request.getIdDeporte());
            cancha.setIdDeporte(request.getIdDeporte());
        }

        InstalacionDeportiva instalacionActualizada = instalacionDeportivaRepository.save(instalacionExistente);
        InstalacionDeportivaDTO dto = new InstalacionDeportivaDTO();
        dto.setId(instalacionActualizada.getId());
        dto.setNombre(instalacionActualizada.getNombre());
        dto.setTipo(instalacionActualizada.getClass().getSimpleName().toUpperCase());
        dto.setTechada(instalacionActualizada.getTechada());
        dto.setCerrada(instalacionActualizada.getCerrada());
        if (instalacionActualizada instanceof Cancha) {
            dto.setDeporte(consultarDeporteValido(((Cancha) instalacionActualizada).getIdDeporte()).getNombre());
        } else {
            dto.setDeporte(null);
        }
        return dto;
    }

    public List<InstalacionDeportiva> findAllInstalaciones() {
        List<InstalacionDeportiva> instalaciones = instalacionDeportivaRepository.findAll();
        if (instalaciones.isEmpty()) {
            throw new RecursoNoEncontradoException("No se encontraron instalaciones deportivas");
        }
        return instalaciones;
    }

    public boolean estaDisponibleDefinicion(Integer id, String diaSemana, LocalTime horaInicio, LocalTime horaFin,
            Integer idDeporte) {
        InstalacionDeportiva instalacion = findInstalacionById(id);
        if (instalacion == null) {
            throw new RecursoNoEncontradoException("No se encontró la instalación con ID: " + id);
        }
        if (!instalacion.estaDisponibleDefinicion(diaSemana, horaInicio, horaFin, idDeporte)) {
            throw new ReglaDeNegocioException("La instalación no está disponible en el horario solicitado");
        }
        return true;
    }

    public void ocuparPorEntrenamiento(Integer id, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
            Integer idDeporte, Integer idEntrenamiento) {
        if (fecha == null || horaInicio == null || horaFin == null || !horaInicio.isBefore(horaFin)
                || idEntrenamiento == null || idEntrenamiento <= 0) {
            throw new ReglaDeNegocioException("Datos inválidos de fecha, horario, deporte o entrenamiento.");
        }
        InstalacionDeportiva instalacion = findInstalacionById(id);
        if (instalacion == null) {
            throw new RecursoNoEncontradoException("No se encontró la instalación con ID: " + id);
        }
        // Validar deporte
        if (instalacion instanceof Cancha cancha) {
            if (!cancha.getIdDeporte().equals(idDeporte)) {
                throw new ReglaDeNegocioException("El deporte no coincide con el de la instalación.");
            }
        }
        agendaService
                .ocuparTurnosPorEntrenamiento(new EntrenamientoDTO(idEntrenamiento, fecha, horaInicio, horaFin, id));
    }

    public void ocuparPorPartido(
            Integer id,
            LocalDate fecha,
            LocalTime horaInicio,
            LocalTime horaFin,
            Integer idDeporte,
            Integer idPartido) {

        if (fecha == null || horaInicio == null || horaFin == null
                || !horaInicio.isBefore(horaFin)
                || idPartido == null || idPartido <= 0
                || idDeporte == null || idDeporte <= 0) {

            throw new ReglaDeNegocioException(
                    "Datos inválidos de fecha, horario, deporte o partido.");
        }
        InstalacionDeportiva instalacion = findInstalacionById(id);
        if (instalacion == null) {
            throw new RecursoNoEncontradoException("No se encontró la instalación con ID: " + id);
        }
        // Validar deporte
        if (instalacion instanceof Cancha cancha) {
            if (!cancha.getIdDeporte().equals(idDeporte)) {
                throw new ReglaDeNegocioException("El deporte no coincide con el de la instalación.");
            }
        }

        agendaService.ocuparTurnosPorPartido(
                new PartidoDTO(idPartido, fecha, horaInicio, horaFin, id));
    }

    public void cancelarPorEntrenamiento(
            Integer id,
            Integer idEntrenamiento) {

        findInstalacionById(id);

        if (idEntrenamiento == null || idEntrenamiento <= 0) {
            throw new ReglaDeNegocioException("ID de entrenamiento inválido.");
        }
        agendaService.cancelarPorEntrenamiento(id, idEntrenamiento);
    }

    public void cancelarPorPartido(
            Integer id,
            Integer idPartido) {

        findInstalacionById(id);

        if (idPartido == null || idPartido <= 0) {
            throw new ReglaDeNegocioException("ID de partido inválido.");
        }

        agendaService.cancelarPorPartido(id, idPartido);
    }

    public void liberarPorEntrenamiento(
            Integer id,
            Integer idEntrenamiento) {

        findInstalacionById(id);

        if (idEntrenamiento == null || idEntrenamiento <= 0) {
            throw new ReglaDeNegocioException("ID de entrenamiento inválido.");
        }

        agendaService.liberarPorEntrenamiento(id, idEntrenamiento);
    }

    public void liberarPorPartido(
            Integer id,
            Integer idPartido) {

        findInstalacionById(id);

        if (idPartido == null || idPartido <= 0) {
            throw new ReglaDeNegocioException("ID de partido inválido.");
        }

        agendaService.liberarPorPartido(id, idPartido);
    }

    public ValidacionClimaticaDTO validarSoportaClima(Integer id, PronosticoHorarioDTO request) {
        InstalacionDeportiva instalacion = findInstalacionById(id);

        if (instalacion == null) {
            throw new RecursoNoEncontradoException("No se encontró la instalación con ID: " + id);
        }

        return instalacion.validarSoportaClima(request);
    }
}
