package com.sena.practica03.security;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.sena.practica03.exceptions.ApiErrorResponse;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class JwtAccessDeniedHandler
        implements AccessDeniedHandler {

    // Componente encargado de convertir objetos Java a JSON
    private final ObjectMapper objectMapper;

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException)
            throws IOException, ServletException {

        // Estado HTTP correspondiente al acceso denegado
        HttpStatus status = HttpStatus.FORBIDDEN;

        // Construir la respuesta utilizando nuestro DTO de errores
        ApiErrorResponse error = ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message("No tiene permisos para realizar esta operación")
                .path(request.getRequestURI())
                .build();

        // Configurar el código de respuesta HTTP
        response.setStatus(status.value());

        // Establecer el formato de respuesta JSON
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        // Establecer la codificación de caracteres
        response.setCharacterEncoding("UTF-8");

        // Convertir el objeto Java a JSON y enviarlo al cliente
        objectMapper.writeValue(response.getOutputStream(), error);
    }
}
