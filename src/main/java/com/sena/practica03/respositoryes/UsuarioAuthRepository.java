package com.sena.practica03.respositoryes;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.practica03.models.auth.UsuarioAuth;

public interface UsuarioAuthRepository extends JpaRepository<UsuarioAuth, Long> {

    // metodo para verificar si un usuario ya existe en la base de datos
    boolean existsByUser(String user);

    // metodo para buscar un usuario por su nombre de usuario
    Optional<UsuarioAuth> findByUser(String user);

    @Query("""
            SELECT ua FROM UsuarioAuth ua
            LEFT JOIN FETCH ua.usuario u
            LEFT JOIN FETCH ua.roles uar
            LEFT JOIN FETCH uar.rol r
            WHERE ua.user = :user
            """)
    Optional<UsuarioAuth> findByUserWithRolesAndUsuario(@Param("user") String user);
    /*
     * se incluye una consulta con JOIN FETCH para cargar el Usuario (necesario para
     * armar nombreCompleto en LoginResponseDto) y los roles activos en una sola
     * consulta, evitando problemas de LazyInitializationException al autenticar.
     */
}
