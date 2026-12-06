package ar.edu.utn.frc.backend.grupo76.ms_socios.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.ReporteSociosDTO.Detalle;
import ar.edu.utn.frc.backend.grupo76.ms_socios.clients.EquiposApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_socios.clients.KeycloakAdminClient;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.AltaSocioResponseDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.CuotaResponseDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.EstadoConvocatoriaDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.ReporteSociosDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.SocioPatchDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.SocioRequestDTO;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.SocioResponseDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Cuota;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.EstadoCuota;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.EstadoSocio;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Socio;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Mes;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.CuotaRepository;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.EstadoCuotaRepository;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.EstadoSocioRepository;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.SocioRepository;

@Service
public class SocioService {

    private final SocioRepository socioRepository;
    private final CuotaRepository cuotaRepository;
    private final EstadoSocioRepository estadoSocioRepository;
    private final EstadoCuotaRepository estadoCuotaRepository;
    private final EquiposApiClient equiposApiClient;
    private final KeycloakAdminClient keycloakAdminClient;

    public SocioService(SocioRepository socioRepository, CuotaRepository cuotaRepository, EstadoSocioRepository estadoSocioRepository, EstadoCuotaRepository estadoCuotaRepository, EquiposApiClient equiposApiClient, KeycloakAdminClient keycloakAdminClient) {
        this.socioRepository = socioRepository;
        this.cuotaRepository = cuotaRepository;
        this.estadoSocioRepository = estadoSocioRepository;
        this.estadoCuotaRepository = estadoCuotaRepository;
        this.equiposApiClient = equiposApiClient;
        this.keycloakAdminClient = keycloakAdminClient;
    }

    @Transactional(readOnly = true)
    public List<SocioResponseDTO> findAll() {
        return socioRepository.findAll(Sort.by(Sort.Direction.ASC, "idSocio"))
                              .stream()
                              .map(SocioResponseDTO::new)
                              .toList();
    }

    private Socio getSocio(Integer idSocio) {
        return socioRepository.findById(idSocio)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe el socio " + idSocio));
    }

    @Transactional
    public AltaSocioResponseDTO registrar(SocioRequestDTO request) {

        Socio socio = new Socio();

        if (socioRepository.existsByDni(request.getDni())) { 
            throw new RecursoDuplicadoException("Ya existe un socio registrado con el DNI " + request.getDni());
        }

        socio.setNombre(request.getNombre().trim());
        socio.setApellido(request.getApellido().trim());
        socio.setDni(request.getDni());
        socio.setFechaNacimiento(request.getFechaNacimiento());
        socio.setGenero(request.getGenero());
        socio.setFechaAlta(LocalDate.now());
        socio.setEstado(getEstadoSocio("ACTIVO"));
        socio.setIdEquipo(request.getIdEquipo());

        String username = "socio-" + request.getDni();

        KeycloakAdminClient.CuentaCreada cuenta =
                keycloakAdminClient.crearCuenta(
                        username,
                        socio.getNombre(),
                        socio.getApellido(),
                        null,
                        "Socio"
                );

        socio.setKeycloakId(cuenta.keycloakId());

        programarLimpiezaKeycloakSiRollback(cuenta.keycloakId());

        Socio socioNuevo = socioRepository.save(socio);

        if (!puedeJugarEnEquipo(
                socioNuevo.getIdEquipo(),
                socioNuevo.getIdSocio(),
                socioNuevo.getEdad(LocalDate.now()),
                socioNuevo.getGenero().name())) {

            throw new ReglaDeNegocioException("El socio no puede jugar en ese equipo.");
        }

        registrarSocioEnEquipo(socioNuevo.getIdEquipo(), socioNuevo.getIdSocio());

        EstadoCuota estadoPaga = estadoCuotaRepository
                .findById("PAGA")
                .orElseThrow(() -> new RecursoNoEncontradoException("Estado de cuota PAGA no encontrado"));

        LocalDate hoy = LocalDate.now();
        int mesActual = hoy.getMonthValue();
        int anioActual = hoy.getYear();

        Mes mes = Mes.values()[mesActual - 1];
        Double monto = 18000.00;

        Cuota cuotaInicial = new Cuota();

        cuotaInicial.setAnio(anioActual);
        cuotaInicial.setMes(mes);
        cuotaInicial.setEstado(estadoPaga);
        cuotaInicial.setMonto(monto);
        cuotaInicial.setFechaCreacion(hoy);
        cuotaInicial.setFechaPago(hoy);
        cuotaInicial.setFechaVencimiento(LocalDate.of(anioActual, mesActual, 10));
        cuotaInicial.setSocio(socioNuevo);

        cuotaRepository.save(cuotaInicial);

        return new AltaSocioResponseDTO(new SocioResponseDTO(socioNuevo), cuenta.username(), cuenta.passwordTemporal());
    }

