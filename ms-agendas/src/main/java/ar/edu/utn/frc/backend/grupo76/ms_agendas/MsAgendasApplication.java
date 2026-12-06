package ar.edu.utn.frc.backend.grupo76.ms_agendas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MsAgendasApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsAgendasApplication.class, args);
	}

}
