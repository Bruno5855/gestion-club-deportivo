package ar.edu.utn.frc.backend.grupo76.ms_equipos.exceptions;

import ar.edu.utn.frc.backend.grupo76.club_exceptions.OperacionNoPermitidaException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoDuplicadoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.RecursoNoEncontradoException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ReglaDeNegocioException;
import ar.edu.utn.frc.backend.grupo76.club_exceptions.ServicioExternoException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ResponseEntity<Map<String, Object>> handleOperacionNoPermitidaException(
            OperacionNoPermitidaException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Operación no permitida", ex.getMessage());
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    public ResponseEntity<Map<String, Object>> handleRecursoDuplicadoException(
            RecursoDuplicadoException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Recurso duplicado", ex.getMessage());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> handleRecursoNoEncontradoException(
            RecursoNoEncontradoException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
    }

    @ExceptionHandler(ReglaDeNegocioException.class)
    public ResponseEntity<Map<String, Object>> handleReglaDeNegocioException(
            ReglaDeNegocioException ex) {
        return buildResponse(HttpStatus.UNPROCESSABLE_CONTENT, "Violación de regla de negocio", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getAllErrors().stream()
                    .map(error -> Objects.requireNonNullElse(error.getDefaultMessage(), ""))
                    .filter(error -> !error.isBlank())
                .distinct()
                .collect(Collectors.joining("; "));

        if (mensaje.isBlank()) {
            mensaje = "La solicitud contiene datos inválidos.";
        }

        return buildResponse(HttpStatus.BAD_REQUEST, "Solicitud inválida", mensaje);
    }

    @ExceptionHandler(ServicioExternoException.class)
    public ResponseEntity<Map<String, Object>> handleServicioExternoException(
            ServicioExternoException ex) {
        return buildResponse(HttpStatus.SERVICE_UNAVAILABLE, "Error de servicio externo", ex.getMessage());
    }

    // Errores de autorizacion de @PreAuthorize.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, "Acceso denegado", "No tenes permisos para esta operacion.");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthentication(AuthenticationException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .header("WWW-Authenticate", "Bearer")
                .body(Map.of("status", 401, "error", "No autenticado", "mensaje", "Token invalido o ausente."));
    }

    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status, String error, String mensaje) {
        Map<String, Object> response = new HashMap<>();
        response.put("timestamp", LocalDateTime.now(ZoneId.of("America/Argentina/Cordoba")));
        response.put("status", status.value());
        response.put("error", error);
        response.put("mensaje", mensaje);
        return ResponseEntity.status(status).body(response);
    }
}
