package com.cursojava.juego;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.Vector;

/**
 * Jefe Final de la Oleada 10 ("Cyber Overlord").
 * Posee 3 fases de combate según su porcentaje de salud, múltiples patrones
 * de ataque balístico (apuntado, ráfaga circular omnidireccional y espiral bullet-hell)
 * y una barra de salud visual prominente.
 */
public class BossEnemy extends Enemy {
    private double direccionX = 1.0;
    private int faseActual = 1;
    private int tickAtaque = 0;
    private double anguloEspiral = 0.0;
    private double pulsoEscudo = 0.0;

    public BossEnemy(double x, double y) {
        super(x, y, 110, 90, 1.2, 1000, 5000);
    }

    public int getFase() {
        return faseActual;
    }

    /**
     * Actualiza la fase de combate según la salud restante (&gt;65% fase 1, &gt;30% fase 2, &lt;=30% fase 3)
     * y combina descenso inicial con patrullaje horizontal y oscilación vertical senoidal.
     */
    @Override
    public void mover(Player jugador) {
        tickAtaque++;
        pulsoEscudo += 0.05;

        // Actualización de fases según salud restante
        double porcentajeSalud = (double) salud / saludMax;
        if (porcentajeSalud > 0.65) {
            faseActual = 1;
            velocidad = 1.4;
        } else if (porcentajeSalud > 0.30) {
            faseActual = 2;
            velocidad = 2.0;
        } else {
            faseActual = 3; // Modo Frenesí / Overdrive
            velocidad = 2.6;
        }

        // Descenso inicial hasta colocarse en la posición superior
        if (y < 60) {
            y += 1.0;
        } else {
            // Movimiento lateral suave con oscilación vertical senoidal
            x += direccionX * velocidad;
            y = 60 + Math.sin(tickAtaque * 0.03) * (faseActual * 12);

            if (x <= 20) {
                x = 20;
                direccionX = 1.0;
            } else if (x >= 800 - ancho - 20) {
                x = 800 - ancho - 20;
                direccionX = -1.0;
            }
        }
    }

    @Override
    public void disparar(Vector<Bullet> listaBalasEnemigas, Player jugador) {
        double centroX = x + ancho / 2.0;
        double centroY = y + alto - 10;

        switch (faseActual) {
            case 1:
                // Fase 1: Ráfaga dirigida de 3 proyectiles cada 45 frames
                if (tickAtaque % 45 == 0) {
                    dispararHaciaJugador(listaBalasEnemigas, jugador, centroX, centroY, 3, 0.25, 
                            new Color(255, 100, 50));
                }
                break;

            case 2:
                // Fase 2: Ráfaga dirigida cada 35 ticks + Anillo circular de 10 balas cada 80 ticks
                if (tickAtaque % 35 == 0) {
                    dispararHaciaJugador(listaBalasEnemigas, jugador, centroX, centroY, 3, 0.3, 
                            new Color(255, 180, 0));
                }
                if (tickAtaque % 80 == 0) {
                    dispararAnilloCircular(listaBalasEnemigas, centroX, centroY, 10, 3.5, 
                            new Color(255, 60, 180));
                }
                break;

            case 3:
                // Fase 3 (Overdrive): Ráfaga circular cada 60 frames + Tormenta espiral continua
                if (tickAtaque % 6 == 0) {
                    anguloEspiral += 0.35;
                    double vx = Math.cos(anguloEspiral) * 4.0;
                    double vy = Math.sin(anguloEspiral) * 4.0;
                    listaBalasEnemigas.add(new Bullet(centroX, centroY, vx, vy, true, 16, 
                            new Color(255, 30, 30)));
                }
                if (tickAtaque % 60 == 0) {
                    dispararAnilloCircular(listaBalasEnemigas, centroX, centroY, 12, 4.0, 
                            new Color(255, 230, 0));
                }
                break;
        }
    }

    /**
     * Lanza un abanico simétrico de proyectiles centrado en el ángulo hacia el jugador.
     *
     * @param cantidad   número de balas en la ráfaga.
     * @param dispersion separación angular en radianes entre balas adyacentes.
     */
    private void dispararHaciaJugador(Vector<Bullet> listaBalas, Player jugador, double cx, double cy, 
                                      int cantidad, double dispersion, Color color) {
        double px = (jugador != null && jugador.salud > 0) ? (jugador.x + jugador.ancho / 2.0) : cx;
        double py = (jugador != null && jugador.salud > 0) ? (jugador.y + jugador.alto / 2.0) : (cy + 200);

        double baseAngulo = Math.atan2(py - cy, px - cx);
        double vel = 4.5;

        for (int i = 0; i < cantidad; i++) {
            double angulo = baseAngulo + (i - (cantidad - 1) / 2.0) * dispersion;
            double vx = Math.cos(angulo) * vel;
            double vy = Math.sin(angulo) * vel;
            listaBalas.add(new Bullet(cx, cy, vx, vy, true, 18, color));
        }
    }

