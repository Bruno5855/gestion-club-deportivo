package ar.edu.utn.frc.backend.grupo76.club_exceptions;

/**
 * Indica que una operación no se permite en el contexto actual.
 * Excepción compartida sin dependencias de Spring ni de otros microservicios.
 */
public class OperacionNoPermitidaException extends RuntimeException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }

}