    @Transactional
    public SocioResponseDTO modificar(Integer idSocio, SocioPatchDTO socioModificado) {
        Socio socio = getSocio(idSocio);

        if (socioModificado.getNombre() != null) {
            socio.setNombre(socioModificado.getNombre().trim());
        }

        if (socioModificado.getApellido() != null) {
            socio.setApellido(socioModificado.getApellido().trim());
        }

        if (socioModificado.getDni() != null) {
            if (socioRepository.existsByDniAndIdSocioNot(socioModificado.getDni(), idSocio)) {
                throw new RecursoDuplicadoException("Ya existe otro socio con el DNI " + socioModificado.getDni());
            }

            socio.setDni(socioModificado.getDni());
        }

        if (socioModificado.getFechaNacimiento() != null) {
            socio.setFechaNacimiento(socioModificado.getFechaNacimiento());
        }

        return new SocioResponseDTO(socioRepository.save(socio));
    }

    private EstadoSocio getEstadoSocio(String nombre) {
        String estado = nombre.trim();

        return estadoSocioRepository.findById(estado)
                .orElseThrow(() ->
                        new RecursoNoEncontradoException(
                                "No existe el estado de socio "
                                        + estado));
    }

    @Transactional(readOnly = true)
    public List<CuotaResponseDTO> getCuotas(Integer idSocio) {
        getSocio(idSocio);

        return cuotaRepository.findBySocio_IdSocio(idSocio)
                .stream()
                .map(CuotaResponseDTO::new)
                .toList();
    }
  
    @Transactional
    public void deleteById(Integer idSocio) {
        Socio socio = socioRepository.findById(idSocio)
                                     .orElseThrow(() -> new RecursoNoEncontradoException("No existe el socio con ID " + idSocio));

        if ("INACTIVO".equals(socio.getEstado().getNombre())) {
            return;
        }

        Integer idEquipo = socio.getIdEquipo();

        if (idEquipo != null) {
            eliminarSocioDeConvocatorias(socio);
        }

        EstadoSocio estadoInactivo = getEstadoSocio("INACTIVO");
        socio.setEstado(estadoInactivo);

        socioRepository.save(socio);
    }

    public void eliminarSocioDeConvocatorias(Socio socio) {
        Integer idSocio = socio.getIdSocio();
        try {
            equiposApiClient.quitarSocioConvocatorias(idSocio);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe un socio con ese id: " + idSocio);
        } catch (RestClientResponseException ex) {
            String detalle = ex.getResponseBodyAsString();
            if (detalle.isBlank()) {
                detalle = ex.getStatusText();
            }
            throw new ServicioExternoException(
                    "Error del servicio de equipos ("
                            + ex.getStatusCode().value()
                            + "): "
                            + detalle);
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No se pudo conectar con el servicio de equipos: " + ex.getMessage());
        }
    }

    @Transactional
    public EstadoConvocatoriaDTO obtenerEstadoConvocatoria(Integer idSocio) {
        Socio socio = getSocio(idSocio);
        List<Cuota> cuotas = cuotaRepository.findBySocio_IdSocio(idSocio);

        String estadoSocio = socio.getEstado().getNombre();

        long cuotasVencidas = cuotas.stream()
                .filter(cuota -> "VENCIDA".equals(cuota.getEstado().getNombre()))
                .count();

        boolean hayCuotasImpagas = cuotas.stream()
                .anyMatch(cuota -> !"PAGA".equals(cuota.getEstado().getNombre()));

        boolean debeSuspenderse = cuotasVencidas >= 2;

        String nuevoEstado;
        if ("INACTIVO".equals(estadoSocio)) {
            nuevoEstado = "INACTIVO";
        } else if ("SUSPENDIDO".equals(estadoSocio)) {
            nuevoEstado = hayCuotasImpagas ? "SUSPENDIDO" : "ACTIVO";
        } else if (debeSuspenderse) {
            nuevoEstado = "SUSPENDIDO";
        } else {
            nuevoEstado = "ACTIVO";
        }

        boolean socioActivo = "ACTIVO".equals(nuevoEstado);
        boolean puedePartido = socioActivo && cuotasVencidas == 0;
        boolean puedeEntrenamiento = socioActivo;

        String motivo;
        if ("INACTIVO".equals(nuevoEstado)) {
            motivo = "El socio no está activo.";
        } else if ("SUSPENDIDO".equals(nuevoEstado)) {
            motivo = "El socio está suspendido porque tiene cuotas vencidas.";
        } else if (cuotasVencidas > 0) {
            motivo = "Tiene una cuota vencida: no puede jugar partidos.";
        } else {
            motivo = "El socio está habilitado.";
        }

        return new EstadoConvocatoriaDTO(socio, nuevoEstado, puedePartido, puedeEntrenamiento, motivo);
    }

    private boolean puedeJugarEnEquipo(int idEquipo, int idSocio, int edad, String genero) {
        try {
            return equiposApiClient.puedeJugarEnEquipo(idEquipo, idSocio, edad, genero);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe un equipo con ese id: " + idEquipo);
        } catch (RestClientResponseException ex) {
            String detalle = ex.getResponseBodyAsString();
            if (detalle.isBlank()) {
                detalle = ex.getStatusText();
            }
            throw new ServicioExternoException(
                    "Error del servicio de equipos ("
                            + ex.getStatusCode().value()
                            + "): "
                            + detalle);
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No se pudo conectar con el servicio de equipos: " + ex.getMessage());
        }
    }

