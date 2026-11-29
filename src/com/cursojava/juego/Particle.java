package com.cursojava.juego;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Representa una partícula visual generada durante explosiones e impactos.
 * Incluye física de dispersión, amortiguación (fricción) y desvanecimiento alpha.
 */
public class Particle {
    public double x, y, velX, velY;
    public int tiempoVida;
    public int vidaMax;
    public Color color;
    public double tamanio;

    public Particle(double x, double y, double velX, double velY, int vidaMax, Color color, double tamanio) {
        this.x = x;
        this.y = y;
        this.velX = velX;
        this.velY = velY;
        this.vidaMax = vidaMax;
        this.tiempoVida = vidaMax;
        this.color = color;
        this.tamanio = tamanio;
    }

    public Particle(double x, double y, double velX, double velY, int tiempoVida) {
        this(x, y, velX, velY, tiempoVida, Color.ORANGE, 3.5);
    }

    public void update() {
        x += velX;
        y += velY;

        // Fricción suave para desacelerar la partícula
        velX *= 0.96;
        velY *= 0.96;

        tiempoVida--;
    }

    public boolean estaMuerta() {
        return tiempoVida <= 0;
    }

    /**
     * Dibuja la partícula aplicando transparencia y reducción progresiva de tamaño según su vida restante.
     * Restaura el {@link java.awt.Composite} original al terminar para no alterar la opacidad de dibujos posteriores.
     */
    public void dibujar(Graphics2D g) {
        if (estaMuerta()) return;

        float alpha = Math.max(0.0f, Math.min(1.0f, (float) tiempoVida / vidaMax));
        java.awt.Composite original = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // Núcleo brillante
        g.setColor(color);
        int tam = (int) Math.max(1, tamanio * (0.5 + 0.5 * alpha));
        g.fillRect((int)(x - tam / 2.0), (int)(y - tam / 2.0), tam, tam);

        g.setComposite(original);
    }
}
