package com.cursojava.juego;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Collections;
import java.util.Vector;

/**
 * Gestor responsable de la serialización y deserialización binaria de la tabla
 * de mejores puntuaciones en el archivo 'highscores.dat'.
 * Implementa el manejo estricto de excepciones verificadas propias.
 */
public class GestorPersistencia {
    public static final String ARCHIVO_RECORDS = "highscores.dat";
    public static final int MAX_TOP_RECORDS = 5;

    /**
     * Carga la lista de mejores marcas desde el disco.
     * Si el archivo no existe, genera una tabla inicial con récords por defecto.
     * @return Vector con los registros del Top 5 ordenados de mayor a menor.
     * @throws PersistenciaException Si ocurre un error de lectura o corrupción de datos.
     */
    @SuppressWarnings("unchecked")
    public static Vector<HighScoreRecord> cargarRecords() throws PersistenciaException {
        File archivo = new File(ARCHIVO_RECORDS);
        if (!archivo.exists()) {
            Vector<HighScoreRecord> recordsPorDefecto = generarRecordsPorDefecto();
            guardarRecords(recordsPorDefecto);
            return recordsPorDefecto;
        }

        try (FileInputStream fis = new FileInputStream(archivo);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            
            Object obj = ois.readObject();
            if (obj instanceof Vector<?>) {
                Vector<HighScoreRecord> cargados = (Vector<HighScoreRecord>) obj;
                Collections.sort(cargados);
                // Limitar al Top 5
                while (cargados.size() > MAX_TOP_RECORDS) {
                    cargados.remove(cargados.size() - 1);
                }
                return cargados;
            } else {
                throw new PersistenciaException("El contenido de " + ARCHIVO_RECORDS + " no tiene el formato esperado.");
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("Error crítico al leer los récords de " + ARCHIVO_RECORDS, e);
        }
    }

    /**
     * Guarda la lista de marcas en formato binario en disco mediante ObjectOutputStream.
     * @param records Lista de puntuaciones a persistir.
     * @throws PersistenciaException Si ocurre un fallo en los flujos de I/O.
     */
    public static void guardarRecords(Vector<HighScoreRecord> records) throws PersistenciaException {
        if (records == null) {
            throw new PersistenciaException("No se puede persistir una lista nula de récords.");
        }

        try (FileOutputStream fos = new FileOutputStream(ARCHIVO_RECORDS);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            
            oos.writeObject(records);
            oos.flush();
        } catch (IOException e) {
            throw new PersistenciaException("Fallo al escribir en el archivo binario " + ARCHIVO_RECORDS, e);
        }
    }

    /**
     * Valida la puntuación del jugador y la inserta en el Top 5 si califica.
     * @throws PuntuacionInvalidaException Si la puntuación es negativa o excede los límites lógicos del juego.
     * @throws PersistenciaException Si falla el guardado en disco.
     */
    public static boolean registrarPuntuacion(Vector<HighScoreRecord> records, String nombre, int puntuacion) 
            throws PuntuacionInvalidaException, PersistenciaException {
        
        // Validación de límites de puntuación requerida por el enunciado
        if (puntuacion < 0) {
            throw new PuntuacionInvalidaException("Puntuación negativa detectada (" + puntuacion + "). Valor inválido.");
        }
        if (puntuacion > 9999999) {
            throw new PuntuacionInvalidaException("Puntuación anómala supera el límite máximo permitido (" + puntuacion + ").");
        }

        if (records == null) {
            records = new Vector<>();
        }

        HighScoreRecord nuevoRecord = new HighScoreRecord(nombre, puntuacion);
        records.add(nuevoRecord);
        Collections.sort(records);

        // Mantener solo el Top 5
        while (records.size() > MAX_TOP_RECORDS) {
            records.remove(records.size() - 1);
        }

        boolean calificadoEnTop = records.contains(nuevoRecord);
        guardarRecords(records);
        return calificadoEnTop;
    }

    /**
     * Crea una tabla inicial de 5 marcas de referencia cuando todavía no existe {@code highscores.dat}.
     */
    private static Vector<HighScoreRecord> generarRecordsPorDefecto() {
        Vector<HighScoreRecord> iniciales = new Vector<>();
        iniciales.add(new HighScoreRecord("CYBER_ACE", 6000));
        iniciales.add(new HighScoreRecord("NEO_PILOT", 4200));
        iniciales.add(new HighScoreRecord("ROGUE_99", 2800));
        iniciales.add(new HighScoreRecord("STAR_FOX", 1500));
        iniciales.add(new HighScoreRecord("RECRUIT", 800));
        Collections.sort(iniciales);
        return iniciales;
    }
}
