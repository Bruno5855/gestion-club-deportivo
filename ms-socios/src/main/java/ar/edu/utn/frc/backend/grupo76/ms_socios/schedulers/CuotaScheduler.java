package ar.edu.utn.frc.backend.grupo76.ms_socios.schedulers;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ar.edu.utn.frc.backend.grupo76.ms_socios.services.CuotaService;

@Component
public class CuotaScheduler {

    private final CuotaService cuotaService;

    public CuotaScheduler(CuotaService cuotaService) {
        this.cuotaService = cuotaService;
    }

    @Scheduled(
        cron = "0 0 0 1 * *",
        zone = "America/Argentina/Cordoba"
    )
    public void generarCuotasMensuales() {
        cuotaService.generarCuotasMensuales();
    }

    @Scheduled(
        cron = "0 5 0 * * *",
        zone = "America/Argentina/Cordoba"
    )
    public void validarVencimientos() {
        cuotaService.validarVencimientos();
    }
}
