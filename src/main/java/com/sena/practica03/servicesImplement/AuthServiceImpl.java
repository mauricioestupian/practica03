package com.sena.practica03.servicesImplement;

import java.util.List;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.sena.practica03.dtos.auth.LoginRequestDto;
import com.sena.practica03.dtos.auth.LoginResponseDto;
import com.sena.practica03.models.auth.UsuarioAuth;
import com.sena.practica03.models.usuarios.Usuario;
import com.sena.practica03.respositoryes.UsuarioAuthRepository;
import com.sena.practica03.security.JwtService;
import com.sena.practica03.services.AuthService;
import com.sena.practica03.services.IntentosLoginService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    // Administrador de autenticación de Spring Security
    private final AuthenticationManager authenticationManager;

    // Repositorio de cuentas de usuario
    private final UsuarioAuthRepository usuarioAuthRepository;

    // Servicio encargado de generar tokens JWT
    private final JwtService jwtService;

    // Servicio encargado de gestionar los intentos fallidos
    private final IntentosLoginService intentosLoginService;

    @Override
    public LoginResponseDto login(LoginRequestDto dto) {

        Authentication autenticacion;

        // ==================================================
        // 1. AUTENTICAR AL USUARIO
        // ==================================================

        try {

            autenticacion = authenticationManager.authenticate(

                    new UsernamePasswordAuthenticationToken(
                            dto.getUsername(),
                            dto.getPassword()));

        } catch (BadCredentialsException ex) {

            // Registrar el intento fallido en la base de datos
            intentosLoginService.registrarIntentoFallido(
                    dto.getUsername());

            // Propagar la excepción al GlobalExceptionHandler
            throw ex;
        }

        // ==================================================
        // 2. REINICIAR LOS INTENTOS FALLIDOS
        // ==================================================

        intentosLoginService.reiniciarIntentos(
                autenticacion.getName());

        // ==================================================
        // 3. RECUPERAR LA INFORMACIÓN DEL USUARIO
        // ==================================================

        UsuarioAuth usuarioAuth = usuarioAuthRepository
                .findByUserWithRolesAndUsuario(
                        autenticacion.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado"));

        Usuario usuario = usuarioAuth.getUsuario();

        // ==================================================
        // 4. RECUPERAR LOS ROLES AUTENTICADOS
        // ==================================================

        List<String> roles = autenticacion
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .distinct()
                .toList();

        // ==================================================
        // 5. GENERAR EL TOKEN JWT
        // ==================================================

        String token = jwtService.generarToken(
                usuarioAuth.getUser());

        // ==================================================
        // 6. CONSTRUIR LA RESPUESTA
        // ==================================================

        return LoginResponseDto.builder()
                .id(usuarioAuth.getId())
                .user(usuarioAuth.getUser())
                .nombreCompleto(
                        usuario.getNom() + " " + usuario.getApe())
                .roles(roles)
                .token(token)
                .build();
    }
}