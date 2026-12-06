package ar.edu.utn.frc.backend.grupo76.ms_agendas.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ar.edu.utn.frc.backend.grupo76.ms_agendas.services.TurnoService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TurnoScheduler {

    private final TurnoService turnoService;

    @Scheduled(
        cron = "0 * * * * *",
        zone = "America/Argentina/Buenos_Aires"
    )
    public void finalizarTurnosVencidos() {

        int cantidad = turnoService.finalizarTurnosVencidos();

        if (cantidad > 0) {
            System.out.println("Se finalizaron " + cantidad + " turnos vencidos.");
        }
    }
}

