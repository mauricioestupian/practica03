package com.sena.practica03.services;

public interface IntentosLoginService {

    // Registrar un intento de autenticación fallido
    void registrarIntentoFallido(String username);

    // Reiniciar los intentos después de una autenticación exitosa
    void reiniciarIntentos(String username);
}
