package com.sena.practica03.services;

import com.sena.practica03.dtos.auth.LoginRequestDto;
import com.sena.practica03.dtos.auth.LoginResponseDto;

public interface AuthService {

    // Autenticar al usuario y generar el token JWT
    LoginResponseDto login(LoginRequestDto dto);
}
