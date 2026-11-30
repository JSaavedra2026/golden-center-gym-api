package com.goldencenter.goldencentergymapi.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

/**
 * Manejador global de errores.
 * Devuelve respuestas JSON con mensajes claros en lugar de errores genéricos.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Errores de validación (@NotBlank, @Pattern, @Email, @Size...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidaciones(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errores.put(error.getField(), error.getDefaultMessage()));

        return construirRespuesta(400, "Error de validación", errores);
    }

    // Errores de negocio: no encontrado (404), duplicado (409)
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarEstado(
            ResponseStatusException ex) {

        return construirRespuesta(ex.getStatusCode().value(), ex.getReason(), null);
    }

    // JSON mal formado o tipo de dato incorrecto en el cuerpo
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJsonInvalido(
            HttpMessageNotReadableException ex) {

        return construirRespuesta(400,
                "El cuerpo de la solicitud es inválido o tiene datos de tipo incorrecto",
                null);
    }

    // Tipo incorrecto en la URL (por ejemplo /clientes/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> manejarTipoUrl(
            MethodArgumentTypeMismatchException ex) {

        return construirRespuesta(400,
                "El valor '" + ex.getValue() + "' no es válido para el parámetro '"
                        + ex.getName() + "'",
                null);
    }

    // Arma el cuerpo JSON de la respuesta
    private ResponseEntity<Map<String, Object>> construirRespuesta(
            int estado, String mensaje, Object errores) {

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("estado", estado);
        cuerpo.put("mensaje", mensaje);
        if (errores != null) {
            cuerpo.put("errores", errores);
        }
        return ResponseEntity.status(estado).body(cuerpo);
    }
}
