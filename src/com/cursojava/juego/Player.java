package com.cursojava.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Vector;

/**
 * Representa la nave controlada por el jugador.
 * Gestiona el movimiento fluido con inercia, la barra de salud, el escudo de energía,
 * los disparos básicos/triples y el inventario de bombas Nuke.
 */
public class Player {
    public double x, y;
    public int ancho, alto;
    public int salud = 100, saludMax = 100;
    public double velocidadBase = 5.0;
    public double velocidad = 5.0;

    // Controles de movimiento (volatile para visibilidad inmediata entre EDT y GameLoopThread)
    public volatile boolean moviendoArriba, moviendoAbajo, moviendoIzquierda, moviendoDerecha;

    // Atributos de combate y Power-Ups
    public boolean escudoActivo = false;
    public int tiempoEscudo = 0;
    public boolean disparoTriple = false;
    public int tiempoDisparoTriple = 0;
    public boolean velocidadAumentada = false;
    public int tiempoVelocidad = 0;
    public int cantidadNukes = 1; // Comienza con 1 Nuke de cortesía

    // Control de cadencia de fuego e invulnerabilidad
    public int cooldownDisparo = 10;
    public int tiempoParaDisparar = 0;
    public int tiempoInvulnerable = 0;
    private double pulsoEscudo = 0.0;
    private int animacionPropulsor = 0;

    public Player(double x, double y) {
        this.x = x;
        this.y = y;
        this.ancho = 38;
        this.alto = 38;
        this.velocidad = velocidadBase;
    }

    /**
     * Actualiza temporizadores de power-ups, enfriamientos y posición de la nave.
     * El límite superior {@code y > 45} reserva espacio para la barra superior del HUD (42 px).
     *
     * @param limiteAncho ancho útil del lienzo en píxeles.
     * @param limiteAlto  alto útil del lienzo en píxeles.
     */
    public void update(int limiteAncho, int limiteAlto) {
        animacionPropulsor++;
        pulsoEscudo += 0.08;

        // Actualización de Power-Up: Aumento de Velocidad
        if (tiempoVelocidad > 0) {
            tiempoVelocidad--;
            velocidad = velocidadBase * 1.5;
            velocidadAumentada = true;
        } else {
            velocidad = velocidadBase;
            velocidadAumentada = false;
        }

        // Actualización de Power-Up: Escudo
        if (tiempoEscudo > 0) {
            tiempoEscudo--;
            escudoActivo = true;
        } else {
            escudoActivo = false;
        }

        // Actualización de Power-Up: Disparo Triple
        if (tiempoDisparoTriple > 0) {
            tiempoDisparoTriple--;
            disparoTriple = true;
        } else {
            disparoTriple = false;
        }

        // Enfriamiento de disparo e invulnerabilidad
        if (tiempoParaDisparar > 0) tiempoParaDisparar--;
        if (tiempoInvulnerable > 0) tiempoInvulnerable--;

        // Movimiento normalizado en diagonal y acotado estrictamente dentro del área jugable
        double dx = 0;
        double dy = 0;
        if (moviendoArriba) dy -= 1;
        if (moviendoAbajo) dy += 1;
        if (moviendoIzquierda) dx -= 1;
        if (moviendoDerecha) dx += 1;

        if (dx != 0 || dy != 0) {
            double norma = Math.hypot(dx, dy);
            x += (dx / norma) * velocidad;
            y += (dy / norma) * velocidad;
        }

        x = Math.max(12, Math.min(limiteAncho - ancho - 12, x));
        y = Math.max(45, Math.min(limiteAlto - alto - 15, y));
    }

    /** Limpia todas las banderas de dirección para evitar teclas atascadas al pausar o cambiar de pantalla. */
    public void detenerMovimiento() {
        moviendoArriba = false;
        moviendoAbajo = false;
        moviendoIzquierda = false;
        moviendoDerecha = false;
    }

    /**
     * Instancia proyectiles láser en la lista compartida respetando la cadencia de disparo.
     * @return true si se disparó efectivamente una o varias balas.
     */
    public boolean disparar(Vector<Bullet> listaBalas) {
        if (tiempoParaDisparar > 0) return false;

        tiempoParaDisparar = cooldownDisparo;
        double centroX = x + ancho / 2.0;

        if (disparoTriple) {
            // Disparo en abanico de 3 proyectiles
            listaBalas.add(new Bullet(centroX - 2, y - 8, 0, -8.5, false));
            listaBalas.add(new Bullet(x + 2, y - 4, -2.5, -8.0, false));
            listaBalas.add(new Bullet(x + ancho - 6, y - 4, 2.5, -8.0, false));
        } else {
            // Disparo láser estándar frontal
            listaBalas.add(new Bullet(centroX - 2, y - 10, -8.5));
        }
        return true;
    }

    /**
     * Consume una super bomba Nuke si está disponible.
     * @return true si se activó la bomba.
     */
    public boolean usarNuke() {
        if (cantidadNukes > 0) {
            cantidadNukes--;
            return true;
        }
        return false;
    }

