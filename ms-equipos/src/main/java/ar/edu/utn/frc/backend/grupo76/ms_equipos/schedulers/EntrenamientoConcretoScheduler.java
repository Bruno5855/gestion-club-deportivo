package ar.edu.utn.frc.backend.grupo76.ms_equipos.schedulers;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ar.edu.utn.frc.backend.grupo76.ms_equipos.services.EntrenamientoConcretoService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor 
public class EntrenamientoConcretoScheduler {
    private final EntrenamientoConcretoService entrenamientoConcretoService;

    @Scheduled(cron = "0 0 0 19 * *", zone = "America/Argentina/Cordoba")
    public void generarEntrenamientosConcretos() {
        entrenamientoConcretoService.generateEntrenamientosConcretosDelMesSiguiente();
    }

    @Scheduled(cron = "0 * * * * *", zone = "America/Argentina/Cordoba")
    public void finalizarEntrenamientosConcretosTerminados() {
        entrenamientoConcretoService.finalizarEntrenamientosConcretosTerminados();
    }
}
