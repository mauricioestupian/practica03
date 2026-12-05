package com.sena.practica03.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sena.practica03.dtos.auth.LoginRequestDto;
import com.sena.practica03.dtos.auth.LoginResponseDto;
import com.sena.practica03.exceptions.ApiErrorResponse;
import com.sena.practica03.services.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Operaciones de autenticación del sistema veterinario")
public class AuthController {

    // Inyección del servicio mediante su interfaz
    private final AuthService authService;

    // ==================================================
    // INICIO DE SESIÓN
    // ==================================================

    @Operation(summary = "Iniciar sesión", description = """
            Autentica al usuario mediante su nombre de usuario
            y contraseña. Si las credenciales son válidas y
            la cuenta se encuentra habilitada, retorna la
            información del usuario, sus roles activos
            y un token JWT.
            """)
    @ApiResponses(value = {

            @ApiResponse(responseCode = "200", description = "Autenticación exitosa", content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponseDto.class))),

            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),

            @ApiResponse(responseCode = "401", description = """
                    Credenciales incorrectas, cuenta deshabilitada
                    o temporalmente bloqueada
                    """, content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),

            @ApiResponse(responseCode = "500", description = "Error interno durante la autenticación", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto dto) {

        // Ejecutar el proceso de autenticación
        LoginResponseDto respuesta = authService.login(dto);

        // Retornar la información del usuario autenticado
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(respuesta);
    }
}