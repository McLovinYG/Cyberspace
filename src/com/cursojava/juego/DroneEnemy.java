package com.cursojava.juego;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Drón cazador de intercepción rápida. Utiliza un algoritmo de seguimiento
 * vectorial para calcular la distancia y aproximarse constantemente hacia la nave del jugador.
 */
public class DroneEnemy extends Enemy {
    private double anguloRotacion = 0;

    public DroneEnemy(double x, double y) {
        super(x, y, 30, 30, 2.5, 20, 50);
    }

    /**
     * Persigue el centro de la nave del jugador usando el vector normalizado hacia su posición.
     * Impone un descenso mínimo de {@code 0.6 px/tick} para evitar que el dron quede estancado
     * si el jugador asciende por encima de él.
     */
    @Override
    public void mover(Player jugador) {
        if (jugador != null && jugador.salud > 0) {
            double objetivoX = jugador.x + jugador.ancho / 2.0;
            double objetivoY = jugador.y + jugador.alto / 2.0;

            double dx = objetivoX - (x + ancho / 2.0);
            double dy = objetivoY - (y + alto / 2.0);
            double distancia = Math.hypot(dx, dy);

            if (distancia > 2) {
                x += (dx / distancia) * velocidad;
                // Además de perseguir, desciende suavemente si el jugador está lejos
                y += Math.max(0.6, (dy / distancia) * velocidad);
            } else {
                y += velocidad;
            }

            anguloRotacion = Math.atan2(dy, dx) - Math.PI / 2;
        } else {
            y += velocidad;
        }
    }

    /**
     * Dibuja el dron rotado hacia su vector de persecución.
     * Usa una copia local de {@link Graphics2D} para que la rotación no afecte al resto de entidades ni a la barra de salud.
     */
    @Override
    public void dibujar(Graphics2D g) {
        Graphics2D g2d = (Graphics2D) g.create();

        // Rotación orientada hacia la dirección de ataque
        g2d.rotate(anguloRotacion, x + ancho / 2.0, y + alto / 2.0);

        // Chasis del Drón (Forma de rombo cibernético agresivo)
        int cx = (int)(x + ancho / 2.0);
        int cy = (int)(y + alto / 2.0);

        int[] px = {cx, (int)x, cx, (int)x + ancho};
        int[] py = {(int)y + alto, cy, (int)y, cy};

        // Relleno oscuro tecnológico
        g2d.setColor(new Color(40, 15, 20));
        g2d.fillPolygon(px, py, 4);

        // Borde neón carmesí
        g2d.setColor(new Color(255, 40, 80));
        g2d.drawPolygon(px, py, 4);

        // Núcleo central hostil
        g2d.setColor(Color.RED);
        g2d.fillOval(cx - 4, cy - 4, 8, 8);
        g2d.setColor(Color.WHITE);
        g2d.fillOval(cx - 2, cy - 2, 4, 4);

        g2d.dispose();

        // Barra de salud si ha recibido daño
        dibujarBarraSalud(g, 6);
    }
}
