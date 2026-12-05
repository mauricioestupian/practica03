package com.sena.practica03.security;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.sena.practica03.exceptions.ApiErrorResponse;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint
        implements AuthenticationEntryPoint {

    // Componente encargado de convertir objetos Java a JSON
    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException)
            throws IOException, ServletException {

        // Estado HTTP correspondiente al error
        HttpStatus status = HttpStatus.UNAUTHORIZED;

        // Construir la respuesta utilizando nuestro DTO de errores
        ApiErrorResponse error = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message("Se requiere una autenticación válida")
                .path(request.getRequestURI())
                .build();

        // Configurar el código de respuesta HTTP
        response.setStatus(status.value());

        // Establecer el formato de respuesta JSON
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Establecer la codificación de caracteres
        response.setCharacterEncoding("UTF-8");

        // Indicar el mecanismo de autenticación requerido
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");

        // Convertir el objeto Java a JSON y enviarlo al cliente
        objectMapper.writeValue(response.getOutputStream(), error);
    }
}