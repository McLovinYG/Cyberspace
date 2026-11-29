package com.cursojava.juego;

/**
 * Excepción verificada lanzada cuando ocurre un error crítico durante
 * la lectura, serialización o guardado del archivo binario de récords 'highscores.dat'.
 */
public class PersistenciaException extends Exception {
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
