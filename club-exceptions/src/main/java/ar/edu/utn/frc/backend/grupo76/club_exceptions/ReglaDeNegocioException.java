package ar.edu.utn.frc.backend.grupo76.club_exceptions;

/**
 * Indica el incumplimiento de una regla de negocio.
 * Excepción compartida sin dependencias de Spring ni de otros microservicios.
 */
public class ReglaDeNegocioException extends RuntimeException {

    public ReglaDeNegocioException(String mensaje) {
        super(mensaje);
    }

}
