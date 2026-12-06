package ar.edu.utn.frc.backend.grupo76.ms_socios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MsSociosApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsSociosApplication.class, args);
	}

}
