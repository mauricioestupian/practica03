package com.sena.practica03.servicesImplement;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.sena.practica03.models.auth.UsuarioAuth;
import com.sena.practica03.respositoryes.UsuarioAuthRepository;
import com.sena.practica03.services.IntentosLoginService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class IntentosLoginServiceImpl
        implements IntentosLoginService {

    private final UsuarioAuthRepository usuarioAuthRepository;

    // Número máximo de intentos permitidos
    @Value("${security.auth.max-attempts}")
    private int maxIntentos;

    // Duración del bloqueo en minutos
    @Value("${security.auth.lock-duration}")
    private long duracionBloqueo;

    // ==================================================
    // 1. REGISTRAR INTENTO FALLIDO
    // ==================================================

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarIntentoFallido(String username) {

        // Buscar la cuenta aplicando un bloqueo de escritura
        UsuarioAuth usuario = usuarioAuthRepository
                .findByUserForUpdate(username)
                .orElse(null);

        // Si el usuario no existe, no hay contador que actualizar
        if (usuario == null) {
            return;
        }

        // No registrar intentos en cuentas deshabilitadas
        if (!usuario.isHabilitado()) {
            return;
        }

        LocalDateTime ahora = LocalDateTime.now();

        // Verificar si existe un bloqueo previo
        if (usuario.getBloqueadoHasta() != null) {

            // Si el bloqueo sigue vigente, no modificarlo
            if (usuario.getBloqueadoHasta().isAfter(ahora)) {
                return;
            }

            // Si el bloqueo terminó, reiniciar los intentos
            usuario.setIntentosFallidos(0);
            usuario.setBloqueadoHasta(null);
        }

        // Recuperar el número actual de intentos
        int intentos = usuario.getIntentosFallidos() == null
                ? 0
                : usuario.getIntentosFallidos();

        // Incrementar el contador
        intentos++;

        usuario.setIntentosFallidos(intentos);

        // Verificar si alcanzó el máximo permitido
        if (intentos >= maxIntentos) {

            usuario.setBloqueadoHasta(
                    ahora.plusMinutes(duracionBloqueo));
        }

        // Persistir los cambios
        usuarioAuthRepository.save(usuario);
    }

    // ==================================================
    // 2. REINICIAR INTENTOS
    // ==================================================

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void reiniciarIntentos(String username) {

        UsuarioAuth usuario = usuarioAuthRepository
                .findByUserForUpdate(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado"));

        // Verificar nuevamente el estado de la cuenta
        if (!usuario.isHabilitado()) {

            throw new DisabledException(
                    "La cuenta se encuentra deshabilitada");
        }

        LocalDateTime ahora = LocalDateTime.now();

        // No eliminar un bloqueo vigente
        if (usuario.getBloqueadoHasta() != null
                && usuario.getBloqueadoHasta().isAfter(ahora)) {

            throw new LockedException(
                    "La cuenta se encuentra bloqueada");
        }

        // Reiniciar los intentos fallidos
        usuario.setIntentosFallidos(0);

        // Eliminar cualquier bloqueo que haya expirado
        usuario.setBloqueadoHasta(null);

        // Persistir los cambios
        usuarioAuthRepository.save(usuario);
    }
}
