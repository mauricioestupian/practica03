package com.sena.practica03.dtos.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
// uso de Schema para documentar el DTO en Swagger/OpenAPI
@Schema(description = "Credenciales para iniciar sesión")
public class LoginRequestDto {

    @Schema(description = "Nombre de usuario registrado", example = "juan@correo.com")
    @NotBlank(message = "El nombre de usuario no puede estar vacío")
    @Size(max = 80, message = "El usuario no puede superar 80 caracteres")
    private String username;

    // uso Schemma.AccessMode.WRITE_ONLY para indicar que este campo solo se usará
    // en la solicitud y no se devolverá en la respuesta
    @Schema(description = "Contraseña del usuario", example = "Cliente123*", format = "password", accessMode = Schema.AccessMode.WRITE_ONLY)
    @NotBlank(message = "La contraseña no puede estar vacía")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

}