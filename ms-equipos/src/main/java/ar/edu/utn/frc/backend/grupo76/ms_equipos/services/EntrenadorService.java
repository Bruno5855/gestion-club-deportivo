package ar.edu.utn.frc.backend.grupo76.ms_equipos.services;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.AgendasApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.request.EntrenadorAltaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenadorDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenamientoConcretoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EquipoDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.InstalacionDeportivaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.PartidoDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Entrenador;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.models.Equipo;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.repositories.EntrenadorRepository;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.clients.KeycloakAdminClient;
import ar.edu.utn.frc.backend.grupo76.ms_equipos.dtos.response.EntrenadorUsuarioDTO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EntrenadorService {
    private final EntrenadorRepository entrenadorRepository;
    private final EquipoService equipoService;
    private final EntrenamientoConcretoService entrenamientoConcretoService;
    private final AgendasApiClient agendasApiClient;
    private final KeycloakAdminClient keycloakAdminClient;

    public EntrenadorService(
            EntrenadorRepository entrenadorRepository,
            EquipoService equipoService,
            EntrenamientoConcretoService entrenamientoConcretoService,
            AgendasApiClient agendasApiClient,
            KeycloakAdminClient keycloakAdminClient) {
        this.entrenadorRepository = entrenadorRepository;
        this.equipoService = equipoService;
        this.entrenamientoConcretoService = entrenamientoConcretoService;
        this.agendasApiClient = agendasApiClient;
        this.keycloakAdminClient = keycloakAdminClient;
    }

    public List<Entrenador> findAll() {
        return entrenadorRepository.findAll();
    }

    public Optional<Entrenador> findById(int id) {
        return entrenadorRepository.findById(id);
    }

    public Entrenador save(Entrenador entrenador) {
        return entrenadorRepository.save(entrenador);
    }

    public void deleteById(int id) {
        entrenadorRepository.deleteById(id);
    }

    public List<EquipoDTO> getEquiposByIdEntrenador(int idEntrenador) {
        if (!entrenadorRepository.existsById(idEntrenador)) {
            throw new RecursoNoEncontradoException("No se encontró un entrenador con ID: " + idEntrenador);
        }
        return equipoService.findByEntrenador_Id(idEntrenador)
                .stream()
                .map(equipo -> new EquipoDTO(
                        equipo.getId(),
                        equipo.getAnio(),
                        equipo.getGenero().name(),
                        equipo.getCategoriaEdad().getNombre(),
                        equipo.getDeporte().getNombre()))
                .toList();
    }

    public List<EntrenamientoConcretoDTO> getEntrenamientosByIdEntrenador(int idEntrenador) {

        if (!entrenadorRepository.existsById(idEntrenador)) {
            throw new RecursoNoEncontradoException("No se encontró un entrenador con ID: " + idEntrenador);
        }

        List<Equipo> equipos = equipoService.findByEntrenador_Id(idEntrenador);
        if (equipos.isEmpty()) {
            throw new RecursoNoEncontradoException(
                    "No se encontraron equipos para el entrenador con ID: " + idEntrenador);
        }

        return entrenamientoConcretoService.findByEntrenador_Id(idEntrenador).stream()
                .map(entrenamientoConcreto -> new EntrenamientoConcretoDTO(
                        entrenamientoConcreto.getId(),
                        entrenamientoConcreto.getFecha(),
                        entrenamientoConcreto.getHoraInicio(),
                        entrenamientoConcreto.getHoraFin(),
                        entrenamientoConcreto.getEquipo().getGenero().name(),
                        entrenamientoConcreto.getEquipo().getCategoriaEdad().getNombre(),
                        entrenamientoConcreto.getEquipo().getDeporte().getNombre(),
                        obtenerInstalacionPorId(entrenamientoConcreto.getIdInstalacionDeportiva()).getNombre(),
                        entrenamientoConcreto.getEstado().getNombre(),
                        motivosClima(
                                entrenamientoConcreto.isSuspendidoPorClima(),
                                entrenamientoConcreto.getMotivos())))
                .toList();
    }

    public InstalacionDeportivaDTO obtenerInstalacionPorId(int idInstalacion) {
        try {
            return agendasApiClient.obtenerInstalacionPorId(idInstalacion);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe una instalación deportiva registrada con el ID: " + idInstalacion);
        } catch (RestClientResponseException ex) {
            throw new ServicioExternoException("Error al comunicarse con el servicio de agendas: " + ex.getMessage());
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException("No se pudo conectar con el servicio de agendas: " + ex.getMessage());
        }
    }

    public List<PartidoDTO> getPartidosByIdEntrenador(int idEntrenador) {

        if (!entrenadorRepository.existsById(idEntrenador)) {
            throw new RecursoNoEncontradoException("No se encontró un entrenador con ID: " + idEntrenador);
        }

        List<Equipo> equipos = equipoService.findByEntrenador_Id(idEntrenador);
        if (equipos.isEmpty()) {
            throw new RecursoNoEncontradoException(
                    "No se encontraron equipos para el entrenador con ID: " + idEntrenador);
        }
        List<PartidoDTO> partidos = new ArrayList<>();
        for (Equipo equipo : equipos) {
            partidos.addAll(equipo.getPartidos()
                    .stream()
                    .map(partido -> new PartidoDTO(
                            partido.getId(),
                            partido.getFecha(),
                            partido.getHoraInicio(),
                            partido.getHoraFin(),
                            partido.isEsLocal(),
                            partido.getRival(),
                            partido.getResultadoPropio(),
                            partido.getResultadoRival(),
                            partido.getEstado().getNombre(),
                            motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                            equipo.getGenero().name() + " - "
                                    + equipo.getCategoriaEdad().getNombre() + " - "
                                    + equipo.getDeporte().getNombre(),
                            obtenerInstalacionPorId(partido.getIdInstalacionDeportivaPrevista()).getNombre()))
                    .toList());
        }
        return partidos;
    }

    public List<PartidoDTO> getPartidosByIdEntrenadorAndIdEquipo(int idEntrenador, int idEquipo) {
        Equipo equipo = equipoService.findById(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró un equipo con ID: " + idEquipo));

        if (!existsById(idEntrenador)) {
            throw new RecursoNoEncontradoException("No se encontró un entrenador con ID: " + idEntrenador);
        }

        validarEntrenadorAsignado(equipo, idEntrenador);

        return equipo.getPartidos()
                .stream()
                .map(partido -> new PartidoDTO(
                        partido.getId(),
                        partido.getFecha(),
                        partido.getHoraInicio(),
                        partido.getHoraFin(),
                        partido.isEsLocal(),
                        partido.getRival(),
                        partido.getResultadoPropio(),
                        partido.getResultadoRival(),
                        partido.getEstado().getNombre(),
                        motivosClima(partido.isSuspendidoPorClima(), partido.getMotivos()),
                        equipo.getGenero().name() + " - "
                                + equipo.getCategoriaEdad().getNombre() + " - "
                                + equipo.getDeporte().getNombre(),
                        obtenerInstalacionPorId(partido.getIdInstalacionDeportivaPrevista()).getNombre()))
                .toList();
    }

    private boolean existsById(int idEntrenador) {
        return entrenadorRepository.existsById(idEntrenador);
    }

    public List<EntrenamientoConcretoDTO> getEntrenamientosByIdEntrenadorAndIdEquipo(int idEntrenador, int idEquipo) {
        Entrenador entrenador = entrenadorRepository.findById(idEntrenador)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró un entrenador con ID: " + idEntrenador));

        if (entrenador.getEquipos().isEmpty()) {
            throw new RecursoNoEncontradoException(
                    "El entrenador con ID: " + idEntrenador + " no tiene equipos asociados.");
        }

        Equipo equipo = equipoService.findById(idEquipo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró un equipo con ID: " + idEquipo));

        validarEntrenadorAsignado(equipo, idEntrenador);

        return entrenamientoConcretoService.findByEquipo_Id(idEquipo)
                .stream()
                .map(entrenamientoConcreto -> new EntrenamientoConcretoDTO(
                        entrenamientoConcreto.getId(),
                        entrenamientoConcreto.getFecha(),
                        entrenamientoConcreto.getHoraInicio(),
                        entrenamientoConcreto.getHoraFin(),
                        entrenamientoConcreto.getEquipo().getGenero().name(),
                        entrenamientoConcreto.getEquipo().getCategoriaEdad().getNombre(),
                        entrenamientoConcreto.getEquipo().getDeporte().getNombre(),
                        obtenerInstalacionPorId(entrenamientoConcreto.getIdInstalacionDeportiva()).getNombre(),
                        entrenamientoConcreto.getEstado().getNombre(),
                        motivosClima(
                                entrenamientoConcreto.isSuspendidoPorClima(),
                                entrenamientoConcreto.getMotivos())))
                .toList();
    }

    private List<String> motivosClima(boolean suspendidoPorClima, List<String> motivos) {
        return motivos != null && (suspendidoPorClima || !motivos.isEmpty()) ? motivos : List.of();
    }

    private void validarEntrenadorAsignado(Equipo equipo, int idEntrenador) {
        equipoService.validarEntrenadorAsignado(equipo);

        if (!equipo.getEntrenador().getId().equals(idEntrenador)) {
            throw new ReglaDeNegocioException("El entrenador con ID: " + idEntrenador
                    + " no está asociado al equipo con ID: " + equipo.getId());
        }
    }

    public List<EntrenadorDTO> getAllEntrenadores() {
        return entrenadorRepository.findAll().stream()
                .map(entrenador -> new EntrenadorDTO(
                        entrenador.getId(),
                        entrenador.getNombre(),
                        entrenador.getApellido(),
                        entrenador.getDni(),
                        entrenador.isActivo()))
                .toList();
    }

    public EntrenadorDTO getEntrenadorById(int idEntrenador) {
        return entrenadorRepository.findById(idEntrenador)
                .map(entrenador -> new EntrenadorDTO(
                        entrenador.getId(),
                        entrenador.getNombre(),
                        entrenador.getApellido(),
                        entrenador.getDni(),
                        entrenador.isActivo()))
                .orElseThrow(
                        () -> new RecursoNoEncontradoException("No se encontró un entrenador con ID: " + idEntrenador));
    }

    @Transactional
    public EntrenadorUsuarioDTO createEntrenador(
            EntrenadorAltaDTO entrenadorAltaDTO) {


        String nombre = esNombreOApellidoValido(entrenadorAltaDTO.getNombre());

        String apellido = esNombreOApellidoValido(entrenadorAltaDTO.getApellido());

        if (entrenadorRepository.existsByDni(entrenadorAltaDTO.getDni())) {
            throw new RecursoDuplicadoException(
                    "Ya existe un entrenador registrado con el DNI: " + entrenadorAltaDTO.getDni());
        }

        Entrenador entrenador = new Entrenador();

        entrenador.setNombre(nombre);
        entrenador.setApellido(apellido);
        entrenador.setDni(entrenadorAltaDTO.getDni());
        entrenador.setActivo(true);

        String username = "entrenador-" + entrenadorAltaDTO.getDni();
        KeycloakAdminClient.CuentaCreada cuenta = keycloakAdminClient.crearCuenta(
                username,
                nombre,
                apellido,
                "Entrenador");

        entrenador.setKeycloakId(cuenta.keycloakId());

        programarLimpiezaKeycloakSiRollback(cuenta.keycloakId());

        entrenadorRepository.save(entrenador);

        return new EntrenadorUsuarioDTO(
                new EntrenadorDTO(
                        entrenador.getId(),
                        entrenador.getNombre(),
                        entrenador.getApellido(),
                        entrenador.getDni(),
                        entrenador.isActivo()),
                cuenta.username(),
                cuenta.passwordTemporal());
    }

    private void programarLimpiezaKeycloakSiRollback(
            String keycloakId) {

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCompletion(int status) {

                        if (status != STATUS_COMMITTED) {
                            try {
                                keycloakAdminClient.eliminarUsuario(keycloakId);

                            } catch (RuntimeException ex) {
                                System.out.println(
                                        "No se pudo compensar el alta de Keycloak {}" + keycloakId + ex);
                            }
                        }
                    }
                });
    }

    @Transactional
    public EntrenadorDTO activateEntrenador(int idEntrenador) {

        Entrenador entrenador = entrenadorRepository.findById(idEntrenador)
                .orElseThrow(
                        () -> new RecursoNoEncontradoException("No se encontró un entrenador con ID: " + idEntrenador));

        if (entrenador.isActivo()) {
            throw new ReglaDeNegocioException("El entrenador con ID: " + idEntrenador + " ya está activo.");
        }

        entrenador.setActivo(true);
        entrenadorRepository.save(entrenador);

        return new EntrenadorDTO(
                entrenador.getId(),
                entrenador.getNombre(),
                entrenador.getApellido(),
                entrenador.getDni(),
                entrenador.isActivo());
    }

    @Transactional
    public EntrenadorDTO desactivateEntrenador(int idEntrenador) {

        Entrenador entrenador = entrenadorRepository.findById(idEntrenador)
                .orElseThrow(
                        () -> new RecursoNoEncontradoException("No se encontró un entrenador con ID: " + idEntrenador));

        if (!entrenador.isActivo()) {
            throw new ReglaDeNegocioException("El entrenador con ID: " + idEntrenador + " ya está desactivado.");
        }

        entrenador.setActivo(false);
        entrenadorRepository.save(entrenador);

        return new EntrenadorDTO(
                entrenador.getId(),
                entrenador.getNombre(),
                entrenador.getApellido(),
                entrenador.getDni(),
                entrenador.isActivo());
    }

    @Transactional
    public EntrenadorDTO updateEntrenador(int idEntrenador, EntrenadorAltaDTO entrenadorDTO) {

        Entrenador entrenador = entrenadorRepository.findById(idEntrenador)
                .orElseThrow(
                        () -> new RecursoNoEncontradoException("No se encontró un entrenador con ID: " + idEntrenador));

        String nombre = esNombreOApellidoValido(entrenadorDTO.getNombre());
        String apellido = esNombreOApellidoValido(entrenadorDTO.getApellido());

        if (entrenadorRepository.existsByNombreAndApellidoAndIdNot(entrenadorDTO.getNombre(),
                entrenadorDTO.getApellido(), idEntrenador)) {
            throw new RecursoDuplicadoException("Ya existe un entrenador registrado con el nombre y apellido: "
                    + entrenadorDTO.getNombre() + " " + entrenadorDTO.getApellido());
        }

        if (entrenadorRepository.existsByDniAndIdNot(entrenadorDTO.getDni(), idEntrenador)) {
            throw new RecursoDuplicadoException(
                    "Ya existe un entrenador registrado con el DNI: " + entrenadorDTO.getDni());
        }

        if (!entrenador.isActivo()) {
            throw new ReglaDeNegocioException(
                    "No se puede actualizar un entrenador desactivado. Por favor, active al entrenador antes de actualizar su información.");
        }

        entrenador.setNombre(nombre);
        entrenador.setApellido(apellido);
        entrenador.setDni(entrenadorDTO.getDni());
        entrenadorRepository.save(entrenador);

        return new EntrenadorDTO(
                entrenador.getId(),
                entrenador.getNombre(),
                entrenador.getApellido(),
                entrenador.getDni(),
                entrenador.isActivo());
    }

    public String esNombreOApellidoValido(String cadena) {
        if (cadena.length() > 50) {
            throw new ReglaDeNegocioException("El nombre o apellido no pueden superar los 50 caracteres.");
        }

        if (cadena.matches(".*\\d.*")) {
            throw new ReglaDeNegocioException("El nombre o apellido no pueden contener números.");
        }

        if (cadena.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new ReglaDeNegocioException("El nombre o apellido no pueden contener caracteres especiales.");
        }
        return cadena;
    }
}