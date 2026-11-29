package com.cursojava.juego;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Entidad dropeable al destruir naves enemigas. Otorga mejoras tácticas al jugador:
 * salud, escudo temporal, disparo triple, bombas Nuke y aumento de velocidad.
 */
public class PowerUp {
    public static final int TIPO_SALUD = 0;
    public static final int TIPO_ESCUDO = 1;
    public static final int TIPO_TRIPLE = 2;
    public static final int TIPO_NUKE = 3;
    public static final int TIPO_VELOCIDAD = 4;

    public double x, y;
    public int tipo; // 0: Salud, 1: Escudo, 2: Triple, 3: Nuke, 4: Velocidad
    public int ancho = 24;
    public int alto = 24;
    public double velY = 1.6;
    private double pulso = 0;

    public PowerUp(double x, double y, int tipo) {
        this.x = x;
        this.y = y;
        this.tipo = tipo;
    }

    public void update() {
        y += velY;
        pulso += 0.08;
    }

    public boolean estaFueraDePantalla(int limiteAlto) {
        return y > limiteAlto + 30;
    }

    /**
     * Aplica el efecto correspondiente al tipo del ítem sobre la nave del jugador.
     * Las duraciones temporales están expresadas en ticks asumiendo una tasa fija de 60 FPS.
     *
     * @param jugador nave que recogió el power-up.
     */
    public void aplicar(Player jugador) {
        if (jugador == null) return;
        switch (tipo) {
            case TIPO_SALUD:
                jugador.curar(25);
                break;
            case TIPO_ESCUDO:
                jugador.activarEscudo(600); // 10 segundos a 60 FPS
                break;
            case TIPO_TRIPLE:
                jugador.activarDisparoTriple(480); // 8 segundos a 60 FPS
                break;
            case TIPO_NUKE:
                jugador.agregarNuke();
                break;
            case TIPO_VELOCIDAD:
                jugador.activarVelocidad(480); // 8 segundos a 60 FPS
                break;
        }
    }

    public String getNombre() {
        switch (tipo) {
            case TIPO_SALUD: return "+25 HP";
            case TIPO_ESCUDO: return "ESCUDO ACTIVO!";
            case TIPO_TRIPLE: return "DISPARO TRIPLE!";
            case TIPO_NUKE: return "+1 SUPER NUKE [B]";
            case TIPO_VELOCIDAD: return "HIPERVELOCIDAD!";
            default: return "POWER UP!";
        }
    }

    public Color getColorPrimario() {
        switch (tipo) {
            case TIPO_SALUD: return new Color(50, 255, 100);
            case TIPO_ESCUDO: return new Color(0, 200, 255);
            case TIPO_TRIPLE: return new Color(255, 200, 0);
            case TIPO_NUKE: return new Color(255, 60, 60);
            case TIPO_VELOCIDAD: return new Color(180, 70, 255);
            default: return Color.WHITE;
        }
    }

    public void dibujar(Graphics2D g) {
        Color c = getColorPrimario();
        int radioPulso = (int)(Math.sin(pulso) * 3);

        // Halo exterior pulsante
        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 90));
        g.fillRoundRect((int)x - radioPulso, (int)y - radioPulso, 
                ancho + radioPulso * 2, alto + radioPulso * 2, 8, 8);

        // Caja principal
        g.setColor(new Color(20, 20, 35));
        g.fillRoundRect((int)x, (int)y, ancho, alto, 6, 6);

        // Borde neón
        g.setColor(c);
        g.drawRoundRect((int)x, (int)y, ancho, alto, 6, 6);

        // Icono / Símbolo interior
        g.setFont(new Font("Consolas", Font.BOLD, 12));
        g.setColor(Color.WHITE);
        String simbolo;
        switch (tipo) {
            case TIPO_SALUD: simbolo = "+"; break;
            case TIPO_ESCUDO: simbolo = "S"; break;
            case TIPO_TRIPLE: simbolo = "3"; break;
            case TIPO_NUKE: simbolo = "N"; break;
            case TIPO_VELOCIDAD: simbolo = "V"; break;
            default: simbolo = "?"; break;
        }
        g.drawString(simbolo, (int)x + 8, (int)y + 17);
    }

    public Rectangle getBounds() { 
        return new Rectangle((int)x, (int)y, ancho, alto); 
    }
}
