package ar.edu.utn.frc.backend.grupo76.ms_agendas.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.services.AgendaService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AgendaScheduler {

    private final AgendaService agendaService;

    @Scheduled(cron = "0 0 0 20 * *", zone = "America/Argentina/Buenos_Aires")
    
    public void generarAgendasMensuales() {
        agendaService.generarAgendasMensuales(null);
    }
}
