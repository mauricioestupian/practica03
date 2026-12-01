package com.sena.practica03.exceptions;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.sena.practica03.exceptions.CustomExceptions.ReglaNegocioException;
import com.sena.practica03.exceptions.CustomExceptions.SolicitudInvalidaException;
import com.sena.practica03.exceptions.CustomExceptions.ValidacionMultipleException;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

        // ==================================================
        // 1. EXCEPCIONES PREDEFINIDAS
        // ==================================================

        // 1. Recursos no encontrados
        /*
         * Este método maneja las excepciones de tipo EntityNotFoundException.
         * Cuando se lanza esta excepción, se construye una respuesta de error
         * con el estado HTTP 404 (Not Found) y se devuelve al cliente.
         */
        // ejemplo de uso: si un cliente solicita un recurso que no existe, se lanzará
        // una EntityNotFoundException y este método se encargará de manejarla.
        // consulta de un cliente por id que no existe, se lanza EntityNotFoundException
        // y se maneja aquí.

        @ExceptionHandler(EntityNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> manejarRecursoNoEncontrado(
                        EntityNotFoundException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.NOT_FOUND,
                                ex.getMessage(),
                                request);

        }

        // 2. Argumentos inválidos
        /*
         * Este método maneja las excepciones de tipo IllegalArgumentException.
         * Cuando se lanza esta excepción, se construye una respuesta de error
         * con el estado HTTP 400 (Bad Request) y se devuelve al cliente.
         */
        // ejemplo de uso: si un cliente envía datos inválidos en una solicitud, se
        // lanzará una IllegalArgumentException y este método se encargará de manejarla.
        // consulta de un cliente por id con un valor inválido, se lanza
        // IllegalArgumentException y se maneja aquí.
        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ApiErrorResponse> manejarArgumentoInvalido(
                        IllegalArgumentException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.BAD_REQUEST,
                                ex.getMessage(),
                                request);
        }

        // ==================================================
        // 2. EXCEPCIONES PERSONALIZADAS INDEPENDIENTES
        // ==================================================

        // Recurso no encontrado
        @ExceptionHandler(RecursoNoEncontradoException.class)
        public ResponseEntity<ApiErrorResponse> manejarRecursoNoEncontrado(
                        RecursoNoEncontradoException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.NOT_FOUND,
                                ex.getMessage(),
                                request);
        }

        // Recurso duplicado
        @ExceptionHandler(RecursoDuplicadoException.class)
        public ResponseEntity<ApiErrorResponse> manejarRecursoDuplicado(
                        RecursoDuplicadoException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.CONFLICT,
                                ex.getMessage(),
                                request);
        }

        // ==================================================
        // 3. EXCEPCIONES PERSONALIZADAS ANIDADAS
        // ==================================================

        // Incumplimiento de una regla de negocio
        @ExceptionHandler(ReglaNegocioException.class)
        public ResponseEntity<ApiErrorResponse> manejarReglaNegocio(
                        ReglaNegocioException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.UNPROCESSABLE_CONTENT,
                                ex.getMessage(),
                                request);
        }

        // Solicitud inválida
        @ExceptionHandler(SolicitudInvalidaException.class)
        public ResponseEntity<ApiErrorResponse> manejarSolicitudInvalida(
                        SolicitudInvalidaException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.BAD_REQUEST,
                                ex.getMessage(),
                                request);
        }

        // ==================================================
        // 4. MÉTODO REUTILIZABLE PARA CONSTRUIR RESPUESTAS
        // ==================================================

        // Método reutilizable para construir respuestas
        /* es usado por los métodos de manejo de excepciones */
        private ResponseEntity<ApiErrorResponse> construirRespuesta(
                        HttpStatus status,
                        String mensaje,
                        HttpServletRequest request) {

                ApiErrorResponse error = ApiErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(status.value())
                                .error(status.getReasonPhrase())
                                .message(mensaje)
                                .path(request.getRequestURI())
                                .build();

                return ResponseEntity
                                .status(status)
                                .body(error);
        }

        // Manejo de múltiples errores de validación
        @ExceptionHandler(ValidacionMultipleException.class)
        public ResponseEntity<ApiErrorResponse> manejarValidacionMultiple(
                        ValidacionMultipleException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.UNPROCESSABLE_CONTENT,
                                ex.getMessage(),
                                request,
                                ex.getErrores());
        }

        // Sobrecarga del método para múltiples errores
        private ResponseEntity<ApiErrorResponse> construirRespuesta(
                        HttpStatus status,
                        String mensaje,
                        HttpServletRequest request,
                        Map<String, String> errores) {

                ApiErrorResponse error = ApiErrorResponse.builder()
                                .timestamp(LocalDateTime.now())
                                .status(status.value())
                                .error(status.getReasonPhrase())
                                .message(mensaje)
                                .path(request.getRequestURI())
                                .errores(errores)
                                .build();

                return ResponseEntity
                                .status(status)
                                .body(error);
        }

}