    private void registrarSocioEnEquipo(int idEquipo, int idSocio) {
        try {
            equiposApiClient.registrarSocioEnEquipo(idEquipo, idSocio);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RecursoNoEncontradoException(
                    "No existe un equipo con ese id: " + idEquipo);
        } catch (RestClientResponseException ex) {
            String detalle = ex.getResponseBodyAsString();
            if (detalle.isBlank()) {
                detalle = ex.getStatusText();
            }
            throw new ServicioExternoException(
                    "Error del servicio de equipos ("
                            + ex.getStatusCode().value()
                            + "): "
                            + detalle);
        } catch (ResourceAccessException ex) {
            throw new ServicioExternoException(
                    "No se pudo conectar con el servicio de equipos: " + ex.getMessage());
        }
    }

    public SocioResponseDTO getDatosPorDni(Integer dni) {
        Socio socio = socioRepository.findByDni(dni)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un socio con el DNI " + dni));
        return new SocioResponseDTO(socio);
    }

    public SocioResponseDTO habilitar(Integer idSocio) {
        Socio socio = getSocio(idSocio);
        EstadoSocio estadoActivo = getEstadoSocio("ACTIVO");
        if (!puedeJugarEnEquipo(socio.getIdEquipo(), socio.getIdSocio(), socio.getEdad(LocalDate.now()), socio.getGenero().name())) {
            throw new ReglaDeNegocioException("El socio no puede jugar en ese equipo.");
        }
        registrarSocioEnEquipo(socio.getIdEquipo(), socio.getIdSocio());
        socio.setEstado(estadoActivo);
        socioRepository.save(socio);
        return new SocioResponseDTO(socio);
    }

    public SocioResponseDTO modificarEquipoSocio(Integer idSocio, Integer idEquipo) {
        Socio socio = getSocio(idSocio);
        if (!puedeJugarEnEquipo(idEquipo, idSocio, socio.getEdad(LocalDate.now()), socio.getGenero().name())) {
            throw new ReglaDeNegocioException("El socio no puede jugar en ese equipo.");
        }
        equiposApiClient.cambiarSocioDeEquipo(idSocio, idEquipo, socio.getEdad(LocalDate.now()), socio.getGenero().name());
        socio.setIdEquipo(idEquipo);
        socioRepository.save(socio);
        return new SocioResponseDTO(socio);
    }

    private void programarLimpiezaKeycloakSiRollback(
        String keycloakId) {

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

            @Override
            public void afterCompletion(int status) {

                if (status != STATUS_COMMITTED) {
                    try {
                        keycloakAdminClient.eliminarUsuario(keycloakId);

                    } catch (RuntimeException ex) {
                        System.out.print("No se pudo compensar el alta de Keycloak {}" + keycloakId);
                    }
                }
            }
        });
    }

    public SocioResponseDTO getDatos(Integer idSocio) {
        Socio socio = socioRepository.findById(idSocio)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un socio con el ID " + idSocio));
        return new SocioResponseDTO(socio);
    }

    public Integer getIdSocioByKeycloakId(String keycloakId) {
        Socio socio = socioRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un socio con el keycloakId " + keycloakId));
        return socio.getIdSocio();
    }

    public List<SocioResponseDTO> getSociosPorEquipo(Integer idEquipo) {
        List<Socio> socios = socioRepository.findAll()
                .stream()
                .filter(socio -> socio.getIdEquipo() != null && socio.getIdEquipo().equals(idEquipo))
                .toList();

        return socios.stream()
                .map(SocioResponseDTO::new)
                .toList();
    }

    public List<SocioResponseDTO> getSociosInhabilitados() {
        List<Socio> socios = socioRepository.findAll()
                .stream()
                .filter(socio -> socio.getEstado() != null && (socio.getEstado().getNombre().equals("SUSPENDIDO") || socio.getEstado().getNombre().equals("INACTIVO")))
                .toList();

        return socios.stream()
                .map(SocioResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ReporteSociosDTO getReporteSocios() {
        long activos = socioRepository.countByEstado_Nombre("ACTIVO");
        long inactivos = socioRepository.countByEstado_Nombre("INACTIVO");
        long suspendidos = socioRepository.countByEstado_Nombre("SUSPENDIDO");
        long total = activos + inactivos + suspendidos;

        return new ReporteSociosDTO(total, calcularDetalle(activos, total), calcularDetalle(inactivos, total), calcularDetalle(suspendidos, total));
    }

    private Detalle calcularDetalle(long cantidad, long total) {
        double porcentaje = 0.0;

        if (total > 0) {
            double porcentajeSinRedondear = cantidad * 100.0 / total;
            porcentaje = Math.round(porcentajeSinRedondear * 100) / 100.0;
        }

        return new ReporteSociosDTO.Detalle(cantidad, porcentaje);
    }
}