    private void dispararAnilloCircular(Vector<Bullet> listaBalas, double cx, double cy, 
                                       int balas, double vel, Color color) {
        double paso = (2 * Math.PI) / balas;
        for (int i = 0; i < balas; i++) {
            double ang = i * paso;
            double vx = Math.cos(ang) * vel;
            double vy = Math.sin(ang) * vel;
            listaBalas.add(new Bullet(cx, cy, vx, vy, true, 14, color));
        }
    }

    @Override
    public void dibujar(Graphics2D g) {
        int cx = (int)(x + ancho / 2.0);
        int cy = (int)(y + alto / 2.0);

        Color colorAura = (faseActual == 1) ? new Color(0, 180, 255, 70) :
                          (faseActual == 2) ? new Color(255, 140, 0, 90) :
                                              new Color(255, 20, 20, 120);

        // Halo de energía del jefe
        int radioAura = (int)(Math.sin(pulsoEscudo) * 4);
        g.setColor(colorAura);
        g.fillRoundRect((int)x - 6 - radioAura, (int)y - 6 - radioAura, 
                ancho + 12 + radioAura * 2, alto + 12 + radioAura * 2, 20, 20);

        // Casco blindado de la nave nodriza
        int[] cascoX = {
            cx, (int)x + ancho - 10, (int)x + ancho, (int)x + ancho - 20, 
            cx + 25, cx, cx - 25, (int)x + 20, (int)x, (int)x + 10
        };
        int[] cascoY = {
            (int)y + alto, (int)y + alto - 20, (int)y + 35, (int)y + 10, 
            (int)y, (int)y + 8, (int)y, (int)y + 10, (int)y + 35, (int)y + alto - 20
        };

        // Relleno de aleación oscura
        g.setColor(new Color(20, 20, 30));
        g.fillPolygon(cascoX, cascoY, 10);

        // Borde neón según la fase
        Color colorBorde = (faseActual == 1) ? new Color(0, 230, 255) :
                           (faseActual == 2) ? new Color(255, 160, 20) :
                                               new Color(255, 40, 60);
        g.setColor(colorBorde);
        g.drawPolygon(cascoX, cascoY, 10);

        // Alas laterales con torretas
        g.setColor(new Color(80, 80, 100));
        g.fillRect((int)x + 8, (int)y + alto - 25, 8, 22);
        g.fillRect((int)x + ancho - 16, (int)y + alto - 25, 8, 22);
        g.setColor(colorBorde);
        g.drawRect((int)x + 8, (int)y + alto - 25, 8, 22);
        g.drawRect((int)x + ancho - 16, (int)y + alto - 25, 8, 22);

        // Núcleo cibernético central pulsante
        Color colorCore = (faseActual == 3) ? Color.RED : 
                          (faseActual == 2) ? Color.ORANGE : Color.CYAN;
        g.setColor(colorCore);
        g.fillOval(cx - 14, cy - 10, 28, 28);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 7, cy - 3, 14, 14);

        // Barra de Salud Gigante del Jefe (HUD en parte superior)
        dibujarBarraJefeHUD(g);
    }

    private void dibujarBarraJefeHUD(Graphics2D g) {
        int hudX = 150;
        int hudY = 48;
        int hudAncho = 500;
        int hudAlto = 14;

        // Fondo de la barra
        g.setColor(new Color(20, 20, 25, 220));
        g.fillRect(hudX - 2, hudY - 18, hudAncho + 4, hudAlto + 24);
        g.setColor(new Color(80, 80, 100));
        g.drawRect(hudX - 2, hudY - 18, hudAncho + 4, hudAlto + 24);

        // Título del Jefe
        g.setFont(new Font("Consolas", Font.BOLD, 12));
        Color colorTexto = (faseActual == 3) ? new Color(255, 80, 80) : Color.YELLOW;
        g.setColor(colorTexto);
        String titulo = "JEFE FINAL: CYBER OVERLORD [FASE " + faseActual + "/3] - " + salud + "/" + saludMax + " HP";
        g.drawString(titulo, hudX + 10, hudY - 4);

        // Barra de progreso
        double porcentaje = Math.max(0, (double) salud / saludMax);
        int rellenoAncho = (int)(porcentaje * hudAncho);

        Color colorBarra = (faseActual == 1) ? new Color(0, 200, 255) :
                           (faseActual == 2) ? new Color(255, 170, 0) :
                                               new Color(255, 30, 40);
        g.setColor(new Color(40, 20, 20));
        g.fillRect(hudX, hudY, hudAncho, hudAlto);

        g.setColor(colorBarra);
        g.fillRect(hudX, hudY, rellenoAncho, hudAlto);

        g.setColor(Color.WHITE);
        g.drawRect(hudX, hudY, hudAncho, hudAlto);
    }
}
