package ar.edu.utn.frc.backend.grupo76.ms_equipos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.ZoneId;
import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling 
public class MsEquiposApplication {

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone(ZoneId.of("America/Argentina/Cordoba")));
		SpringApplication.run(MsEquiposApplication.class, args);
	}
}
