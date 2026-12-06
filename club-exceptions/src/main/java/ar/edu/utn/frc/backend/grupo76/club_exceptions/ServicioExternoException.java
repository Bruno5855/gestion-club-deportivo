package ar.edu.utn.frc.backend.grupo76.club_exceptions;

/**
 * Indica un error al interactuar con otro servicio o una API externa.
 * Excepción compartida sin dependencias de Spring ni de otros microservicios.
 */
public class ServicioExternoException extends RuntimeException {

    public ServicioExternoException(String mensaje) {
        super(mensaje);
    }

}
