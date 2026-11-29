package com.cursojava.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Representa proyectiles disparados tanto por la nave del jugador
 * como por las naves enemigas y el jefe final.
 */
public class Bullet {
    public double x, y;
    public double velX, velY;
    public int ancho = 6;
    public int alto = 14;
    public boolean esDeEnemigo = false;
    public int danio = 20;
    public Color colorPersonalizado = null;

    // Constructor para disparos rectos estándar
    public Bullet(double x, double y, double velY) {
        this.x = x;
        this.y = y;
        this.velX = 0;
        this.velY = velY;
        this.esDeEnemigo = (velY > 0);
        this.danio = esDeEnemigo ? 15 : 25;
        ajustarDimensiones();
    }

    // Constructor para disparos con ángulo (Disparo Triple o patrones de jefe)
    public Bullet(double x, double y, double velX, double velY, boolean esDeEnemigo) {
        this.x = x;
        this.y = y;
        this.velX = velX;
        this.velY = velY;
        this.esDeEnemigo = esDeEnemigo;
        this.danio = esDeEnemigo ? 15 : 25;
        ajustarDimensiones();
    }

    // Constructor extendido con daño y color específico
    public Bullet(double x, double y, double velX, double velY, boolean esDeEnemigo, int danio, Color color) {
        this.x = x;
        this.y = y;
        this.velX = velX;
        this.velY = velY;
        this.esDeEnemigo = esDeEnemigo;
        this.danio = danio;
        this.colorPersonalizado = color;
        ajustarDimensiones();
    }

    /**
     * Ajusta la caja de colisión según el bando: proyectiles enemigos redondos (8x8)
     * frente a disparos láser verticales del jugador (6x14).
     */
    private void ajustarDimensiones() {
        if (esDeEnemigo) {
            ancho = 8;
            alto = 8;
        } else {
            ancho = 6;
            alto = 14;
        }
    }

    public void update() {
        x += velX;
        y += velY;
    }

    public boolean estaFueraDePantalla(int limiteAncho, int limiteAlto) {
        return (x < -20 || x > limiteAncho + 20 || y < -30 || y > limiteAlto + 30);
    }

    public void dibujar(Graphics2D g) {
        if (!esDeEnemigo) {
            // Bala del jugador: láser verde/cian neón con núcleo blanco brillante
            g.setColor(new Color(0, 255, 200, 160));
            g.fillRect((int)x - 1, (int)y - 1, ancho + 2, alto + 2);

            g.setColor(new Color(50, 255, 120));
            g.fillRect((int)x, (int)y, ancho, alto);

            g.setColor(Color.WHITE);
            g.fillRect((int)x + 1, (int)y + 2, Math.max(1, ancho - 2), Math.max(1, alto - 4));
        } else {
            // Bala enemiga o del Jefe
            Color colorBala = (colorPersonalizado != null) ? colorPersonalizado : new Color(255, 50, 50);

            // Resplandor exterior
            g.setColor(new Color(colorBala.getRed(), colorBala.getGreen(), colorBala.getBlue(), 120));
            g.fillOval((int)x - 2, (int)y - 2, ancho + 4, alto + 4);

            // Núcleo
            g.setColor(colorBala);
            g.fillOval((int)x, (int)y, ancho, alto);

            g.setColor(Color.WHITE);
            g.fillOval((int)x + 2, (int)y + 2, Math.max(2, ancho - 4), Math.max(2, alto - 4));
        }
    }

    public Rectangle getBounds() { 
        return new Rectangle((int)x, (int)y, ancho, alto); 
    }
}
