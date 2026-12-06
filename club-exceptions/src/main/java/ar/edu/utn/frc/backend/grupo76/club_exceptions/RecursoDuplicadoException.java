package ar.edu.utn.frc.backend.grupo76.club_exceptions;

/**
 * Indica que ya existe un recurso con los datos identificadores solicitados.
 * Excepción compartida sin dependencias de Spring ni de otros microservicios.
 */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }

}
