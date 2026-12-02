package com.cursojava.juego;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferStrategy;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;
import java.util.Vector;

/**
 * Clase Principal del Videojuego 'CyberSpace 2D: Rogue Engine'.
 * Controla el Canvas de dibujo, el Game Loop multitarea a 60 FPS estables con BufferStrategy,
 * la máquina de estados, el sistema de oleadas, las colisiones AABB y la persistencia de récords.
 */
public class CyberSpace2DGame extends Canvas implements Runnable {
    private static final long serialVersionUID = 1L;

    // PARÁMETROS DEL MOTOR GRÁFICO
    public static final int ANCHO = 800;
    public static final int ALTO = 600;
    public static final int FPS = 60;

    /** Estados posibles de la máquina de estados finitos que controla lógica y renderizado. */
    public enum GameState { MENU, PLAYING, PAUSED, GAME_OVER, VICTORY, HIGH_SCORES }
    private GameState estadoActual = GameState.MENU;

    /** Niveles de dificultad seleccionables desde el menú antes de iniciar la partida. */
    public enum Difficulty {
        NORMAL("NORMAL", 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, new Color(0, 230, 140)),
        DIFICIL("DIFÍCIL", 1.45, 1.25, 1.30, 1.20, 0.78, 1.35, new Color(255, 175, 0)),
        PESADILLA("PESADILLA", 2.0, 1.50, 1.60, 1.40, 0.60, 1.80, new Color(255, 45, 75));

        public final String etiqueta;
        public final double multSalud;
        public final double multVelocidad;
        public final double multDanio;
        public final double multCantidad;
        public final double multCadencia;
        public final double multPuntos;
        public final Color color;

        Difficulty(String etiqueta, double multSalud, double multVelocidad, double multDanio,
                   double multCantidad, double multCadencia, double multPuntos, Color color) {
            this.etiqueta = etiqueta;
            this.multSalud = multSalud;
            this.multVelocidad = multVelocidad;
            this.multDanio = multDanio;
            this.multCantidad = multCantidad;
            this.multCadencia = multCadencia;
            this.multPuntos = multPuntos;
            this.color = color;
        }
    }
    private volatile Difficulty dificultadActual = Difficulty.NORMAL;

    // VARIABLES DE CONTROL DE PARTIDA
    private int puntuacion = 0;
    private int oleadaActual = 1;
    private int oleadaMax = 10;
    private boolean jefeGenerado = false;

    // Sistema de Combos y Multiplicador
    private int contadorCombo = 0;
    private int multiplicadorCombo = 1;
    private int tiempoComboRestante = 0;
    private static final int TIEMPO_COMBO_MAX = 150; // 2.5 segundos

    // Control de Oleadas y Spawner
    private int enemigosRestantesOleada = 0;
    private int temporizadorSpawn = 0;
    private int intervaloSpawn = 60;
    private int temporizadorTransicionOleada = 0;
    private boolean enTransicionOleada = false;

    // COLECCIONES DINÁMICAS (LISTAS DE OBJETOS EN PANTALLA)
    private Player jugador;
    private Vector<Enemy> listaEnemigos = new Vector<>();
    private Vector<Bullet> listaBalasJugador = new Vector<>();
    private Vector<Bullet> listaBalasEnemigas = new Vector<>();
    private Vector<Particle> listaParticulas = new Vector<>();
    private Vector<PowerUp> listaPowerUps = new Vector<>();
    private Vector<HighScoreRecord> listaRecords = new Vector<>();
    private Vector<FloatingText> listaTextosFlotantes = new Vector<>();

    // Fondo estelar en paralaje
    private static class Star {
        double x, y, velocidad;
        int brillo, tam;
        Star(double x, double y, double vel, int brillo, int tam) {
            this.x = x; this.y = y; this.velocidad = vel; this.brillo = brillo; this.tam = tam;
        }
    }
    private Vector<Star> listaEstrellas = new Vector<>();

    // Efecto de sacudida de pantalla (Screen Shake) y Nuke Flash
    private int screenShake = 0;
    private int flashPantalla = 0;

    // Concurrencia e hilos: volatile garantiza visibilidad inmediata entre el EDT y GameLoopThread
    private Thread hiloMotor;
    private volatile boolean enEjecucion = false;

    // Banderas escritas desde KeyAdapter/MouseAdapter (EDT) y consumidas en update() (GameLoopThread)
    private volatile boolean disparandoEspacio = false;
    private volatile boolean solicitarNuke = false;

    private Random random = new Random();
    /** Evita abrir más de un diálogo de registro si Game Over o Victoria se disparan en el mismo tick. */
    private boolean recordYaGuardado = false;

