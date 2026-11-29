package com.cursojava.juego;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Entidad visual para mostrar textos flotantes dinámicos que ascienden
 * y se desvanecen (puntos, combos, daño y alertas de power-up).
 */
public class FloatingText {
    public double x, y;
    public double velY;
    public String texto;
    public Color color;
    public int tiempoVida;
    public int vidaMax;
    public Font fuente;

    public FloatingText(double x, double y, String texto, Color color, int vidaMax, int tamanioFuente) {
        this.x = x;
        this.y = y;
        this.texto = texto;
        this.color = color;
        this.vidaMax = vidaMax;
        this.tiempoVida = vidaMax;
        this.velY = -1.2;
        this.fuente = new Font("Consolas", Font.BOLD, tamanioFuente);
    }

    public void update() {
        y += velY;
        tiempoVida--;
    }

    public boolean estaMuerto() {
        return tiempoVida <= 0;
    }

    /**
     * Renderiza el texto con sombra desplazada 1 px y desvanecimiento proporcional a {@code tiempoVida}.
     * Restaura el {@link java.awt.Composite} previo para no propagar la transparencia al HUD u otras entidades.
     */
    public void dibujar(Graphics2D g) {
        if (estaMuerto()) return;

        float alpha = Math.max(0.0f, Math.min(1.0f, (float) tiempoVida / vidaMax));
        java.awt.Composite compositeOriginal = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        g.setFont(fuente);
        // Sombra de contraste
        g.setColor(new Color(0, 0, 0, (int)(alpha * 200)));
        g.drawString(texto, (int)x + 1, (int)y + 1);

        // Texto principal
        g.setColor(color);
        g.drawString(texto, (int)x, (int)y);

        g.setComposite(compositeOriginal);
    }
}
