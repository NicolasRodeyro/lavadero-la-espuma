package com.laespuma.lavadero.config;

import com.laespuma.lavadero.domain.ReglaNegocioException;
import com.laespuma.lavadero.service.NoEncontradoException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.Map;
import java.util.TreeMap;

// Todos los errores salen como Problem Details (RFC 9457); "regla" dice qué regla del negocio se incumplió.
@RestControllerAdvice
public class ManejadorDeErrores extends ResponseEntityExceptionHandler {

    private static final String TIPO_BASE = "https://lavadero-la-espuma/errores/";

    // El pedido está bien formado pero el negocio no lo permite: 422.
    @ExceptionHandler(ReglaNegocioException.class)
    public ProblemDetail reglaDeNegocio(ReglaNegocioException e) {
        ProblemDetail problema = problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regla de negocio incumplida",
                e.getMessage(), e.getRegla());
        problema.setProperty("regla", e.getRegla());
        return problema;
    }

    @ExceptionHandler(NoEncontradoException.class)
    public ProblemDetail noEncontrado(NoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, "Recurso inexistente", e.getMessage(), "NO_ENCONTRADO");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail parametroInvalido(MethodArgumentTypeMismatchException e) {
        return problema(HttpStatus.BAD_REQUEST, "Parámetro inválido",
                "El parámetro " + e.getName() + " tiene un valor inválido: " + e.getValue(), "FORMATO_INVALIDO");
    }

    // Bean Validation: devuelve qué campo falló y por qué.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> errores = new TreeMap<>();
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Datos inválidos",
                "Hay campos con formato inválido", "FORMATO_INVALIDO");
        problema.setProperty("errores", errores);
        return ResponseEntity.badRequest().body(problema);
    }

    // JSON mal formado o un valor que no existe en un enum (por ejemplo tipo MOTO).
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
                                                                  HttpHeaders headers, HttpStatusCode status,
                                                                  WebRequest request) {
        return ResponseEntity.badRequest().body(problema(HttpStatus.BAD_REQUEST, "Pedido ilegible",
                "No se pudo leer el pedido. Valores permitidos: tipo SEDAN, SUV o CAMIONETA; "
                        + "servicio EXTERIOR, INTERIOR o COMPLETO; origen LOCAL o APP; fechaHora AAAA-MM-DDTHH:MM",
                "FORMATO_INVALIDO"));
    }

    private ProblemDetail problema(HttpStatus estado, String titulo, String detalle, String tipo) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, detalle);
        problema.setTitle(titulo);
        problema.setType(URI.create(TIPO_BASE + tipo));
        return problema;
    }
}
