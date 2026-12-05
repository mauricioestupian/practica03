package com.sena.practica03.respositoryes;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sena.practica03.models.auth.Rol;

public interface RolRepository extends JpaRepository<Rol, Byte> {

    // metodo para buscar un rol por su nombre
    Optional<Rol> findByNombre(String nombre);

    // metodo para verificar si un rol existe por su nombre
    boolean existsByNombre(String nombre);

    // el uso de palabras como findBy y existsBy en los nombres de los métodos es
    // una convención de Spring Data JPA que permite generar consultas
    // automáticamente basadas en el nombre del método. Esto significa que no es
    // necesario escribir consultas SQL explícitas para estas operaciones, ya que
    // Spring Data JPA las genera automáticamente en función del nombre del método y
    // de la estructura de la entidad. se complementa con el campo "nombre" de la
    // entidad Rol, que es el atributo que se utilizará para realizar la búsqueda o
    // verificación.

}
