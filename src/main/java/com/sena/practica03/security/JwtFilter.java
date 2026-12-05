package com.sena.practica03.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.AccountStatusUserDetailsChecker;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
// Es una clase abstracta proporcionada por Spring que permite ejecutar la
// lógica del filtro una vez por solicitud dentro del despacho correspondiente.
public class JwtFilter extends OncePerRequestFilter {

    // Servicio encargado de generar y validar los JWT
    private final JwtService jwtService;

    // Servicio encargado de consultar usuarios y roles
    private final DetallesUsuarioService detallesUsuarioService;

    // Componente encargado de gestionar errores HTTP 401
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;

    // Componente encargado de verificar el estado de la cuenta
    private final AccountStatusUserDetailsChecker verificadorCuenta = new AccountStatusUserDetailsChecker();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // ==================================================
        // 1. RECUPERAR EL ENCABEZADO AUTHORIZATION
        // ==================================================

        String encabezado = request.getHeader(
                HttpHeaders.AUTHORIZATION);

        // Si no existe un token Bearer, continuar la solicitud
        if (encabezado == null
                || !encabezado.regionMatches(
                        true, 0, "Bearer ", 0, 7)) {

            filterChain.doFilter(request, response);
            return;
        }

        // ==================================================
        // 2. EXTRAER EL TOKEN JWT
        // ==================================================

        String token = encabezado.substring(7);

        try {

            // ==============================================
            // 3. EXTRAER EL USUARIO DEL TOKEN
            // ==============================================

            String usuario = jwtService.extraerUsuario(token);

            if (usuario == null || usuario.isBlank()) {

                throw new BadCredentialsException(
                        "El token no contiene un usuario válido");
            }

            // ==============================================
            // 4. VERIFICAR EL CONTEXTO DE SEGURIDAD
            // ==============================================

            if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                // ==========================================
                // 5. CONSULTAR USUARIO Y ROLES ACTIVOS
                // ==========================================

                UserDetails userDetails = detallesUsuarioService
                        .loadUserByUsername(usuario);

                // ==========================================
                // 6. VALIDAR EL TOKEN
                // ==========================================

                if (!jwtService.validarToken(token, userDetails)) {

                    throw new BadCredentialsException(
                            "El token JWT no es válido");
                }

                // ==========================================
                // 7. VERIFICAR EL ESTADO DE LA CUENTA
                // ==========================================

                verificadorCuenta.check(userDetails);

                // ==========================================
                // 8. CREAR EL OBJETO DE AUTENTICACIÓN
                // ==========================================

                UsernamePasswordAuthenticationToken autenticacion = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities());

                // Incorporar información adicional de la solicitud
                autenticacion.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request));

                // ==========================================
                // 9. ESTABLECER EL CONTEXTO DE SEGURIDAD
                // ==========================================

                SecurityContext contexto = SecurityContextHolder.createEmptyContext();

                contexto.setAuthentication(autenticacion);

                SecurityContextHolder.setContext(contexto);
            }

        } catch (JwtException | IllegalArgumentException ex) {

            // Gestionar tokens inválidos, alterados o expirados
            SecurityContextHolder.clearContext();

            authenticationEntryPoint.commence(
                    request,
                    response,
                    new BadCredentialsException(
                            "Token JWT inválido o expirado", ex));

            return;

        } catch (AuthenticationException ex) {

            // Gestionar usuarios inexistentes, cuentas bloqueadas
            // o deshabilitadas y otras excepciones de autenticación
            SecurityContextHolder.clearContext();

            authenticationEntryPoint.commence(
                    request,
                    response,
                    ex);

            return;
        }

        // ==================================================
        // 10. CONTINUAR LA CADENA DE FILTROS
        // ==================================================

        filterChain.doFilter(request, response);
    }
}