    public CyberSpace2DGame() {
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setFocusable(true);

        // Inicializar estrellas para el fondo de ciberespacio
        inicializarEstrellas();

        // Cargar tabla de High Scores en disco con captura de excepciones propias
        cargarTablaRecords();

        // Manejo de eventos de teclado (WASD, Flechas, Espacio, B, P, ENTER, H, ESC)
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = e.getKeyCode();

                if (estadoActual == GameState.MENU) {
                    if (key == KeyEvent.VK_ENTER) {
                        iniciarNuevaPartida();
                    } else if (key == KeyEvent.VK_H) {
                        estadoActual = GameState.HIGH_SCORES;
                    } else if (key == KeyEvent.VK_1) {
                        dificultadActual = Difficulty.NORMAL;
                    } else if (key == KeyEvent.VK_2) {
                        dificultadActual = Difficulty.DIFICIL;
                    } else if (key == KeyEvent.VK_3) {
                        dificultadActual = Difficulty.PESADILLA;
                    } else if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
                        Difficulty[] vals = Difficulty.values();
                        dificultadActual = vals[(dificultadActual.ordinal() + vals.length - 1) % vals.length];
                    } else if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
                        Difficulty[] vals = Difficulty.values();
                        dificultadActual = vals[(dificultadActual.ordinal() + 1) % vals.length];
                    }
                } else if (estadoActual == GameState.PLAYING) {
                    if (jugador != null) {
                        if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) jugador.moviendoArriba = true;
                        if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) jugador.moviendoAbajo = true;
                        if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) jugador.moviendoIzquierda = true;
                        if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) jugador.moviendoDerecha = true;
                        if (key == KeyEvent.VK_SPACE) disparandoEspacio = true;
                        // Habilidad especial Nuke: se activa la bandera para ejecución segura en el hilo del motor
                        if (key == KeyEvent.VK_B) solicitarNuke = true;
                    }
                    if (key == KeyEvent.VK_P) {
                        limpiarControlesEntrada();
                        estadoActual = GameState.PAUSED;
                    }
                } else if (estadoActual == GameState.PAUSED) {
                    if (key == KeyEvent.VK_P) {
                        estadoActual = GameState.PLAYING;
                    } else if (key == KeyEvent.VK_ESCAPE) {
                        limpiarControlesEntrada();
                        estadoActual = GameState.MENU;
                    }
                } else if (estadoActual == GameState.GAME_OVER || estadoActual == GameState.VICTORY) {
                    if (key == KeyEvent.VK_ENTER) {
                        iniciarNuevaPartida();
                    } else if (key == KeyEvent.VK_ESCAPE || key == KeyEvent.VK_M) {
                        estadoActual = GameState.MENU;
                    } else if (key == KeyEvent.VK_H) {
                        estadoActual = GameState.HIGH_SCORES;
                    }
                } else if (estadoActual == GameState.HIGH_SCORES) {
                    if (key == KeyEvent.VK_ESCAPE || key == KeyEvent.VK_ENTER) {
                        estadoActual = GameState.MENU;
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int key = e.getKeyCode();
                if (jugador != null) {
                    if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) jugador.moviendoArriba = false;
                    if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) jugador.moviendoAbajo = false;
                    if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) jugador.moviendoIzquierda = false;
                    if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) jugador.moviendoDerecha = false;
                }
                if (key == KeyEvent.VK_SPACE) disparandoEspacio = false;
            }
        });

        // Soporte adicional de Ratón (Click para disparar o interactuar)
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (estadoActual == GameState.MENU) {
                    int mx = e.getX();
                    int my = e.getY();
                    // Detectar clic sobre los 3 botones del selector de dificultad en el menú
                    if (my >= ALTO / 2 + 12 && my <= ALTO / 2 + 44) {
                        int baseX = ANCHO / 2 - 190;
                        if (mx >= baseX && mx <= baseX + 120) {
                            dificultadActual = Difficulty.NORMAL;
                            return;
                        } else if (mx >= baseX + 130 && mx <= baseX + 250) {
                            dificultadActual = Difficulty.DIFICIL;
                            return;
                        } else if (mx >= baseX + 260 && mx <= baseX + 380) {
                            dificultadActual = Difficulty.PESADILLA;
                            return;
                        }
                    }
                    iniciarNuevaPartida();
                } else if (estadoActual == GameState.PLAYING && jugador != null) {
                    disparandoEspacio = true;
                } else if (estadoActual == GameState.GAME_OVER || estadoActual == GameState.VICTORY) {
                    iniciarNuevaPartida();
                } else if (estadoActual == GameState.HIGH_SCORES) {
                    estadoActual = GameState.MENU;
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                disparandoEspacio = false;
            }
        });
    }

    /** Reinicia banderas de teclado y disparo al pausar o finalizar partida para evitar entradas atascadas. */
    private void limpiarControlesEntrada() {
        disparandoEspacio = false;
        solicitarNuke = false;
        if (jugador != null) {
            jugador.detenerMovimiento();
        }
    }

    private void inicializarEstrellas() {
        listaEstrellas.clear();
        for (int i = 0; i < 90; i++) {
            double x = random.nextDouble() * ANCHO;
            double y = random.nextDouble() * ALTO;
            double vel = 0.5 + random.nextDouble() * 2.5;
            int brillo = 100 + random.nextInt(155);
            int tam = (vel > 2.0) ? 2 : 1;
            listaEstrellas.add(new Star(x, y, vel, brillo, tam));
        }
    }

    private void cargarTablaRecords() {
        try {
            listaRecords = GestorPersistencia.cargarRecords();
        } catch (PersistenciaException e) {
            System.err.println("Aviso al cargar récords: " + e.getMessage());
            listaRecords = new Vector<>();
        }
    }

    /**
     * Arranca el hilo dedicado del motor si no está ya activo.
     * Se sincroniza para impedir la creación accidental de dos bucles en paralelo.
     */
    public synchronized void start() {
        if (enEjecucion) return;
        enEjecucion = true;
        hiloMotor = new Thread(this, "GameLoopThread");
        hiloMotor.start();
    }

    /**
     * Detiene el bucle principal y espera hasta 500 ms a que finalice el hilo gráfico.
     */
    public synchronized void stop() {
        if (!enEjecucion) return;
        enEjecucion = false;
        try {
            if (hiloMotor != null) {
                hiloMotor.join(500);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Bucle principal a paso fijo de 60 ticks/s basado en {@link System#nanoTime()}.
     * Desacopla la velocidad lógica del hardware mediante el acumulador {@code delta}
     * y envuelve cada iteración en un bloque try-catch para que un fallo puntual no detenga el renderizado.
     */
    @Override
    public void run() {
        long tiempoAnterior = System.nanoTime();
        final double ns = 1000000000.0 / FPS;
        double delta = 0;

        while (enEjecucion) {
            try {
                long tiempoActual = System.nanoTime();
                delta += (tiempoActual - tiempoAnterior) / ns;
                tiempoAnterior = tiempoActual;
                // Evita saltos bruscos de simulación si el sistema operativo pausa el proceso temporalmente
                if (delta > 5.0) delta = 5.0;

                while (delta >= 1) {
                    update();
                    delta--;
                }
                render();

                // Pausa adaptativa de 1 ms para estabilidad a 60 FPS
                try {
                    Thread.sleep(1);
                } catch (InterruptedException ignored) {}
            } catch (Exception ex) {
                System.err.println("Protección de GameLoop: " + ex.getMessage());
            }
        }
        stop();
    }

    private void iniciarNuevaPartida() {
        puntuacion = 0;
        oleadaActual = 1;
        jefeGenerado = false;
        contadorCombo = 0;
        multiplicadorCombo = 1;
        tiempoComboRestante = 0;
        screenShake = 0;
        flashPantalla = 0;
        recordYaGuardado = false;
        solicitarNuke = false;
        disparandoEspacio = false;

        listaEnemigos.clear();
        listaBalasJugador.clear();
        listaBalasEnemigas.clear();
        listaParticulas.clear();
        listaPowerUps.clear();
        listaTextosFlotantes.clear();

        jugador = new Player(ANCHO / 2.0 - 19, ALTO - 90);
        prepararOleada(oleadaActual);
        estadoActual = GameState.PLAYING;
    }

    /**
     * Configura los contadores de aparición de la oleada indicada.
     * Las oleadas 1-9 escalan en cantidad y cadencia; la oleada 10 instancia directamente a {@link BossEnemy}.
     *
     * @param oleada número de oleada a iniciar (1 a {@code oleadaMax}).
     */
    private void prepararOleada(int oleada) {
        enTransicionOleada = false;
        jefeGenerado = false;

        if (oleada == oleadaMax) {
            // Oleada 10: ¡El Jefe Final!
            enemigosRestantesOleada = 0;
            BossEnemy boss = new BossEnemy(ANCHO / 2.0 - 55, -130);
            boss.aplicarDificultad(
                    dificultadActual.multSalud,
                    dificultadActual.multVelocidad,
                    dificultadActual.multDanio,
                    dificultadActual.multCadencia,
                    dificultadActual.multPuntos
            );
            listaEnemigos.add(boss);
            jefeGenerado = true;
            listaTextosFlotantes.add(new FloatingText(ANCHO / 2.0 - 180, ALTO / 2.0, 
                    "¡ALERTA MÁXIMA: JEFE [" + dificultadActual.etiqueta + "]!", Color.RED, 120, 20));
        } else {
            // Oleadas 1 a 9: cantidad e intervalo escalados según dificultad
            enemigosRestantesOleada = Math.max(1, (int) Math.round((6 + oleada * 3) * dificultadActual.multCantidad));
            int intervaloBase = Math.max(25, 65 - oleada * 4);
            intervaloSpawn = Math.max(16, (int) Math.round(intervaloBase * dificultadActual.multCadencia));
            temporizadorSpawn = 20;

            listaTextosFlotantes.add(new FloatingText(ANCHO / 2.0 - 90, ALTO / 2.0 - 40, 
                    "--- OLEADA " + oleada + " ---", Color.CYAN, 80, 22));
        }
    }

    /**
     * Lógica de actualización a 60 ticks por segundo.
     */
    private void update() {
        // 1. Actualizar estrellas en paralaje
        for (int i = 0; i < listaEstrellas.size(); i++) {
            Star s = listaEstrellas.get(i);
            s.y += s.velocidad;
            if (s.y > ALTO) {
                s.y = 0;
                s.x = random.nextDouble() * ANCHO;
            }
        }

        // Efectos temporales de pantalla
        if (screenShake > 0) screenShake--;
        if (flashPantalla > 0) flashPantalla--;

        if (estadoActual != GameState.PLAYING) {
            actualizarEfectosVisuales();
            return;
        }

        // 2. Nave del Jugador y procesamiento seguro de acciones
        if (jugador != null) {
            jugador.update(ANCHO, ALTO);

            // Disparo continuo
            if (disparandoEspacio) {
                jugador.disparar(listaBalasJugador);
            }

            // Habilidad Super Bomba Nuke procesada de forma segura en el hilo del juego
            if (solicitarNuke) {
                solicitarNuke = false;
                detonarSuperBombaNuke();
            }
        }

        // 3. Sistema de combos dinámicos
        if (tiempoComboRestante > 0) {
            tiempoComboRestante--;
            if (tiempoComboRestante <= 0) {
                contadorCombo = 0;
                multiplicadorCombo = 1;
            }
        }

        // 4. Generación progresiva de enemigos (Spawner)
        actualizarSpawner();

        // 5. Actualizar naves enemigas e inteligencia artificial
        for (int i = listaEnemigos.size() - 1; i >= 0; i--) {
            Enemy e = listaEnemigos.get(i);
            e.mover(jugador);
            e.disparar(listaBalasEnemigas, jugador);

            // Eliminar si sale por los márgenes de pantalla
            if (e.estaFueraDePantalla(ANCHO, ALTO)) {
                listaEnemigos.remove(i);
            }
        }

        // 6. Actualizar balas del jugador y prevenir fugas de memoria
        for (int i = listaBalasJugador.size() - 1; i >= 0; i--) {
            Bullet b = listaBalasJugador.get(i);
            b.update();
            if (b.estaFueraDePantalla(ANCHO, ALTO)) {
                listaBalasJugador.remove(i);
            }
        }

        // 7. Actualizar balas enemigas
        for (int i = listaBalasEnemigas.size() - 1; i >= 0; i--) {
            Bullet b = listaBalasEnemigas.get(i);
            b.update();
            if (b.estaFueraDePantalla(ANCHO, ALTO)) {
                listaBalasEnemigas.remove(i);
            }
        }

        // 8. Actualizar Power-ups
        for (int i = listaPowerUps.size() - 1; i >= 0; i--) {
            PowerUp p = listaPowerUps.get(i);
            p.update();
            if (p.estaFueraDePantalla(ALTO)) {
                listaPowerUps.remove(i);
            }
        }

        // 9. Detección de Colisiones AABB
        comprobarColisiones();

        // 10. Actualizar partículas y textos flotantes
        actualizarEfectosVisuales();

        // 11. Progreso de Oleadas y condición de victoria
        verificarProgresoJuego();
    }

    private void actualizarSpawner() {
        if (oleadaActual == oleadaMax) return; // En la oleada 10 manda el Jefe

        if (enemigosRestantesOleada > 0) {
            temporizadorSpawn--;
            if (temporizadorSpawn <= 0) {
                temporizadorSpawn = intervaloSpawn;
                enemigosRestantesOleada--;

                double spawnX = 40 + random.nextDouble() * (ANCHO - 100);
                double spawnY = -45;

                // Aparición progresiva de interceptores y drones (más interceptores en dificultades altas)
                double probInterceptor = Math.min(0.80, (0.25 + oleadaActual * 0.05) * dificultadActual.multCantidad);
                boolean generarInterceptor = (oleadaActual >= 2) && (random.nextDouble() < probInterceptor);

                Enemy nuevoEnemigo = generarInterceptor
                        ? new InterceptorEnemy(spawnX, spawnY)
                        : new DroneEnemy(spawnX, spawnY);
                nuevoEnemigo.aplicarDificultad(
                        dificultadActual.multSalud,
                        dificultadActual.multVelocidad,
                        dificultadActual.multDanio,
                        dificultadActual.multCadencia,
                        dificultadActual.multPuntos
                );
                listaEnemigos.add(nuevoEnemigo);
            }
        }
    }

    /**
     * Evalúa todas las colisiones AABB activas en el tick actual: balas del jugador contra enemigos,
     * balas enemigas contra jugador, embestidas directas y recogida de power-ups.
     * Los recorridos se hacen en orden inverso para poder eliminar elementos sin desplazar índices pendientes.
     */
    private void comprobarColisiones() {
        if (jugador == null) return;

        // A. Balas del Jugador vs Enemigos
        for (int i = listaBalasJugador.size() - 1; i >= 0; i--) {
            Bullet bala = listaBalasJugador.get(i);
            boolean balaImpacto = false;

            for (int j = listaEnemigos.size() - 1; j >= 0; j--) {
                Enemy enemigo = listaEnemigos.get(j);

                if (bala.getBounds().intersects(enemigo.getBounds())) {
                    enemigo.recibirDanio(bala.danio);
                    balaImpacto = true;

                    // Chispas de impacto
                    generarExplosion(bala.x, bala.y, new Color(100, 255, 200), 5);

                    if (enemigo.estaMuerto()) {
                        destruirEnemigo(enemigo);
                        listaEnemigos.remove(j);
                    }
                    break;
                }
            }

            if (balaImpacto) {
                listaBalasJugador.remove(i);
            }
        }

        // B. Balas Enemigas vs Jugador
        for (int i = listaBalasEnemigas.size() - 1; i >= 0; i--) {
            Bullet bala = listaBalasEnemigas.get(i);
            if (bala.getBounds().intersects(jugador.getBounds())) {
                jugador.recibirDanio(bala.danio);
                listaBalasEnemigas.remove(i);
                screenShake = 6;

                Color colParticula = jugador.escudoActivo ? Color.CYAN : Color.RED;
                generarExplosion(jugador.x + jugador.ancho / 2.0, jugador.y + jugador.alto / 2.0, colParticula, 10);
                listaTextosFlotantes.add(new FloatingText(jugador.x, jugador.y - 10, "-" + bala.danio + " HP", Color.RED, 40, 14));

                if (jugador.salud <= 0) {
                    activarGameOver();
                    return;
                }
            }
        }

        // C. Enemigos colisionando contra el Jugador (embestida)
        for (int i = listaEnemigos.size() - 1; i >= 0; i--) {
            Enemy enemigo = listaEnemigos.get(i);
            if (enemigo.getBounds().intersects(jugador.getBounds())) {
                int danioChoque = Math.max(1, (int) Math.round(30 * dificultadActual.multDanio));
                jugador.recibirDanio(danioChoque);
                enemigo.recibirDanio(50);
                screenShake = 12;

                generarExplosion((jugador.x + enemigo.x) / 2.0, (jugador.y + enemigo.y) / 2.0, Color.ORANGE, 15);

                if (enemigo.estaMuerto()) {
                    destruirEnemigo(enemigo);
                    listaEnemigos.remove(i);
                }

                if (jugador.salud <= 0) {
                    activarGameOver();
                    return;
                }
            }
        }

        // D. Power-Ups vs Jugador
        for (int i = listaPowerUps.size() - 1; i >= 0; i--) {
            PowerUp p = listaPowerUps.get(i);
            if (p.getBounds().intersects(jugador.getBounds())) {
                p.aplicar(jugador);
                listaTextosFlotantes.add(new FloatingText(jugador.x - 10, jugador.y - 15, 
                        p.getNombre(), p.getColorPrimario(), 50, 14));
                generarExplosion(p.x + p.ancho / 2.0, p.y + p.alto / 2.0, p.getColorPrimario(), 12);
                listaPowerUps.remove(i);
            }
        }
    }

    private void destruirEnemigo(Enemy enemigo) {
        // 1. Sistema de Combo Dinámico
        contadorCombo++;
        multiplicadorCombo = Math.min(5, 1 + (contadorCombo / 3));
        tiempoComboRestante = TIEMPO_COMBO_MAX;

        int puntosBase = enemigo.getPuntosOtorgados();
        int puntosGanados = puntosBase * multiplicadorCombo;
        puntuacion += puntosGanados;

        // Texto flotante de puntuación
        String txtPuntos = "+" + puntosGanados;
        if (multiplicadorCombo > 1) {
            txtPuntos += " [x" + multiplicadorCombo + "!]";
        }
        listaTextosFlotantes.add(new FloatingText(enemigo.x, enemigo.y, txtPuntos, 
                (multiplicadorCombo > 2) ? Color.YELLOW : Color.GREEN, 45, 14));

        // 2. Sistema de Explosiones de 18+ partículas (Hito 7)
        int cantParticulas = (enemigo instanceof BossEnemy) ? 60 : 18;
        Color colorExplosion = (enemigo instanceof BossEnemy) ? Color.MAGENTA :
                               (enemigo instanceof InterceptorEnemy) ? new Color(200, 60, 255) : Color.ORANGE;
        generarExplosion(enemigo.x + enemigo.ancho / 2.0, enemigo.y + enemigo.alto / 2.0, colorExplosion, cantParticulas);

        // Sacudida de cámara
        screenShake = (enemigo instanceof BossEnemy) ? 20 : 4;

        // 3. Drop aleatorio de Power-Ups (28% probabilidad)
        if (random.nextDouble() < 0.28 || enemigo instanceof BossEnemy) {
            int tipoDrop = random.nextInt(5); // 0: Salud, 1: Escudo, 2: Triple, 3: Nuke, 4: Velocidad
            listaPowerUps.add(new PowerUp(enemigo.x + enemigo.ancho / 4.0, enemigo.y + enemigo.alto / 4.0, tipoDrop));
        }

        // Si se destruye el Boss en la oleada 10: ¡Victoria!
        if (enemigo instanceof BossEnemy) {
            activarVictoria();
        }
    }

    /**
     * Habilidad especial: Detona una Super Bomba Nuke (Tecla B) que limpia todas las balas
     * hostiles e inflige daño masivo a los enemigos en pantalla sin bloquear el hilo del motor.
     */
    private void detonarSuperBombaNuke() {
        if (jugador == null) return;

        if (jugador.usarNuke()) {
            flashPantalla = 12;
            screenShake = 22;

            // Limpieza inmediata de todos los proyectiles hostiles en pantalla
            listaBalasEnemigas.clear();

            // Ondas expansivas de partículas centradas en la nave
            generarExplosion(jugador.x + jugador.ancho / 2.0, jugador.y + jugador.alto / 2.0, Color.CYAN, 30);
            generarExplosion(jugador.x + jugador.ancho / 2.0, jugador.y + jugador.alto / 2.0, Color.WHITE, 20);

            listaTextosFlotantes.add(new FloatingText(ANCHO / 2.0 - 130, ALTO / 2.0 - 20, 
                    "¡SUPER BOMBA NUKE ACTIVADA!", Color.RED, 70, 22));

            // Infligir 400 de daño masivo a todas las naves enemigas presentes
            for (int i = listaEnemigos.size() - 1; i >= 0; i--) {
                Enemy e = listaEnemigos.get(i);
                e.recibirDanio(400);
                generarExplosion(e.x + e.ancho / 2.0, e.y + e.alto / 2.0, Color.WHITE, 15);

                if (e.estaMuerto()) {
                    destruirEnemigo(e);
                    listaEnemigos.remove(i);
                }
            }
        } else {
            // Notificación visual si no quedan cargas de Nuke
            listaTextosFlotantes.add(new FloatingText(jugador.x - 25, jugador.y - 20, 
                    "¡SIN BOMBAS NUKE [0]!", Color.ORANGE, 45, 14));
        }
    }

    private void generarExplosion(double x, double y, Color colorBase, int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            double angulo = random.nextDouble() * Math.PI * 2;
            double velocidad = 1.0 + random.nextDouble() * 5.0;
            double vx = Math.cos(angulo) * velocidad;
            double vy = Math.sin(angulo) * velocidad;
            int vida = 20 + random.nextInt(25);
            double tam = 2.0 + random.nextDouble() * 3.5;

            Color c = (random.nextDouble() < 0.3) ? Color.WHITE : colorBase;
            listaParticulas.add(new Particle(x, y, vx, vy, vida, c, tam));
        }
    }

    private void actualizarEfectosVisuales() {
        // Partículas (bucle inverso para eliminación limpia)
        for (int i = listaParticulas.size() - 1; i >= 0; i--) {
            Particle p = listaParticulas.get(i);
            p.update();
            if (p.estaMuerta()) {
                listaParticulas.remove(i);
            }
        }

        // Textos flotantes
        for (int i = listaTextosFlotantes.size() - 1; i >= 0; i--) {
            FloatingText ft = listaTextosFlotantes.get(i);
            ft.update();
            if (ft.estaMuerto()) {
                listaTextosFlotantes.remove(i);
            }
        }
    }

    private void verificarProgresoJuego() {
        if (oleadaActual < oleadaMax) {
            // Si ya no quedan enemigos por spawnear ni vivos en pantalla, avanzar de oleada
            if (enemigosRestantesOleada <= 0 && listaEnemigos.isEmpty()) {
                if (!enTransicionOleada) {
                    enTransicionOleada = true;
                    temporizadorTransicionOleada = 90; // 1.5s de pausa táctica entre oleadas
                } else {
                    temporizadorTransicionOleada--;
                    if (temporizadorTransicionOleada <= 0) {
                        oleadaActual++;
                        prepararOleada(oleadaActual);
                    }
                }
            }
        }
    }

    private void activarGameOver() {
        limpiarControlesEntrada();
        estadoActual = GameState.GAME_OVER;
        generarExplosion(jugador.x + jugador.ancho / 2.0, jugador.y + jugador.alto / 2.0, Color.RED, 35);
        screenShake = 15;
        guardarRecordSiCalifica();
    }

    private void activarVictoria() {
        limpiarControlesEntrada();
        estadoActual = GameState.VICTORY;
        puntuacion += (int) Math.round(10000 * dificultadActual.multPuntos); // Bonus escalado por dificultad
        guardarRecordSiCalifica();
    }

    /**
     * Solicita el nombre del piloto y delega la validación/guardado en {@link GestorPersistencia}.
     * Se ejecuta en el EDT mediante {@link SwingUtilities#invokeLater} para respetar las reglas
     * de hilos de Swing sin bloquear {@code GameLoopThread}.
     */
    private void guardarRecordSiCalifica() {
        if (recordYaGuardado) return;
        recordYaGuardado = true;
        final int puntuacionFinal = puntuacion;

        SwingUtilities.invokeLater(() -> {
            try {
                // Solicitar nombre del piloto para la persistencia
                String nombre = JOptionPane.showInputDialog(this, 
                        "¡Partida finalizada! Puntuación obtenida: " + puntuacionFinal + " pts.\nIntroduce tu nombre de Piloto para el Top 5:", 
                        "CyberSpace2D - Registro de Récord", 
                        JOptionPane.QUESTION_MESSAGE);

                if (nombre == null || nombre.trim().isEmpty()) {
                    nombre = "Piloto_" + (100 + random.nextInt(900));
                }

                // Uso de excepciones propias verificadas y sincronización con el hilo de renderizado
                synchronized (listaRecords) {
                    GestorPersistencia.registrarPuntuacion(listaRecords, nombre, puntuacionFinal);
                }
            } catch (PuntuacionInvalidaException e) {
                System.err.println("Error de límite de puntuación: " + e.getMessage());
            } catch (PersistenciaException e) {
                System.err.println("Error crítico de persistencia en disco: " + e.getMessage());
            }
            requestFocusInWindow();
        });
    }

    /**
     * Renderizado gráfico continuo mediante BufferStrategy de triple buffer.
     * Utiliza bucles indexados directos para evitar ConcurrentModificationException.
     */
    private void render() {
        BufferStrategy bs = getBufferStrategy();
        if (bs == null) {
            createBufferStrategy(3);
            return;
        }

        Graphics2D g = (Graphics2D) bs.getDrawGraphics();

        // Configuración de renderizado suave (Anti-aliasing)
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Aplicar Screen Shake si está activo
        int offsetX = (screenShake > 0) ? (random.nextInt(screenShake + 1) - screenShake / 2) : 0;
        int offsetY = (screenShake > 0) ? (random.nextInt(screenShake + 1) - screenShake / 2) : 0;
        g.translate(offsetX, offsetY);

        // 1. Limpiar fondo del Ciberespacio
        g.setColor(new Color(6, 8, 16));
        g.fillRect(-10, -10, ANCHO + 20, ALTO + 20);

        // 2. Dibujar estrellas en paralaje
        for (int i = 0; i < listaEstrellas.size(); i++) {
            Star s = listaEstrellas.get(i);
            if (s != null) {
                g.setColor(new Color(s.brillo, s.brillo, Math.min(255, s.brillo + 40)));
                g.fillRect((int)s.x, (int)s.y, s.tam, s.tam);
            }
        }

        // 3. Renderizar según Máquina de Estados
        switch (estadoActual) {
            case MENU:
                renderMenu(g);
                break;
            case PLAYING:
                renderJuego(g);
                break;
            case PAUSED:
                renderJuego(g);
                renderPausa(g);
                break;
            case GAME_OVER:
                renderJuego(g);
                renderGameOver(g);
                break;
            case VICTORY:
                renderJuego(g);
                renderVictoria(g);
                break;
            case HIGH_SCORES:
                renderHighScores(g);
                break;
        }

        // Efecto Nuke Flash (destello blanco suave al detonar bomba)
        if (flashPantalla > 0) {
            g.setColor(new Color(255, 255, 255, Math.min(180, flashPantalla * 15)));
            g.fillRect(0, 0, ANCHO, ALTO);
        }

        g.dispose();
        bs.show();
    }

    private void renderJuego(Graphics2D g) {
        // Power-ups (bucle indexado seguro contra concurrencia)
        for (int i = 0; i < listaPowerUps.size(); i++) {
            PowerUp p = listaPowerUps.get(i);
            if (p != null) p.dibujar(g);
        }

        // Proyectiles del jugador
        for (int i = 0; i < listaBalasJugador.size(); i++) {
            Bullet b = listaBalasJugador.get(i);
            if (b != null) b.dibujar(g);
        }

        // Proyectiles enemigos
        for (int i = 0; i < listaBalasEnemigas.size(); i++) {
            Bullet b = listaBalasEnemigas.get(i);
            if (b != null) b.dibujar(g);
        }

        // Naves enemigas
        for (int i = 0; i < listaEnemigos.size(); i++) {
            Enemy e = listaEnemigos.get(i);
            if (e != null) e.dibujar(g);
        }

        // Nave del jugador
        if (jugador != null && jugador.salud > 0) {
            jugador.dibujar(g);
        }

        // Partículas de explosión
        for (int i = 0; i < listaParticulas.size(); i++) {
            Particle p = listaParticulas.get(i);
            if (p != null) p.dibujar(g);
        }

        // Textos flotantes
        for (int i = 0; i < listaTextosFlotantes.size(); i++) {
            FloatingText ft = listaTextosFlotantes.get(i);
            if (ft != null) ft.dibujar(g);
        }

        // HUD Superior e información de estado
        renderHUD(g);
    }

    private void renderHUD(Graphics2D g) {
        // Barra superior translúcida
        g.setColor(new Color(15, 18, 28, 200));
        g.fillRect(0, 0, ANCHO, 42);
        g.setColor(new Color(40, 70, 110));
        g.drawLine(0, 42, ANCHO, 42);

        // Barra de Salud del Jugador
        int hpX = 15;
        int hpY = 12;
        int hpAncho = 130;
        int hpAlto = 14;

        g.setColor(new Color(40, 20, 20));
        g.fillRect(hpX, hpY, hpAncho, hpAlto);

        int saludActual = (jugador != null) ? Math.max(0, jugador.salud) : 0;
        int rellenoHP = (int)((double) saludActual / 100.0 * hpAncho);
        Color colorHP = (saludActual > 50) ? new Color(0, 230, 100) : 
                        (saludActual > 25) ? Color.ORANGE : Color.RED;
        g.setColor(colorHP);
        g.fillRect(hpX, hpY, rellenoHP, hpAlto);

        g.setColor(Color.WHITE);
        g.drawRect(hpX, hpY, hpAncho, hpAlto);
        g.setFont(new Font("Consolas", Font.BOLD, 10));
        g.drawString("HP: " + saludActual + "/100", hpX + 30, hpY + 11);

        // Indicador de Escudo Activo
        if (jugador != null && jugador.escudoActivo) {
            g.setColor(new Color(0, 200, 255));
            g.drawString("ESCUDO: " + (jugador.tiempoEscudo / 60) + "s", hpX + hpAncho + 12, hpY + 11);
        }

        // Bombas Nuke en posesión
        g.setColor(Color.WHITE);
        g.setFont(new Font("Consolas", Font.BOLD, 12));
        int nukes = (jugador != null) ? jugador.cantidadNukes : 0;
        g.setColor(nukes > 0 ? new Color(255, 70, 70) : Color.GRAY);
        g.drawString("[B] NUKES: " + nukes, 280, 24);

        // Puntuación y Multiplicador Combo
        g.setColor(Color.WHITE);
        g.drawString("PUNTOS: " + puntuacion, 410, 24);

        if (multiplicadorCombo > 1) {
            g.setColor(Color.YELLOW);
            g.drawString("COMBO x" + multiplicadorCombo, 560, 24);
        }

        // Oleada actual
        g.setColor(new Color(0, 230, 255));
        String txtOleada = (oleadaActual == oleadaMax) ? "OLEADA: ¡JEFE!" : ("OLEADA: " + oleadaActual + "/" + oleadaMax);
        g.drawString(txtOleada, 680, 24);

        // Mensaje de pausa, ayuda rápida y dificultad activa al pie
        g.setFont(new Font("Consolas", Font.PLAIN, 10));
        g.setColor(new Color(150, 160, 180));
        g.drawString("[P] Pausar  |  [B] Super Nuke  |  [ESPACIO] Láser", 15, ALTO - 10);

        g.setFont(new Font("Consolas", Font.BOLD, 11));
        g.setColor(dificultadActual.color);
        g.drawString("DIFICULTAD: " + dificultadActual.etiqueta, ANCHO - 165, ALTO - 10);
    }

    private void renderMenu(Graphics2D g) {
        g.setFont(new Font("Consolas", Font.BOLD, 38));
        g.setColor(new Color(0, 240, 255));
        String titulo = "CYBERSPACE 2D";
        g.drawString(titulo, ANCHO / 2 - 150, ALTO / 2 - 150);

        g.setFont(new Font("Consolas", Font.BOLD, 18));
        g.setColor(new Color(255, 60, 140));
        g.drawString("--- ROGUE ENGINE ---", ANCHO / 2 - 105, ALTO / 2 - 118);

        g.setFont(new Font("Consolas", Font.PLAIN, 15));
        g.setColor(Color.WHITE);
        g.drawString("Pulsa [ENTER] o Haz Clic para Iniciar", ANCHO / 2 - 160, ALTO / 2 - 68);
        g.drawString("Pulsa [H] para Ver Tabla de Récords", ANCHO / 2 - 155, ALTO / 2 - 42);

        // Selector de Dificultad (Teclas 1/2/3, Flechas Izq/Der o Clic directo)
        g.setFont(new Font("Consolas", Font.BOLD, 12));
        g.setColor(new Color(170, 210, 255));
        g.drawString("SELECCIONAR DIFICULTAD ([1] [2] [3] o [←/→]):", ANCHO / 2 - 175, ALTO / 2 - 2);

        Difficulty[] niveles = Difficulty.values();
        int baseX = ANCHO / 2 - 190;
        int btnY = ALTO / 2 + 12;
        int btnW = 120;
        int btnH = 32;

        for (int i = 0; i < niveles.length; i++) {
            Difficulty d = niveles[i];
            int bx = baseX + i * 130;
            boolean seleccionada = (d == dificultadActual);

            g.setColor(seleccionada ? new Color(d.color.getRed(), d.color.getGreen(), d.color.getBlue(), 60)
                                    : new Color(20, 28, 45, 200));
            g.fillRoundRect(bx, btnY, btnW, btnH, 8, 8);

            g.setColor(seleccionada ? d.color : new Color(70, 90, 120));
            g.drawRoundRect(bx, btnY, btnW, btnH, 8, 8);

            g.setFont(new Font("Consolas", seleccionada ? Font.BOLD : Font.PLAIN, 12));
            g.setColor(seleccionada ? d.color : Color.LIGHT_GRAY);
            g.drawString("[" + (i + 1) + "] " + d.etiqueta, bx + 12, btnY + 21);
        }

        // Resumen técnico de la dificultad elegida
        g.setFont(new Font("Consolas", Font.PLAIN, 11));
        g.setColor(dificultadActual.color);
        String resumenDif = String.format("Enemigos y Jefe: HP x%.2f  |  Vel x%.2f  |  Daño x%.2f  |  Puntos x%.2f",
                dificultadActual.multSalud, dificultadActual.multVelocidad,
                dificultadActual.multDanio, dificultadActual.multPuntos);
        g.drawString(resumenDif, ANCHO / 2 - 245, ALTO / 2 + 64);

        // Panel de Controles
        g.setColor(new Color(20, 28, 45, 210));
        g.fillRoundRect(ANCHO / 2 - 190, ALTO / 2 + 82, 380, 130, 10, 10);
        g.setColor(new Color(0, 180, 255));
        g.drawRoundRect(ANCHO / 2 - 190, ALTO / 2 + 82, 380, 130, 10, 10);

        g.setFont(new Font("Consolas", Font.BOLD, 13));
        g.setColor(Color.CYAN);
        g.drawString("CONTROLES DE PILOTAJE:", ANCHO / 2 - 170, ALTO / 2 + 105);

        g.setFont(new Font("Consolas", Font.PLAIN, 12));
        g.setColor(Color.LIGHT_GRAY);
        g.drawString("• [W, A, S, D] o Flechas : Maniobras de vuelo", ANCHO / 2 - 170, ALTO / 2 + 127);
        g.drawString("• [ESPACIO] o Clic Ratón : Cañón láser", ANCHO / 2 - 170, ALTO / 2 + 147);
        g.drawString("• [B]                    : Super Bomba Nuke de área", ANCHO / 2 - 170, ALTO / 2 + 167);
        g.drawString("• [P]                    : Pausar combate", ANCHO / 2 - 170, ALTO / 2 + 187);
    }

    private void renderPausa(Graphics2D g) {
        g.setColor(new Color(5, 10, 20, 180));
        g.fillRect(0, 0, ANCHO, ALTO);

        g.setFont(new Font("Consolas", Font.BOLD, 34));
        g.setColor(Color.YELLOW);
        g.drawString("SISTEMA EN PAUSA", ANCHO / 2 - 145, ALTO / 2 - 30);

        g.setFont(new Font("Consolas", Font.PLAIN, 16));
        g.setColor(Color.WHITE);
        g.drawString("Pulsa [P] para Reanudar la Misión", ANCHO / 2 - 155, ALTO / 2 + 20);
        g.drawString("Pulsa [ESC] para Volver al Menú Principal", ANCHO / 2 - 180, ALTO / 2 + 55);
    }

    private void renderGameOver(Graphics2D g) {
        g.setColor(new Color(25, 5, 10, 190));
        g.fillRect(0, 0, ANCHO, ALTO);

        g.setFont(new Font("Consolas", Font.BOLD, 42));
        g.setColor(new Color(255, 40, 50));
        g.drawString("GAME OVER", ANCHO / 2 - 115, ALTO / 2 - 80);

        g.setFont(new Font("Consolas", Font.BOLD, 20));
        g.setColor(Color.WHITE);
        g.drawString("Nave Destruida en Oleada " + oleadaActual, ANCHO / 2 - 140, ALTO / 2 - 30);
        g.drawString("Puntuación Final: " + puntuacion + " pts", ANCHO / 2 - 145, ALTO / 2 + 5);

        g.setFont(new Font("Consolas", Font.PLAIN, 15));
        g.setColor(Color.CYAN);
        g.drawString("Pulsa [ENTER] para Reintentar Misión", ANCHO / 2 - 150, ALTO / 2 + 65);
        g.drawString("Pulsa [H] para Ver Récords  |  [ESC] Menú", ANCHO / 2 - 165, ALTO / 2 + 95);
    }

    private void renderVictoria(Graphics2D g) {
        g.setColor(new Color(5, 20, 15, 190));
        g.fillRect(0, 0, ANCHO, ALTO);

        g.setFont(new Font("Consolas", Font.BOLD, 38));
        g.setColor(new Color(0, 255, 150));
        g.drawString("¡VICTORIA TOTAL!", ANCHO / 2 - 160, ALTO / 2 - 90);

        g.setFont(new Font("Consolas", Font.BOLD, 17));
        g.setColor(Color.WHITE);
        g.drawString("¡Has derrotado al Cyber Overlord y salvado el núcleo!", ANCHO / 2 - 250, ALTO / 2 - 45);
        g.drawString("Puntuación Legendaria: " + puntuacion + " pts", ANCHO / 2 - 170, ALTO / 2 - 10);

        g.setFont(new Font("Consolas", Font.PLAIN, 15));
        g.setColor(Color.CYAN);
        g.drawString("Pulsa [ENTER] para Jugar de Nuevo", ANCHO / 2 - 145, ALTO / 2 + 55);
        g.drawString("Pulsa [H] para Ver Tabla de Récords", ANCHO / 2 - 155, ALTO / 2 + 85);
    }

    private void renderHighScores(Graphics2D g) {
        g.setFont(new Font("Consolas", Font.BOLD, 32));
        g.setColor(new Color(0, 230, 255));
        g.drawString("TABLA DE RÉCORDS - TOP 5", ANCHO / 2 - 200, 90);

        g.setColor(new Color(20, 28, 45, 220));
        g.fillRoundRect(120, 120, 560, 360, 12, 12);
        g.setColor(new Color(0, 160, 230));
        g.drawRoundRect(120, 120, 560, 360, 12, 12);

        g.setFont(new Font("Consolas", Font.BOLD, 14));
        g.setColor(Color.YELLOW);
        g.drawString(String.format("%-6s %-16s %-12s %s", "POS", "PILOTO", "PUNTOS", "FECHA"), 150, 155);

        g.setColor(new Color(60, 80, 120));
        g.drawLine(150, 165, 650, 165);

        g.setFont(new Font("Consolas", Font.PLAIN, 14));
        int filaY = 200;
        int index = 1;

        synchronized (listaRecords) {
            if (listaRecords.isEmpty()) {
                g.setColor(Color.GRAY);
                g.drawString("No hay registros en 'highscores.dat'", 240, 250);
            } else {
                for (int i = 0; i < listaRecords.size(); i++) {
                    if (index > 5) break;
                    HighScoreRecord rec = listaRecords.get(i);

                    Color colFila = (index == 1) ? Color.YELLOW :
                                    (index == 2) ? new Color(200, 200, 255) :
                                    (index == 3) ? new Color(205, 127, 50) : Color.WHITE;
                    g.setColor(colFila);

                    String linea = String.format("#%-4d %-16s %8d pts   %s", 
                            index, rec.getNombre(), rec.getPuntuacion(), rec.getFecha());
                    g.drawString(linea, 150, filaY);

                    filaY += 45;
                    index++;
                }
            }
        }

        g.setFont(new Font("Consolas", Font.PLAIN, 14));
        g.setColor(Color.CYAN);
        g.drawString("Pulsa [ESC] o [ENTER] para Volver al Menú", ANCHO / 2 - 165, 520);
    }

    public static void main(String[] args) {
        JFrame ventana = new JFrame("CyberSpace 2D: Rogue Engine");
        CyberSpace2DGame motorJuego = new CyberSpace2DGame();
        ventana.add(motorJuego);
        ventana.pack();
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setResizable(false);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
        motorJuego.requestFocusInWindow();

        motorJuego.start();
    }
}
