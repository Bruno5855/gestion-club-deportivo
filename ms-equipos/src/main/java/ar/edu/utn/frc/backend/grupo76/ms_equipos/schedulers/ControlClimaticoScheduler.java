
package ar.edu.utn.frc.backend.grupo76.ms_equipos.schedulers;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.ControlClimaticoService;

@Component
public class ControlClimaticoScheduler {

    private final ControlClimaticoService controlClimaticoService;

    public ControlClimaticoScheduler(
            ControlClimaticoService controlClimaticoService) {
        this.controlClimaticoService = controlClimaticoService;
    }

    //@Scheduled(cron = "0 */5 * * * *", zone = "America/Argentina/Cordoba")
    //public void controlarClima() {
    //    controlClimaticoService.controlarActividades();
    //    controlClimaticoService.reintentarCancelacionesPendientes();
    //}
}
