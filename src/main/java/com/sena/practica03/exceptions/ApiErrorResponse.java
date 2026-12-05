package com.sena.practica03.exceptions;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/*
 * Clase que representa la respuesta de error de la API.
 * definimos la estructura de la respuesta de error que se enviará al cliente
 * cuando ocurra una excepción en la API.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
/*
 * No necesitamos @Setter, puesto que una vez construida la respuesta de error
 * no necesitamos modificarla.
 */
public class ApiErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    // Colección de errores asociados a los campos
    private Map<String, String> errores;
}
