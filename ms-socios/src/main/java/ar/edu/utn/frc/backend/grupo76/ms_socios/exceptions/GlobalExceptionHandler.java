package ar.edu.utn.frc.backend.grupo76.ms_socios.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.OperacionNoPermitidaException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> manejarValidacion(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                detalle
        );
        problema.setTitle("Datos de solicitud inválidos");

        return ResponseEntity.badRequest().body(problema);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ProblemDetail> manejarRecursoNoEncontrado(
            RecursoNoEncontradoException ex) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            ex.getMessage()
        );

        problema.setTitle("Recurso no encontrado");

        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(problema);
    }
    
    @ExceptionHandler(ReglaDeNegocioException.class)
    public ResponseEntity<ProblemDetail> manejarReglaNegocio(ReglaDeNegocioException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
        );

        problema.setTitle("Error de regla de negocio");

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(problema);
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<ProblemDetail> manejarRecursoDuplicado(
            RecursoDuplicadoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            ex.getMessage()
        );

        problema.setTitle("Recurso duplicado");

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(problema);
    }

    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ResponseEntity<ProblemDetail> manejarOperacionNoPermitida(
            OperacionNoPermitidaException ex) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
            HttpStatus.CONFLICT,
            ex.getMessage()
        );

        problema.setTitle("Operación no permitida");

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(problema);
    }

    // Argumentos inválidos - 400
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> manejarArgumentoInvalido(
            IllegalArgumentException ex) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            ex.getMessage()
        );

        problema.setTitle("Solicitud inválida");

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(problema);
    }

    @ExceptionHandler(ServicioExternoException.class)
    public ResponseEntity<ProblemDetail> manejarErrorServicioExterno(
            ServicioExternoException ex) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_GATEWAY,
            ex.getMessage()
        );

        problema.setTitle("Error del servicio externo");

        return ResponseEntity
            .status(HttpStatus.BAD_GATEWAY)
            .body(problema);
    }

    // @PreAuthorize denegado: no convertirlo en 500.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> accesoDenegado(AccessDeniedException ex) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
                "No tenes permisos para realizar esta operacion.");
        p.setTitle("Acceso denegado");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(p);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ProblemDetail> autenticacionFallida(AuthenticationException ex) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
                "Se requiere un token valido.");
        p.setTitle("No autenticado");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header("WWW-Authenticate", "Bearer").body(p);
    }

    // Errores inesperados - 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> manejarErrorGeneral(
            Exception ex) {

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Ocurrió un error interno en el microservicio de socios"
        );

        problema.setTitle("Error interno del servidor");

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(problema);
    }
}