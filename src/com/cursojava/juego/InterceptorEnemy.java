package com.cursojava.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Vector;

/**
 * Nave enemiga táctica de combate a distancia. Mantiene un patrón de patrullaje
 * lateral oscilatorio en la parte superior de la pantalla y dispara ráfagas de plasma periódicas.
 */
public class InterceptorEnemy extends Enemy {
    private double direccionX = 1.0;
    private int cooldownDisparo = 75;
    private double temporizadorDisparo;

    /**
     * Crea un interceptor con dirección lateral y retardo inicial de disparo aleatorios
     * para evitar que varias unidades generadas seguidas disparen al unísono.
     */
    public InterceptorEnemy(double x, double y) {
        super(x, y, 40, 40, 1.8, 40, 100);
        this.temporizadorDisparo = 40 + Math.random() * 50;
        this.direccionX = (Math.random() > 0.5) ? 1.0 : -1.0;
    }

    @Override
    protected void onDificultadAplicada() {
        this.cooldownDisparo = Math.max(30, (int) Math.round(75 * multCadencia));
        this.temporizadorDisparo = Math.min(this.temporizadorDisparo, this.cooldownDisparo);
    }

    @Override
    public void mover(Player jugador) {
        // Desciende hasta zona de combate (y ~ 60 - 200) y luego patrulla horizontalmente
        if (y < 90) {
            y += velocidad;
        } else {
            y += 0.25; // Avance lento y constante hacia abajo
        }

        x += direccionX * velocidad;

        // Rebote en los bordes de la pantalla
        if (x <= 15) {
            x = 15;
            direccionX = 1.0;
        } else if (x >= CyberSpace2DGame.ANCHO - ancho - 15) {
            x = CyberSpace2DGame.ANCHO - ancho - 15;
            direccionX = -1.0;
        }
    }

    @Override
    public void disparar(Vector<Bullet> listaBalasEnemigas, Player jugador) {
        temporizadorDisparo--;
        if (temporizadorDisparo <= 0) {
            temporizadorDisparo = cooldownDisparo;

            // Disparo doble desde los dos cañones en las alas
            double balaY = y + alto;
            double balaX1 = x + 8;
            double balaX2 = x + ancho - 8;

            if (jugador != null && jugador.salud > 0) {
                // Cálculo de trayectoria semi-dirigida hacia la nave del jugador
                double dx = (jugador.x + jugador.ancho / 2.0) - (x + ancho / 2.0);
                double dy = (jugador.y + jugador.alto / 2.0) - (y + alto);
                double dist = Math.hypot(dx, dy);

                double velBala = 4.2 * multVelocidad;
                int danioBala = Math.max(1, (int) Math.round(12 * multDanio));
                double vx = (dist > 0) ? (dx / dist) * velBala : 0;
                double vy = (dist > 0) ? (dy / dist) * velBala : velBala;

                listaBalasEnemigas.add(new Bullet(balaX1, balaY, vx, vy, true, danioBala, new Color(255, 80, 200)));
                listaBalasEnemigas.add(new Bullet(balaX2, balaY, vx, vy, true, danioBala, new Color(255, 80, 200)));
            } else {
                // Disparo directo hacia abajo
                double velRecta = 4.0 * multVelocidad;
                int danioBala = Math.max(1, (int) Math.round(12 * multDanio));
                listaBalasEnemigas.add(new Bullet(balaX1, balaY, 0, velRecta, true, danioBala, new Color(255, 80, 200)));
                listaBalasEnemigas.add(new Bullet(balaX2, balaY, 0, velRecta, true, danioBala, new Color(255, 80, 200)));
            }
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        // Cuerpo principal (Estilo interceptor alienígena violeta / púrpura neón)
        int cx = (int)(x + ancho / 2.0);

        int[] cuerpoX = {cx, (int)x, cx - 4, cx, cx + 4, (int)x + ancho};
        int[] cuerpoY = {(int)y + alto, (int)y + 8, (int)y, (int)y + 6, (int)y, (int)y + 8};

        g.setColor(new Color(35, 10, 45));
        g.fillPolygon(cuerpoX, cuerpoY, 6);

        g.setColor(new Color(200, 60, 255));
        g.drawPolygon(cuerpoX, cuerpoY, 6);

        // Cañones en las alas
        g.setColor(new Color(255, 100, 220));
        g.fillRect((int)x + 6, (int)y + alto - 6, 4, 8);
        g.fillRect((int)x + ancho - 10, (int)y + alto - 6, 4, 8);

        // Cabina cibernética
        g.setColor(Color.CYAN);
        g.fillOval(cx - 3, (int)y + 12, 6, 10);

        // Barra de salud superior
        dibujarBarraSalud(g, 7);
    }
}
