package com.sena.practica03.exceptions;

import java.util.Map;

import lombok.Getter;

//public final class	Impide que otra clase herede de CustomExceptions.
public final class CustomExceptions {

    // Constructor privado para evitar instanciación desde otras clases
    private CustomExceptions() {
    }

    /*
     * public static class: - Define una clase anidada que puede utilizarse sin
     * crear
     * una instancia de la clase contenedora.
     * es decir que se puede acceder a la clase anidada directamente a través de la
     * clase contenedora.
     * extends RuntimeException: - Hereda las características de una excepción no
     * comprobada.
     * super(mensaje) Llama al constructor de la clase base RuntimeException con el
     * mensaje proporcionado. Esto permite que la excepción personalizada herede el
     * comportamiento de las excepciones estándar de Java
     */
    // Excepción para reglas de negocio
    public static class ReglaNegocioException
            extends RuntimeException {

        public ReglaNegocioException(String mensaje) {
            super(mensaje);
        }
    }

    // Excepción para solicitudes inválidas
    public static class SolicitudInvalidaException
            extends RuntimeException {

        public SolicitudInvalidaException(String mensaje) {
            super(mensaje);
        }
    }

    // Excepción para múltiples errores de validación
    @Getter
    public static class ValidacionMultipleException
            extends RuntimeException {

        private final Map<String, String> errores;

        public ValidacionMultipleException(
                Map<String, String> errores) {

            super("Se encontraron errores en los datos proporcionados");

            this.errores = Map.copyOf(errores);
        }
    }
}