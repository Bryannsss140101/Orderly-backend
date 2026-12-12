package com.ordearly.ordearly.shared.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final String VALIDATION_MESSAGE = "Error de validación en los datos enviados";

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> manejarResponseStatus(ResponseStatusException exception,
            HttpServletRequest request) {
        int status = exception.getStatusCode().value();
        String message = exception.getReason() == null ? exception.getMessage() : exception.getReason();
        return respuesta(status, fraseEstado(status), message, request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarArgumentoNoValido(MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return respuesta(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(),
                VALIDATION_MESSAGE, request.getRequestURI(), errores);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> manejarRestricciones(ConstraintViolationException exception,
            HttpServletRequest request) {
        Map<String, String> errores = exception.getConstraintViolations().stream()
                .collect(Collectors.toMap(violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(), (anterior, siguiente) -> anterior, LinkedHashMap::new));
        return respuesta(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(),
                VALIDATION_MESSAGE, request.getRequestURI(), errores);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonNoLegible(HttpMessageNotReadableException exception,
            HttpServletRequest request) {
        String message = detalleFormatoInvalido(exception);
        if (message == null) {
            message = "El JSON enviado está mal formado o contiene valores inválidos";
        }
        return respuesta(HttpStatus.BAD_REQUEST.value(), HttpStatus.BAD_REQUEST.getReasonPhrase(), message,
                request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> manejarAccesoDenegado(AccessDeniedException exception,
            HttpServletRequest request) {
        return respuesta(HttpStatus.FORBIDDEN.value(), HttpStatus.FORBIDDEN.getReasonPhrase(),
                "No tiene permisos para realizar esta acción", request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> manejarAutenticacion(AuthenticationException exception,
            HttpServletRequest request) {
        return respuesta(HttpStatus.UNAUTHORIZED.value(), HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                "Credenciales inválidas o sesión expirada", request.getRequestURI(), Map.of());
    }

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class,
            PessimisticLockingFailureException.class})
    public ResponseEntity<ErrorResponse> manejarConflictoDePersistencia(Exception exception,
            HttpServletRequest request) {
        return respuesta(HttpStatus.CONFLICT.value(), HttpStatus.CONFLICT.getReasonPhrase(),
                "El recurso fue modificado por otra operación o existe un conflicto con los datos",
                request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarErrorInterno(Exception exception, HttpServletRequest request) {
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR.value(), HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "Error interno del servidor", request.getRequestURI(), Map.of());
    }

    private ResponseEntity<ErrorResponse> respuesta(int status, String error, String message, String path,
            Map<String, String> validationErrors) {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status, error, message, path, validationErrors);
        return ResponseEntity.status(status).body(body);
    }

    private String fraseEstado(int status) {
        HttpStatus estado = HttpStatus.resolve(status);
        return estado == null ? "Error" : estado.getReasonPhrase();
    }

    private String detalleFormatoInvalido(Throwable exception) {
        Throwable causa = exception;
        while (causa != null) {
            if (causa.getClass().getSimpleName().equals("InvalidFormatException")) {
                try {
                    Method getTargetType = causa.getClass().getMethod("getTargetType");
                    Class<?> targetType = (Class<?>) getTargetType.invoke(causa);
                    if (targetType.isEnum()) {
                        String valores = Arrays.stream(targetType.getEnumConstants())
                                .map(Object::toString).collect(Collectors.joining(", "));
                        String campo = ultimoCampoJson(causa);
                        String prefijo = campo == null ? "Valor inválido" : "Valor inválido para el campo '" + campo + "'";
                        return prefijo + ". Valores permitidos: " + valores;
                    }
                } catch (ReflectiveOperationException ignored) {
                    return "El JSON contiene un valor de enum inválido";
                }
            }
            causa = causa.getCause();
        }
        return null;
    }

    private String ultimoCampoJson(Throwable exception) {
        try {
            Object camino = exception.getClass().getMethod("getPath").invoke(exception);
            if (camino instanceof Iterable<?> referencias) {
                Object ultimo = null;
                for (Object referencia : referencias) {
                    ultimo = referencia;
                }
                if (ultimo != null) {
                    Object nombre = ultimo.getClass().getMethod("getFieldName").invoke(ultimo);
                    return nombre == null ? null : nombre.toString();
                }
            }
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
        return null;
    }
}
