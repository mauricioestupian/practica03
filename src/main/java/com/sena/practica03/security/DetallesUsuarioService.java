package com.sena.practica03.security;

import java.time.LocalDateTime;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sena.practica03.models.auth.UsuarioAuth;
import com.sena.practica03.models.auth.UsuarioAuthRol;
import com.sena.practica03.respositoryes.UsuarioAuthRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DetallesUsuarioService implements UserDetailsService {

    // Inyeccion dependencias de UsuarioAuthRepository para consultas con la base de
    // datos
    private final UsuarioAuthRepository uar; // uar es el alias para envocar el repositorio

    @Override
    // librerias:
    // UserDetails -> org.springframework.security.core.userdetails.UserDetails
    // Este método:
    // Busca el usuario en BD Lo adapta a un objeto que Spring entiende
    // Devuelve un objeto UserDetails
    // Es nombre del metodo loadUserByUsername es obligatorio
    // porque: Es parte del contrato de Spring Security y
    // Spring lo llama internamente
    @Transactional(readOnly = true) // para que la transacción sea de solo lectura y no se realicen cambios en la
    // base de datos durante la consulta
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // 1. Consultar la cuenta, perfil y asignaciones de roles
        // uso de consulta JPQL en UsuarioAuthRepository personalizada con JOIN FETCH
        // para cargar el Usuario y los roles activos en una sola consulta, evitando
        // problemas de LazyInitializationException al autenticar.
        UsuarioAuth usuario = uar
                .findByUserWithRolesAndUsuario(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario no encontrado"));

        // 2. Obtener únicamente los roles activos
        String[] roles = usuario.getRoles()
                .stream()
                .filter(UsuarioAuthRol::isActivo)
                .map(asignacion -> asignacion.getRol().getNombre())
                .distinct()
                .toArray(String[]::new);

        // 3. Verificar si existe un bloqueo temporal vigente
        // validar estados de la cuenta, si el usuario tiene un bloqueo temporal
        // vigente, se considera que la cuenta está bloqueada y no se permite el acceso
        // hasta que el bloqueo expire.
        boolean cuentaBloqueada = usuario.getBloqueadoHasta() != null
                && usuario.getBloqueadoHasta()
                        .isAfter(LocalDateTime.now());

        // 4. Adaptar la entidad al modelo de Spring Security
        return User.builder()
                .username(usuario.getUser())
                .password(usuario.getPass())
                .authorities(roles)
                .disabled(!usuario.isHabilitado())
                .accountLocked(cuentaBloqueada)
                .accountExpired(false)
                .credentialsExpired(false)
                .build();
    }

}
/*
 * Método - Responsabilidad
 * stream() - Procesar la colección de asignaciones.
 * filter() - Seleccionar únicamente las asignaciones activas.
 * map() - Obtener el nombre de cada rol.
 * distinct() - Eliminar nombres duplicados.
 * toArray() - Convertir el resultado en un arreglo de cadenas.
 */

// diferenciar authorities() y roles()
// .authorities("ROLE_ADMIN")
// .roles("ADMIN")
// authorities() -> se utiliza para asignar permisos o privilegios específicos a
// un usuario. Estos permisos pueden ser cualquier cadena que represente una
// autoridad o privilegio, y no necesariamente tienen que estar relacionados con
// roles. Por ejemplo, podrías tener authorities como "READ_PRIVILEGES",
// "WRITE_PRIVILEGES", "DELETE_PRIVILEGES", etc.
// roles() -> se utiliza para asignar roles a un usuario. Los roles son un
// concepto más amplio que las authorities y suelen representar un conjunto de
// permisos o privilegios. Por convención, los roles suelen tener el prefijo
// "ROLE_" para diferenciarlos de las authorities. Por ejemplo, podrías tener
// roles como "ROLE_ADMIN", "ROLE_USER", "ROLE_MANAGER", etc. Cuando
// utilizas roles(), Spring Security internamente los convierte en authorities
// agregando el prefijo "ROLE_". Por ejemplo, si asignas .roles("ADMIN"),
// internamente se convertirá en .authorities("ROLE_ADMIN").

// accountExpired() -> indica si la cuenta del usuario ha expirado. Si se
// establece en true, significa que la cuenta ha expirado y el usuario no podrá
// autenticarse hasta que se renueve o reactive su cuenta. En este caso, se
// establece en false, lo que indica que la cuenta no ha expirado y el usuario
// puede autenticarse normalmente.
// credentialsExpired() -> indica si las credenciales del usuario (como la
// contraseña) han expirado. Si se establece en true, significa que las
// credenciales han expirado y el usuario no podrá autenticarse hasta que
// actualice sus credenciales. En este caso, se establece en false, lo que
// indica que las credenciales no han expirado y el usuario puede autenticarse
// normalmente.