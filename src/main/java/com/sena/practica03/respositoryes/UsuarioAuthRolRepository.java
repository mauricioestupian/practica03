package com.sena.practica03.respositoryes;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sena.practica03.models.auth.UsuarioAuthRol;

public interface UsuarioAuthRolRepository extends JpaRepository<UsuarioAuthRol, Long> {

    // Consultar todas las asignaciones de roles de un usuario
    List<UsuarioAuthRol> findByUsuarioAuth_Id(
            Long usuarioAuthId);

    // Consultar únicamente las asignaciones activas
    List<UsuarioAuthRol> findByUsuarioAuth_IdAndActivoTrue(
            Long usuarioAuthId);

    // Verificar si un usuario tiene un rol activo
    boolean existsByUsuarioAuth_IdAndRol_IdAndActivoTrue(
            Long usuarioAuthId,
            Byte rolId);

    // Buscar una asignación activa específica
    Optional<UsuarioAuthRol> findByUsuarioAuth_IdAndRol_IdAndActivoTrue(
            Long usuarioAuthId,
            Byte rolId);
}

/*
 * ¿Por qué utilizamos el guion bajo en los métodos?
 * El guion bajo permite indicar explícitamente a Spring Data JPA que estamos
 * navegando por una propiedad relacionada.
 */
