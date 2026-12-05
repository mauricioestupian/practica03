package com.sena.practica03.exceptions;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
// Excepciones de autorización
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.authentication.AuthenticationServiceException;
// Excepciones de autenticación
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
// Usuario no encontrado durante la autenticación
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.sena.practica03.exceptions.CustomExceptions.ReglaNegocioException;
import com.sena.practica03.exceptions.CustomExceptions.SolicitudInvalidaException;
import com.sena.practica03.exceptions.CustomExceptions.ValidacionMultipleException;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
// Registro de errores internos
import lombok.extern.slf4j.Slf4j;

@Slf4j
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
        // 4. EXCEPCIONES DE AUTENTICACIÓN Y AUTORIZACIÓN
        // ==================================================

        // 4.1. Credenciales incorrectas o usuario inexistente
        // internamente spring security transforma UsernameNotFoundException en
        // BadCredentialsException, cuando utiliza DaoAuthenticationProvider de manera
        // predeterminada, por eso se manejan ambas excepciones en el mismo método.
        // La finalidad es evitar que un atacante pueda determinar si un nombre de
        // usuario existe o no en el sistema, ya que la respuesta será la misma para
        // ambos casos.
        @ExceptionHandler({
                        BadCredentialsException.class,
                        UsernameNotFoundException.class
        })
        public ResponseEntity<ApiErrorResponse> manejarCredencialesInvalidas(
                        RuntimeException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.UNAUTHORIZED,
                                "Credenciales inválidas",
                                request);
        }

        // 4.2. Cuenta deshabilitada
        // si la cuenta de usuario está deshabilitada, se lanza una DisabledException.
        // Este método maneja esa excepción y devuelve una respuesta con el estado HTTP
        // 401 (Unauthorized) y un mensaje indicando que las credenciales son inválidas.
        @ExceptionHandler(DisabledException.class)
        public ResponseEntity<ApiErrorResponse> manejarCuentaDeshabilitada(
                        DisabledException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.UNAUTHORIZED,
                                "Credenciales inválidas",
                                request);
        }

        // 4.3. Cuenta bloqueada temporalmente
        // si la cuenta de usuario está bloqueada temporalmente, se lanza una
        // LockedException. Este método maneja esa excepción y devuelve una respuesta
        // con el estado HTTP 401 (Unauthorized) y un mensaje indicando que las
        // credenciales son inválidas.
        // esto lo manejaremos posterior con un contador de intentos fallidos y un
        // tiempo de bloqueo temporal, para evitar ataques de fuerza bruta.
        @ExceptionHandler(LockedException.class)
        public ResponseEntity<ApiErrorResponse> manejarCuentaBloqueada(
                        LockedException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.UNAUTHORIZED,
                                "Credenciales inválidas",
                                request);
        }

        // 4.4. Cuenta o credenciales expiradas
        // Actualmente nuestro modelo no contempla fechas de expiración de cuentas ni
        // contraseñas. Por lo tanto, estos manejadores quedan preparados para futuras
        // ampliaciones y no serán activados por esas reglas hasta que las
        // implementemos.
        @ExceptionHandler({
                        AccountExpiredException.class,
                        CredentialsExpiredException.class
        })
        public ResponseEntity<ApiErrorResponse> manejarCuentaExpirada(
                        RuntimeException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.UNAUTHORIZED,
                                "Credenciales inválidas",
                                request);
        }

        // 4.5. Usuario autenticado sin permisos suficientes
        // si un usuario autenticado intenta acceder a un recurso para el cual no tiene
        // permisos suficientes, se lanza una AccessDeniedException. Este método maneja
        // esa excepción y devuelve una respuesta con el estado HTTP 403 (Forbidden) y
        // un mensaje indicando que no tiene permisos para realizar la operación.
        // ejemplo : un usuario atenticado con ROLE_CLIENTE intenta acceder a un recurso
        // que requiere ROLE_ADMIN, se lanza AccessDeniedException y se maneja aquí.
        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ApiErrorResponse> manejarAccesoDenegado(
                        AccessDeniedException ex,
                        HttpServletRequest request) {

                return construirRespuesta(
                                HttpStatus.FORBIDDEN,
                                "No tiene permisos para realizar esta operación",
                                request);
        }

        // 4.6. Fallo interno del servicio de autenticación
        @ExceptionHandler(AuthenticationServiceException.class)
        public ResponseEntity<ApiErrorResponse> manejarErrorAutenticacion(
                        AuthenticationServiceException ex,
                        HttpServletRequest request) {

                log.error("Error interno durante la autenticación", ex);

                return construirRespuesta(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "No fue posible completar la autenticación",
                                request);
        }

        // ==================================================
        // 5. MÉTODO REUTILIZABLE PARA CONSTRUIR RESPUESTAS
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
