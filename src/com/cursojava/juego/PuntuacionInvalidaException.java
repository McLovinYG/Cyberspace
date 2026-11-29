package com.cursojava.juego;

/**
 * Excepción verificada que se dispara ante situaciones anómalas en el cálculo,
 * registro o validación de límites de puntuación del jugador.
 */
public class PuntuacionInvalidaException extends Exception {
    private static final long serialVersionUID = 1L;

    public PuntuacionInvalidaException(String mensaje) {
        super(mensaje);
    }

    public PuntuacionInvalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
