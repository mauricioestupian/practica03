package com.sena.practica03.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    // Clave criptográfica para firmar y verificar los JWT
    private final SecretKey clave;

    // Tiempo de vigencia del token en milisegundos
    private final long tiempoExpiracion;

    // Componente encargado de procesar y verificar los JWT
    private final JwtParser jwtParser;

    // ==================================================
    // CONSTRUCTOR E INICIALIZACIÓN
    // ==================================================

    public JwtService(
            @Value("${security.jwt.secret}") String claveSecreta,
            @Value("${security.jwt.expiration}") long tiempoExpiracion) {

        // Construir la clave criptográfica
        this.clave = obtenerClave(claveSecreta);

        // Validar el tiempo de expiración configurado
        if (tiempoExpiracion <= 0) {
            throw new IllegalArgumentException(
                    "El tiempo de expiración debe ser mayor que cero");
        }

        this.tiempoExpiracion = tiempoExpiracion;

        // Inicializar el verificador de tokens
        this.jwtParser = Jwts.parser()
                .verifyWith(this.clave)
                .build();
    }

    // ==================================================
    // 1. OBTENER LA CLAVE CRIPTOGRÁFICA
    // ==================================================

    private SecretKey obtenerClave(String claveSecreta) {

        // Recuperar los bytes originales de la clave Base64
        byte[] claveBytes = Decoders.BASE64.decode(claveSecreta);

        // Construir la clave criptográfica
        return Keys.hmacShaKeyFor(claveBytes);
    }

    // ==================================================
    // 2. GENERAR TOKEN JWT
    // ==================================================

    public String generarToken(String usuario) {

        // Validar el identificador del usuario
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException(
                    "El usuario es obligatorio para generar el token");
        }

        // Fecha y hora de generación del token
        Date fechaEmision = new Date();

        // Calcular la fecha de expiración
        Date fechaExpiracion = new Date(
                fechaEmision.getTime() + tiempoExpiracion);

        // Construir y firmar el JWT
        return Jwts.builder()
                .subject(usuario)
                .issuedAt(fechaEmision)
                .expiration(fechaExpiracion)
                .signWith(clave, Jwts.SIG.HS256)
                .compact();
    }

    // ==================================================
    // 3. OBTENER LOS CLAIMS DEL TOKEN
    // ==================================================

    private Claims obtenerClaims(String token) {

        // Verificar la firma y procesar el contenido del JWT
        return jwtParser
                .parseSignedClaims(token)
                .getPayload();
    }

    // ==================================================
    // 4. EXTRAER EL NOMBRE DE USUARIO
    // ==================================================

    public String extraerUsuario(String token) {

        return obtenerClaims(token).getSubject();
    }

    // ==================================================
    // 5. EXTRAER LA FECHA DE EMISIÓN
    // ==================================================

    public Date extraerEmision(String token) {

        return obtenerClaims(token).getIssuedAt();
    }

    // ==================================================
    // 6. EXTRAER LA FECHA DE EXPIRACIÓN
    // ==================================================

    public Date extraerExpiracion(String token) {

        return obtenerClaims(token).getExpiration();
    }

    // ==================================================
    // 7. COMPROBAR LA EXPIRACIÓN DEL TOKEN
    // ==================================================

    private boolean tokenExpirado(Claims claims) {

        Date expiracion = claims.getExpiration();

        // Rechazar tokens sin fecha de expiración
        // o cuya fecha de vencimiento ya se cumplió
        return expiracion == null
                || !expiracion.after(new Date());
    }

    // ==================================================
    // 8. VALIDAR TOKEN JWT
    // ==================================================

    public boolean validarToken(
            String token,
            UserDetails userDetails) {

        try {

            // Obtener y verificar el contenido del token
            Claims claims = obtenerClaims(token);

            // Recuperar el usuario asociado al JWT
            String usuario = claims.getSubject();

            // Verificar identidad y vigencia del token
            return usuario != null
                    && usuario.equals(userDetails.getUsername())
                    && !tokenExpirado(claims);

        } catch (JwtException | IllegalArgumentException ex) {

            // El token es inválido, está alterado o ha expirado
            return false;
        }
    }
}