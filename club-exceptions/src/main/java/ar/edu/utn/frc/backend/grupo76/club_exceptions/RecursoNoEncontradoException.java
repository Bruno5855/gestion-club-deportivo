package ar.edu.utn.frc.backend.grupo76.club_exceptions;

/**
 * Indica que no se encontró un recurso solicitado.
 * Excepción compartida sin dependencias de Spring ni de otros microservicios.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

}
