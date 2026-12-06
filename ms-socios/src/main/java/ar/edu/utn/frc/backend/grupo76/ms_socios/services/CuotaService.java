package ar.edu.utn.frc.backend.grupo76.ms_socios.services;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import ar.edu.utn.frc.backend.grupo76.ms_socios.clients.EquiposApiClient;
import ar.edu.utn.frc.backend.grupo76.ms_socios.dtos.CuotaResponseDTO;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Cuota;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.EstadoCuota;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.EstadoSocio;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Mes;
import ar.edu.utn.frc.backend.grupo76.ms_socios.models.Socio;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.CuotaRepository;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.EstadoCuotaRepository;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.EstadoSocioRepository;
import ar.edu.utn.frc.backend.grupo76.ms_socios.repositories.SocioRepository;

@Service
public class CuotaService {

    private final CuotaRepository cuotaRepository;
    private final EstadoCuotaRepository estadoCuotaRepository;
    private final EstadoSocioRepository estadoSocioRepository;
    private final SocioRepository socioRepository;
    private final EquiposApiClient equiposApiClient;

    public CuotaService(CuotaRepository cuotaRepository, EstadoCuotaRepository estadoCuotaRepository,
            EstadoSocioRepository estadoSocioRepository, SocioRepository socioRepository,
            EquiposApiClient equiposApiClient) {
        this.cuotaRepository = cuotaRepository;
        this.estadoCuotaRepository = estadoCuotaRepository;
        this.estadoSocioRepository = estadoSocioRepository;
        this.socioRepository = socioRepository;
        this.equiposApiClient = equiposApiClient;
    }

    public List<Cuota> findAll() {
        return cuotaRepository.findAll();
    }

    public Optional<Cuota> findById(Integer id) {
        return cuotaRepository.findById(id);
    }

    private Cuota getCuota(Integer id) {
        return cuotaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe la cuota con ID: " + id));
    }

    @Transactional(readOnly = true)
    public CuotaResponseDTO getDatos(Integer id) {
        Cuota cuota = getCuota(id);
        return new CuotaResponseDTO(cuota);
    }

    @Transactional
    public CuotaResponseDTO pagarCuota(Integer id, LocalDate fechaPago) {
        Cuota cuota = getCuota(id);

        EstadoCuota estadoPaga = estadoCuotaRepository.findById("PAGA")
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el estado de cuota 'PAGA'"));

        if ("PAGA".equals(cuota.getEstado().getNombre())) {
            throw new ReglaDeNegocioException("La cuota ya ha sido pagada.");
        }
        cuota.setEstado(estadoPaga);
        cuota.setFechaPago(fechaPago);
        cuotaRepository.save(cuota);

        Socio socio = cuota.getSocio();

        if ("SUSPENDIDO".equals(socio.getEstado().getNombre())) {
            boolean tieneCuotasImpagas = cuotaRepository
                    .findBySocio_IdSocio(socio.getIdSocio())
                    .stream()
                    .anyMatch(c -> !"PAGA".equals(c.getEstado().getNombre()));

            if (!tieneCuotasImpagas) {
                EstadoSocio estadoActivo = estadoSocioRepository.findById("ACTIVO")
                        .orElseThrow(() -> new RecursoNoEncontradoException("No existe el estado de socio 'ACTIVO'"));

                socio.setEstado(estadoActivo);
                socioRepository.save(socio);
            }
        }

        return new CuotaResponseDTO(cuota);
    }

    public Cuota save(Cuota cuota) {
        return cuotaRepository.save(cuota);
    }

    public void deleteById(Integer id) {
        cuotaRepository.deleteById(id);
    }

    @Transactional
    public void generarCuotasMensuales() {
        LocalDate hoy = LocalDate.now();
        int mesActual = hoy.getMonthValue();
        int anioActual = hoy.getYear();
        Mes mes = Mes.values()[mesActual - 1];

        List<Socio> sociosActivos = socioRepository.findByEstado_Nombre("ACTIVO");
        EstadoCuota estadoPendiente = estadoCuotaRepository.findById("PENDIENTE")
                .orElseThrow(() -> new RecursoNoEncontradoException("Estado de cuota 'PENDIENTE' no encontrada"));

        Set<Integer> sociosConCuota = cuotaRepository.findSocioIdWithCuota(anioActual, mes);

        List<Cuota> nuevasCuotas = sociosActivos.stream()
                .filter(socio -> !sociosConCuota.contains(socio.getIdSocio()))
                .map(socio -> Cuota.builder()
                        .anio(anioActual)
                        .mes(mes)
                        .estado(estadoPendiente)
                        .monto(18000.00)
                        .fechaCreacion(hoy)
                        .fechaVencimiento(LocalDate.of(anioActual, mesActual, 10))
                        .socio(socio)
                        .build())
                .toList();

        cuotaRepository.saveAll(nuevasCuotas);
    }

    @Transactional
    public void validarVencimientos() {
        LocalDate hoy = LocalDate.now();

        List<Cuota> cuotasPendientes = cuotaRepository.findByEstadoNombre("PENDIENTE");

        EstadoCuota vencida = estadoCuotaRepository
                .findById("VENCIDA")
                .orElseThrow(() -> new RecursoNoEncontradoException("Estado de cuota 'VENCIDA' no encontrada"));

        EstadoSocio suspendido = estadoSocioRepository
                .findById("SUSPENDIDO")
                .orElseThrow(() -> new RecursoNoEncontradoException("Estado de socio 'SUSPENDIDO' no encontrada"));

        Map<Integer, Socio> sociosAfectados = new LinkedHashMap<>();

        for (Cuota cuota : cuotasPendientes) {
            if (cuota.getFechaVencimiento().isBefore(hoy)) {
                cuota.setEstado(vencida);
                Socio socio = cuota.getSocio();
                sociosAfectados.put(socio.getIdSocio(), socio);
            }
        }

        for (Socio socio : sociosAfectados.values()) {
            long cuotasVencidas = cuotaRepository.countBySocio_IdSocioAndEstado_Nombre(
                    socio.getIdSocio(), "VENCIDA");

            if (cuotasVencidas >= 2 && "ACTIVO".equals(socio.getEstado().getNombre())) {
                socio.setEstado(suspendido);
                socioRepository.save(socio);
            }

            eliminarSocioDeConvocatorias(socio);
        }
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

    @Transactional(readOnly = true)
    public List<CuotaResponseDTO> getCuotas() {
        return cuotaRepository.findAll(Sort.by(Sort.Direction.ASC, "socio"))
                .stream()
                .map(CuotaResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CuotaResponseDTO> getCuotasPendientes() {
        return cuotaRepository.findAll(Sort.by(Sort.Direction.ASC, "socio"))
                .stream()
                .filter(cuota -> "PENDIENTE".equals(cuota.getEstado().getNombre()))
                .map(CuotaResponseDTO::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CuotaResponseDTO> getCuotasVencidas() {
        return cuotaRepository.findAll(Sort.by(Sort.Direction.ASC, "socio"))
                .stream()
                .filter(cuota -> "VENCIDA".equals(cuota.getEstado().getNombre()))
                .map(CuotaResponseDTO::new)
                .toList();
    }
}