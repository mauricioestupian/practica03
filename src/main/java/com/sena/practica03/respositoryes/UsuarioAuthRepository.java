package com.sena.practica03.respositoryes;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sena.practica03.models.auth.UsuarioAuth;

import jakarta.persistence.LockModeType;

public interface UsuarioAuthRepository extends JpaRepository<UsuarioAuth, Long> {

        // metodo para verificar si un usuario ya existe en la base de datos
        boolean existsByUser(String user);

        // metodo para buscar un usuario por su nombre de usuario
        Optional<UsuarioAuth> findByUser(String user);

        /*
         * se incluye una consulta con JOIN FETCH para cargar el Usuario (necesario para
         * armar nombreCompleto en LoginResponseDto) y los roles activos en una sola
         * consulta, evitando problemas de LazyInitializationException al autenticar.
         */
        @Query("""
                        SELECT ua FROM UsuarioAuth ua
                        LEFT JOIN FETCH ua.usuario u
                        LEFT JOIN FETCH ua.roles uar
                        LEFT JOIN FETCH uar.rol r
                        WHERE ua.user = :user
                        """)
        Optional<UsuarioAuth> findByUserWithRolesAndUsuario(@Param("user") String user);

        // Consultar la cuenta con bloqueo de escritura
        // para actualizar de manera segura los intentos fallidos
        // la propiedad LockModeType.PESSIMISTIC_WRITE indica que se debe adquirir un
        // bloqueo de escritura en la fila correspondiente al usuario, evitando que
        // otros hilos puedan modificarla mientras se realiza la operación de
        // actualización.
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
                        SELECT ua FROM UsuarioAuth ua
                        WHERE ua.user = :user
                        """)
        Optional<UsuarioAuth> findByUserForUpdate(
                        @Param("user") String user);
}
