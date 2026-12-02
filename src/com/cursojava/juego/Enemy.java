package com.cursojava.juego;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Vector;

/**
 * Superclase abstracta que define el contrato, atributos compartidos y comportamiento
 * común para todas las naves hostiles y jefes de CyberSpace2D.
 */
public abstract class Enemy {
    protected double x, y;
    protected int ancho, alto;
    protected double velocidad;
    protected int salud, saludMax;
    protected int puntosOtorgados;
    protected double multVelocidad = 1.0;
    protected double multDanio = 1.0;
    protected double multCadencia = 1.0;

    public Enemy(double x, double y, int ancho, int alto, double vel, int salud, int puntos) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.velocidad = vel;
        this.salud = salud;
        this.saludMax = salud;
        this.puntosOtorgados = puntos;
    }

    /**
     * Escala los atributos base del enemigo según la dificultad seleccionada en el menú.
     * Las subclases pueden sobrescribir {@link #onDificultadAplicada()} para ajustar sus cadencias o fases.
     */
    public void aplicarDificultad(double multSalud, double multVelocidad, double multDanio,
                                  double multCadencia, double multPuntos) {
        this.multVelocidad = multVelocidad;
        this.multDanio = multDanio;
        this.multCadencia = multCadencia;
        this.saludMax = Math.max(1, (int) Math.round(this.saludMax * multSalud));
        this.salud = this.saludMax;
        this.velocidad = this.velocidad * multVelocidad;
        this.puntosOtorgados = Math.max(1, (int) Math.round(this.puntosOtorgados * multPuntos));
        onDificultadAplicada();
    }

    /** Gancho opcional para que subclases ajusten temporizadores internos tras escalar dificultad. */
    protected void onDificultadAplicada() {
        // Sin ajustes adicionales por defecto
    }

    /**
     * Actualiza la posición y comportamiento de inteligencia artificial de la nave.
     * @param jugador Referencia al jugador para calcular persecución o evasión.
     */
    public abstract void mover(Player jugador);

    /**
     * Dibuja los gráficos vectoriales neón de la nave enemiga en pantalla.
     * @param g Contexto gráfico 2D.
     */
    public abstract void dibujar(Graphics2D g);

    /**
     * Permite a los enemigos con capacidad de fuego añadir proyectiles a la lista global.
     * Implementación por defecto vacía para enemigos sin armas a distancia.
     */
    public void disparar(Vector<Bullet> listaBalasEnemigas, Player jugador) {
        // Por defecto no dispara proyectiles
    }

    public void recibirDanio(int danio) {
        salud -= danio;
        if (salud < 0) salud = 0;
    }

    public boolean estaMuerto() {
        return salud <= 0;
    }

    /**
     * Comprueba si la nave salió de la zona activa para poder purgarla de {@code listaEnemigos}.
     * No comprueba el borde superior porque los enemigos se instancian con {@code y < 0} para entrar en pantalla.
     *
     * @param limiteAncho ancho del lienzo.
     * @param limiteAlto  alto del lienzo.
     * @return {@code true} si excede los márgenes inferior o laterales con holgura.
     */
    public boolean estaFueraDePantalla(int limiteAncho, int limiteAlto) {
        return y > limiteAlto + 50 || x < -100 || x > limiteAncho + 100;
    }

    /** Devuelve la caja envolvente AABB utilizada para la detección de colisiones. */
    public Rectangle getBounds() { 
        return new Rectangle((int)x, (int)y, ancho, alto); 
    }

    /**
     * Dibuja una pequeña barra de vida superior para enemigos que tienen más de un impacto.
     */
    protected void dibujarBarraSalud(Graphics2D g, int offsetY) {
        if (salud >= saludMax) return;
        int barraAncho = ancho;
        int barraAlto = 4;
        int actualAncho = (int) ((double) salud / saludMax * barraAncho);

        g.setColor(new Color(40, 40, 40, 180));
        g.fillRect((int)x, (int)y - offsetY, barraAncho, barraAlto);

        g.setColor(new Color(255, 50, 50));
        g.fillRect((int)x, (int)y - offsetY, actualAncho, barraAlto);

        g.setColor(Color.WHITE);
        g.drawRect((int)x, (int)y - offsetY, barraAncho, barraAlto);
    }

    // Getters y Setters
    public double getX() { return x; }
    public double getY() { return y; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
    public int getSalud() { return salud; }
    public int getSaludMax() { return saludMax; }
    public int getPuntosOtorgados() { return puntosOtorgados; }
}
