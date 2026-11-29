package com.cursojava.juego;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Representa un registro de puntuación individual para el Top 5 de High Scores.
 * Implementa Serializable para permitir su persistencia en formato binario en disco.
 */
public class HighScoreRecord implements Serializable, Comparable<HighScoreRecord> {
    private static final long serialVersionUID = 1L;

    public String nombre;
    public int puntuacion;
    public String fecha;

    public HighScoreRecord() {
        this.nombre = "Piloto";
        this.puntuacion = 0;
        this.fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
    }

    public HighScoreRecord(String nombre, int puntuacion) {
        this.nombre = (nombre == null || nombre.trim().isEmpty()) ? "Anónimo" : nombre.trim();
        this.puntuacion = Math.max(0, puntuacion);
        this.fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
    }

    public HighScoreRecord(String nombre, int puntuacion, String fecha) {
        this.nombre = (nombre == null || nombre.trim().isEmpty()) ? "Anónimo" : nombre.trim();
        this.puntuacion = Math.max(0, puntuacion);
        this.fecha = (fecha == null || fecha.trim().isEmpty()) ? 
                new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()) : fecha;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    /**
     * Compara dos registros en orden descendente de puntuación para que {@link java.util.Collections#sort}
     * coloque siempre la marca más alta en el índice 0.
     */
    @Override
    public int compareTo(HighScoreRecord otro) {
        // Orden descendente por puntuación
        return Integer.compare(otro.puntuacion, this.puntuacion);
    }

    @Override
    public String toString() {
        return String.format("%-12s %8d pts  [%s]", nombre, puntuacion, fecha);
    }
}