    /**
     * Aplica daño a la nave respetando la invulnerabilidad temporal y el escudo activo.
     * Si el escudo está activo, absorbe el golpe restando 120 ticks (2 s) de duración
     * y concede 15 ticks de invulnerabilidad; en caso contrario descuenta salud y concede 35 ticks.
     *
     * @param danio puntos de daño del impacto.
     */
    public void recibirDanio(int danio) {
        if (tiempoInvulnerable > 0) return;

        if (escudoActivo) {
            // El escudo absorbe el impacto y se desgasta
            tiempoEscudo = Math.max(0, tiempoEscudo - 120);
            tiempoInvulnerable = 15;
            return;
        }

        salud -= danio;
        if (salud < 0) salud = 0;
        tiempoInvulnerable = 35; // Invulnerabilidad temporal tras recibir daño
    }

    public void curar(int cantidad) {
        salud = Math.min(saludMax, salud + cantidad);
    }

    /** Activa o renueva el escudo conservando el mayor tiempo restante para no acortar un escudo vigente. */
    public void activarEscudo(int duracion) {
        this.tiempoEscudo = Math.max(this.tiempoEscudo, duracion);
        this.escudoActivo = true;
    }

    /** Activa o renueva el disparo triple conservando la mayor duración pendiente. */
    public void activarDisparoTriple(int duracion) {
        this.tiempoDisparoTriple = Math.max(this.tiempoDisparoTriple, duracion);
        this.disparoTriple = true;
    }

    /** Activa o renueva el multiplicador de velocidad (1.5x) conservando la mayor duración pendiente. */
    public void activarVelocidad(int duracion) {
        this.tiempoVelocidad = Math.max(this.tiempoVelocidad, duracion);
        this.velocidadAumentada = true;
    }

    public void agregarNuke() {
        this.cantidadNukes++;
    }

    public void dibujar(Graphics2D g) {
        // Efecto de parpadeo si es invulnerable (daño recibido)
        if (tiempoInvulnerable > 0 && (tiempoInvulnerable / 4) % 2 == 0) {
            return;
        }

        // 1. Escudo protector de energía cibernética con doble anillo
        if (escudoActivo) {
            int radioExtra = (int)(Math.sin(pulsoEscudo) * 3);
            g.setColor(new Color(0, 160, 255, 60));
            g.fillOval((int)x - 10 - radioExtra, (int)y - 10 - radioExtra, 
                    ancho + 20 + radioExtra * 2, alto + 20 + radioExtra * 2);

            g.setColor(new Color(0, 240, 255, 180));
            g.drawOval((int)x - 10 - radioExtra, (int)y - 10 - radioExtra, 
                    ancho + 20 + radioExtra * 2, alto + 20 + radioExtra * 2);

            g.setColor(Color.WHITE);
            g.drawOval((int)x - 6, (int)y - 6, ancho + 12, alto + 12);
        }

        // 2. Propulsores con llamas reactivas
        int llamaAlto = 6 + (animacionPropulsor % 5);
        Color colorFuego = velocidadAumentada ? new Color(180, 50, 255) : Color.ORANGE;
        g.setColor(colorFuego);
        g.fillRect((int)x + 7, (int)y + alto, 7, llamaAlto);
        g.fillRect((int)x + ancho - 14, (int)y + alto, 7, llamaAlto);
        g.setColor(Color.YELLOW);
        g.fillRect((int)x + 9, (int)y + alto, 3, Math.max(2, llamaAlto - 2));
        g.fillRect((int)x + ancho - 12, (int)y + alto, 3, Math.max(2, llamaAlto - 2));

        // 3. Chasis de la nave (Fuselaje cian neón y alas aerodinámicas)
        int cx = (int)x + ancho / 2;
        int[] puntosX = {cx, (int)x, (int)x + 6, cx, (int)x + ancho - 6, (int)x + ancho};
        int[] puntosY = {(int)y, (int)y + alto, (int)y + alto - 6, (int)y + 8, (int)y + alto - 6, (int)y + alto};

        // Relleno de aleación azul tecnológico
        g.setColor(new Color(15, 30, 50));
        g.fillPolygon(puntosX, puntosY, 6);

        // Borde neón cian
        Color colorBorde = velocidadAumentada ? new Color(180, 80, 255) : new Color(0, 230, 255);
        g.setColor(colorBorde);
        g.drawPolygon(puntosX, puntosY, 6);

        // Cabina de piloto (visera de plasma)
        g.setColor(Color.WHITE);
        g.fillRoundRect(cx - 3, (int)y + 10, 6, 12, 3, 3);

        // Cañones en las puntas de las alas
        g.setColor(disparoTriple ? Color.YELLOW : Color.CYAN);
        g.fillRect((int)x + 1, (int)y + alto - 12, 3, 8);
        g.fillRect((int)x + ancho - 4, (int)y + alto - 12, 3, 8);
    }

    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, ancho, alto);
    }
}
