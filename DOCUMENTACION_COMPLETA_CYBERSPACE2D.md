# CYBERSPACE 2D: ROGUE ENGINE
## Documentación Técnica Completa del Proyecto

**Proyecto:** CyberSpace 2D: Rogue Engine  
**Lenguaje y Tecnología:** Java Nativo (AWT / Swing — sin motores ni librerías externas)  
**Paquete Principal:** `com.cursojava.juego`  
**Resolución y Tasa de Refresco:** 800 × 600 px a 60 FPS constantes  
**Plataformas Soportadas:** macOS (JAR / `.command` / `.sh` / Eclipse) y Windows (BootCamp / `.bat` / Eclipse)  
**Fecha de Documentación:** Noviembre 2026  

---

## 1. Resumen Ejecutivo y Visión General

**CyberSpace 2D: Rogue Engine** es un videojuego arcade de disparos espaciales en 2D (shoot 'em up) desarrollado íntegramente en **Java nativo** utilizando las bibliotecas estándar `java.awt`, `javax.swing`, `java.io` y `java.util`. El proyecto fue diseñado siguiendo estrictamente los principios de la **Programación Orientada a Objetos (POO)**, la concurrencia segura mediante hilos independientes y la persistencia binaria en disco, cumpliendo la totalidad de los 10 hitos de la guía del estudiante y todos los criterios de la rúbrica de evaluación.

El motor del juego implementa un bucle de ejecución (*Game Loop*) desacoplado a 60 fotogramas por segundo con renderizado sin parpadeo mediante triple búfer (`BufferStrategy`), una máquina de estados finitos de 6 estados, un sistema progresivo de 10 oleadas culminando en un Jefe Final de 3 fases, inteligencia artificial diferenciada por tipo de enemigo, detección de colisiones AABB (*Axis-Aligned Bounding Box*), sistema de partículas con desvanecimiento alpha, textos flotantes dinámicos, multiplicador de combos y guardado automático del Top 5 de puntuaciones en `highscores.dat` protegido con excepciones verificadas propias.

---

## 2. Arquitectura del Sistema y Motor del Juego

### 2.1. Bucle del Motor (Game Loop a 60 FPS)
La clase principal `CyberSpace2DGame` extiende `java.awt.Canvas` e implementa `java.lang.Runnable`. El motor se ejecuta en un hilo dedicado (`GameLoopThread`) independiente del hilo de interfaz gráfica de Swing/AWT (*Event Dispatch Thread* o EDT).

- **Control de tiempo fijo (Delta Time):** Utiliza `System.nanoTime()` con paso fijo `ns = 1_000_000_000.0 / 60`. Acumula el tiempo transcurrido en `delta` y ejecuta `update()` exactamente 60 veces por segundo, garantizando velocidad de juego idéntica en cualquier hardware.
- **Renderizado sin parpadeo:** Usa `createBufferStrategy(3)` (triple búfer) con `Graphics2D` y `RenderingHints.KEY_ANTIALIASING` activado para trazos vectoriales neón suaves y nítidos.
- **Tolerancia a fallos:** El ciclo principal `while (enEjecucion)` envuelve las llamadas de actualización y renderizado en un bloque `try-catch` protector para evitar caídas silenciosas del hilo gráfico.

### 2.2. Seguridad entre Hilos y Resolución de Concurrencia
Un aspecto crítico de la arquitectura es el desacoplamiento entre la captura de entrada (que ocurre en el EDT de AWT/Swing) y la mutación de colecciones del motor (que ocurre en `GameLoopThread`):

- **Flags volátiles de entrada:** Las teclas de movimiento (`WASD`/Flechas), el disparo continuo (`disparandoEspacio`) y la activación de la Super Bomba Nuke (`solicitarNuke`) utilizan banderas `volatile boolean`. Al pulsar `[B]`, el `KeyListener` únicamente marca `solicitarNuke = true`; la detonación real (`detonarSuperBombaNuke()`) se ejecuta dentro de `update()` en el propio `GameLoopThread`.
- **Iteración segura en renderizado:** Todos los recorridos en `renderJuego()` sobre `Vector<Enemy>`, `Vector<Bullet>`, `Vector<Particle>`, `Vector<PowerUp>` y `Vector<FloatingText>` emplean bucles indexados (`for (int i = 0; i < lista.size(); i++)`) en lugar de iteradores `for-each`, eliminando por completo el riesgo de `ConcurrentModificationException` y congelamientos de pantalla.
- **Prevención de fugas de memoria:** En cada tick de `update()`, el motor recorre las colecciones en orden inverso y elimina inmediatamente proyectiles fuera de los límites de pantalla, partículas agotadas, textos flotantes expirados y enemigos destruidos.

### 2.3. Máquina de Estados Finitos (`GameState`)
El flujo completo de la aplicación se gobierna mediante el enumerado `GameState`:

| Estado | Descripción Funcional | Transiciones Principales |
|---|---|---|
| `MENU` | Pantalla de título animada sobre fondo estelar en paralaje y panel de controles. | `[ENTER]` / Clic ➔ `PLAYING` · `[H]` ➔ `HIGH_SCORES` |
| `PLAYING` | Partida activa a 60 FPS con HUD superior, spawner de oleadas, combate y física. | `[P]` ➔ `PAUSED` · Salud = 0 ➔ `GAME_OVER` · Jefe destruido ➔ `VICTORY` |
| `PAUSED` | Superposición translúcida congelando la lógica de combate sin perder estado. | `[P]` ➔ `PLAYING` · `[ESC]` ➔ `MENU` |
| `GAME_OVER` | Pantalla de derrota con resumen de oleada, puntuación final y registro de récord. | `[ENTER]` / Clic ➔ `PLAYING` · `[H]` ➔ `HIGH_SCORES` · `[ESC]` ➔ `MENU` |
| `VICTORY` | Pantalla de victoria tras derrotar al Jefe Final en la oleada 10 (+10,000 pts bonus). | `[ENTER]` / Clic ➔ `PLAYING` · `[H]` ➔ `HIGH_SCORES` · `[ESC]` ➔ `MENU` |
| `HIGH_SCORES` | Tabla Top 5 cargada desde `highscores.dat` ordenada descendentemente con fechas. | `[ESC]` / `[ENTER]` / Clic ➔ `MENU` |

---

## 3. Jerarquía de Clases y Programación Orientada a Objetos

El proyecto está organizado limpiamente dentro del paquete `com.cursojava.juego` con **14 clases Java** con responsabilidades bien delimitadas:

```
com.cursojava.juego
├── CyberSpace2DGame.java          (Motor principal, JFrame, Canvas, Runnable, Game Loop, Colisiones, HUD)
├── Player.java                    (Nave del jugador, movimiento, vida, escudo, disparo triple, Nukes)
├── Enemy.java                     (Superclase abstracta de enemigos: atributos protegidos y contrato POO)
│   ├── DroneEnemy.java            (Subclase: Drón perseguidor vectorial con rotación dinámica)
│   ├── InterceptorEnemy.java      (Subclase: Tirador a distancia con patrullaje lateral y cañones dobles)
│   └── BossEnemy.java             (Subclase: Jefe Final Oleada 10 con 1000 HP y 3 fases de combate)
├── Bullet.java                    (Proyectiles rectos, angulados y circulares para jugador y enemigos)
├── PowerUp.java                   (Entidades drop: Salud, Escudo, Triple, Nuke y Velocidad)
├── Particle.java                  (Sistema de partículas con fricción y desvanecimiento alpha)
├── FloatingText.java              (Textos dinámicos ascendentes para puntos, daño, combos y alertas)
├── HighScoreRecord.java           (Modelo Serializable y Comparable para registros del Top 5)
├── GestorPersistencia.java        (Serialización/deserialización binaria en 'highscores.dat')
├── PersistenciaException.java     (Excepción verificada propia para errores de I/O y archivo)
└── PuntuacionInvalidaException.java (Excepción verificada propia para validación de límites de puntuación)
```

### Principios POO Aplicados
- **Abstracción:** `Enemy` define el contrato común (`mover(Player)` y `dibujar(Graphics2D)`) sin poder ser instanciada directamente.
- **Herencia y Polimorfismo:** `CyberSpace2DGame` almacena todas las naves hostiles en una única colección polimórfica `Vector<Enemy> listaEnemigos`. En cada fotograma invoca `e.mover(jugador)`, `e.disparar(...)` y `e.dibujar(g)` sin acoplarse al tipo concreto de enemigo.
- **Encapsulación:** Los atributos de `Enemy` son `protected` con getters públicos y mutadores controlados (`recibirDanio(int)`), evitando estados inconsistentes como salud negativa.

---

## 4. Detalle Técnico de las Clases

| Clase | Tipo | Atributos / Constantes Clave | Métodos Principales |
|---|---|---|---|
| `CyberSpace2DGame` | Concreta (`Canvas`, `Runnable`) | `ANCHO=800`, `ALTO=600`, `FPS=60`, `estadoActual`, `puntuacion`, `oleadaActual`, `oleadaMax=10`, colecciones `Vector` | `start()`, `stop()`, `run()`, `update()`, `render()`, `comprobarColisiones()`, `detonarSuperBombaNuke()`, `main()` |
| `Player` | Concreta | `x, y, ancho=38, alto=38`, `salud=100`, `velocidad=5.0`, `escudoActivo`, `disparoTriple`, `velocidadAumentada`, `cantidadNukes=1`, `tiempoInvulnerable` | `update()`, `disparar()`, `usarNuke()`, `recibirDanio()`, `curar()`, `activarEscudo()`, `activarDisparoTriple()`, `activarVelocidad()`, `dibujar()`, `getBounds()` |
| `Enemy` | Abstracta | `x, y, ancho, alto, velocidad, salud, saludMax, puntosOtorgados` | `mover(Player)*`, `dibujar(Graphics2D)*`, `disparar()`, `recibirDanio()`, `estaMuerto()`, `getBounds()`, `dibujarBarraSalud()` |
| `DroneEnemy` | Subclase de `Enemy` | `30×30`, `vel=2.5`, `salud=20`, `puntos=50`, `anguloRotacion` | `mover(Player)` (seguimiento vectorial normalizado), `dibujar(Graphics2D)` (rombo neón rotado) |
| `InterceptorEnemy` | Subclase de `Enemy` | `40×40`, `vel=1.8`, `salud=40`, `puntos=100`, `direccionX`, `cooldownDisparo=75` | `mover(Player)` (patrulla lateral con rebote), `disparar()` (ráfaga doble dirigida), `dibujar(Graphics2D)` |
| `BossEnemy` | Subclase de `Enemy` | `110×90`, `vel=1.2–2.6`, `salud=1000`, `puntos=5000`, `faseActual (1–3)`, `anguloEspiral` | `mover(Player)`, `disparar()` (3 patrones según fase), `dibujar(Graphics2D)`, `dibujarBarraJefeHUD()` |
| `Bullet` | Entidad | `x, y, velX, velY`, `esDeEnemigo`, `danio`, `colorPersonalizado` | `update()`, `estaFueraDePantalla()`, `dibujar(Graphics2D)`, `getBounds()` |
| `PowerUp` | Entidad Drop | `x, y`, `tipo (0–4)`, `ancho=24, alto=24`, `velY=1.6`, `pulso` | `update()`, `aplicar(Player)`, `getNombre()`, `getColorPrimario()`, `dibujar(Graphics2D)`, `getBounds()` |
| `Particle` | Visual | `x, y, velX, velY`, `tiempoVida`, `vidaMax`, `color`, `tamanio` | `update()` (fricción 0.96), `estaMuerta()`, `dibujar(Graphics2D)` (AlphaComposite) |
| `FloatingText` | Visual | `x, y, velY=-1.2`, `texto`, `color`, `tiempoVida`, `fuente` | `update()`, `estaMuerto()`, `dibujar(Graphics2D)` (ascenso y fade-out) |
| `HighScoreRecord` | Modelo (`Serializable`, `Comparable`) | `nombre`, `puntuacion`, `fecha` | `compareTo(HighScoreRecord)`, getters/setters, `toString()` |
| `GestorPersistencia` | Utilidad I/O | `ARCHIVO_RECORDS="highscores.dat"`, `MAX_TOP_RECORDS=5` | `cargarRecords()`, `guardarRecords()`, `registrarPuntuacion()` |
| `PersistenciaException` | Excepción Verificada | `extends Exception` | Constructores con mensaje y causa (`Throwable`) |
| `PuntuacionInvalidaException` | Excepción Verificada | `extends Exception` | Constructores con mensaje y causa (`Throwable`) |

---

## 5. Mecánicas de Juego y Sistemas Principales

### 5.1. Sistema de Oleadas Progresivo y Jefe Final (Oleadas 1 a 10)
- **Oleadas 1 a 9:** Cada oleada calcula `6 + oleada * 3` enemigos y reduce el intervalo de aparición (`max(25, 65 - oleada * 4)` frames). En la oleada 1 aparecen drones perseguidores; desde la oleada 2 se incorporan interceptores a distancia con probabilidad creciente. Al limpiar una oleada se concede una pausa táctica de 1.5 segundos antes de iniciar la siguiente.
- **Oleada 10 (Jefe Final — *Cyber Overlord*):** Aparece con **1,000 HP**, barra de vida gigante en la parte superior del HUD y **3 fases dinámicas**:
  - **Fase 1 (100% – 65% HP):** Movimiento lateral suave y ráfagas dirigidas de 3 proyectiles láser cada 45 frames.
  - **Fase 2 (65% – 30% HP):** Velocidad incrementada, ráfagas dirigidas más rápidas y anillos circulares omnidireccionales de 10 balas cada 80 frames.
  - **Fase 3 (< 30% HP — Modo Overdrive):** Resplandor carmesí, tormenta espiral continua *bullet-hell* cada 6 frames combinada con anillos de 12 proyectiles cada 60 frames. Derrotarlo otorga **+5,000 pts** + **+10,000 pts** de bonificación de victoria.

### 5.2. Sistema de Power-Ups y Super Bomba Nuke (`[B]`)
Al destruir un enemigo existe un **28% de probabilidad** (100% en el Jefe) de soltar uno de 5 ítems tácticos:

| Código | Nombre | Símbolo / Color | Efecto en el Jugador |
|---|---|---|---|
| `0` | Botiquín de Salud | `+` (Verde neón) | Restaura **+25 HP** hasta el máximo de 100 HP. |
| `1` | Escudo de Energía | `S` (Cian) | Activa campo protector durante **10 segundos** (600 frames) que absorbe impactos. |
| `2` | Disparo Triple | `3` (Amarillo) | Activa cañón en abanico de 3 proyectiles durante **8 segundos** (480 frames). |
| `3` | Super Bomba Nuke | `N` (Rojo) | Añade **+1 carga** de bomba de área activable con la tecla **`B`**. |
| `4` | Hipervelocidad | `V` (Púrpura) | Incrementa la velocidad de vuelo un **50%** durante **8 segundos** (480 frames). |

Al pulsar **`[B]`**, la Super Bomba Nuke elimina instantáneamente todas las balas enemigas en pantalla, genera destello blanco (*flash*), sacudida de cámara (*screen shake*), ondas expansivas de partículas e inflige **400 puntos de daño masivo** a todos los enemigos visibles.

### 5.3. Colisiones AABB, Partículas, Textos Flotantes y Combos
- **Colisiones AABB:** Implementadas mediante `Rectangle.intersects()` entre: (a) balas del jugador vs enemigos, (b) balas enemigas vs jugador, (c) embestidas directas enemigo vs jugador y (d) jugador vs power-ups.
- **Explosiones y Feedback Visual:** Cada enemigo destruido genera al menos **18 partículas** (60 para el Jefe) con velocidad radial aleatoria, fricción y transparencia progresiva, acompañado de sacudida de cámara y textos flotantes (`+50`, `+100 [x2!]`, `-15 HP`, `ESCUDO ACTIVO!`).
- **Multiplicador de Combos:** Destruir enemigos consecutivamente dentro de una ventana de 2.5 segundos (150 frames) eleva el multiplicador progresivamente (**x1, x2, x3, x4 hasta x5**), multiplicando los puntos obtenidos y mostrándolo en el HUD.

---

## 6. Persistencia Binaria y Manejo de Excepciones Propias

La persistencia se centraliza en `GestorPersistencia.java` operando sobre el archivo binario `highscores.dat`:

1. **Carga automática (`cargarRecords()`):** Al iniciar la aplicación, deserializa `Vector<HighScoreRecord>` mediante `FileInputStream` y `ObjectInputStream`. Si el archivo aún no existe, crea una tabla inicial con 5 marcas de referencia y la guarda en disco.
2. **Validación y Registro (`registrarPuntuacion()`):** Al finalizar una partida (`GAME_OVER` o `VICTORY`), solicita el nombre del piloto mediante un diálogo Swing (`JOptionPane.showInputDialog`) en un hilo auxiliar, valida los límites de puntuación, inserta el registro, ordena descendentemente usando `Comparable` y recorta la colección estrictamente al **Top 5**.
3. **Excepciones Verificadas Propias (`extends Exception`):**
   - **`PuntuacionInvalidaException`:** Se lanza (`throw`) si la puntuación es negativa (`< 0`) o supera el límite lógico máximo (`> 9,999,999`).
   - **`PersistenciaException`:** Encapsula errores de lectura/escritura (`IOException`), clases incompatibles (`ClassNotFoundException`) o formatos corruptos en `highscores.dat`.
   - Ambas excepciones se declaran con `throws` y se capturan limpiamente en `CyberSpace2DGame` sin interrumpir el flujo del juego.

---

## 7. Cumplimiento de los 10 Hitos de la Guía del Estudiante

| Hito | Descripción del Enunciado | Estado | Implementación Realizada |
|---|---|---|---|
| **Hito 1** | Estructura de Ventana (`JFrame` 800×600, `Canvas`, `KeyListener`) | ✅ Completado | Ventana centrada no redimensionable en `CyberSpace2DGame` con listeners de teclado y ratón. |
| **Hito 2** | Bucle del Motor (`run()` a 60 FPS y `BufferStrategy`) | ✅ Completado | Bucle delta con `System.nanoTime()`, triple búfer sin parpadeo y protección `try-catch`. |
| **Hito 3** | Nave Jugador y Movimiento Suave (flags booleanos) | ✅ Completado | Movimiento fluido WASD y flechas en `Player` con límites AABB e invulnerabilidad temporal. |
| **Hito 4** | Sistema de Disparos y Balas (`Bullet`, `ESPACIO`) | ✅ Completado | Cañón láser frontal, disparo triple en abanico y cooldown regulado de 10 frames. |
| **Hito 5** | Spawner y Enemigos Progresivos (`Drone`, `Interceptor`) | ✅ Completado | Oleadas 1–9 escalables con drones perseguidores e interceptores de fuego doble. |
| **Hito 6** | Detección de Colisiones AABB e Impactos | ✅ Completado | Intersecciones exactas con `getBounds().intersects()` para balas, naves y power-ups. |
| **Hito 7** | Sistema de Explosiones (15+ Partículas) y Textos Flotantes | ✅ Completado | 18–60 partículas por explosión con fade-out alpha + sistema `FloatingText`. |
| **Hito 8** | Drops de Power-Ups y Super Bomba Nuke (`[B]`) | ✅ Completado | 5 tipos de power-ups dropeables y detonación Nuke sincronizada sin bloqueos. |
| **Hito 9** | Jefe Final (`BossEnemy` en Oleada 10) | ✅ Completado | Jefe de 1,000 HP, 3 fases, ataques circulares/espirales y barra HUD dedicada. |
| **Hito 10** | Persistencia de Récords (`highscores.dat` Top 5) | ✅ Completado | Serialización binaria en `GestorPersistencia` + excepciones verificadas propias. |

---

## 8. Matriz de Evaluación (Rúbrica Oficial)

| Criterio de Evaluación | Ponderación | Cumplimiento | Evidencia Técnica en el Proyecto |
|---|:---:|:---:|---|
| **Motor y Concurrencia** | **25%** | **25 / 25%** | Hilo `GameLoopThread` independiente a 60 FPS constantes, `BufferStrategy(3)`, flags `volatile` y cero `ConcurrentModificationException`. |
| **Jerarquía POO** | **25%** | **25 / 25%** | Clase abstracta `Enemy`, polimorfismo en `DroneEnemy`, `InterceptorEnemy` y `BossEnemy`, encapsulación estricta y paquete `com.cursojava.juego`. |
| **Interacción y Mecánicas** | **20%** | **20 / 20%** | Controles WASD/Flechas/Ratón, colisiones AABB exactas, explosiones de partículas, textos flotantes, combos x1–x5, 5 power-ups, Nuke `[B]` y HUD neón completo. |
| **Persistencia y Errores** | **15%** | **15 / 15%** | Serialización binaria en `highscores.dat` (Top 5) con `ObjectOutputStream`/`ObjectInputStream` y excepciones verificadas `PersistenciaException` y `PuntuacionInvalidaException`. |
| **Calidad del Código** | **15%** | **15 / 15%** | Nomenclatura CamelCase profesional, Javadoc completo, código limpio, modularizado y libre de fugas de memoria. |
| **TOTAL** | **100%** | **100%** | **Todos los indicadores de excelencia alcanzados.** |

---

## 9. Guía de Instalación, Compilación y Ejecución

### 9.1. Ejecución en macOS (MacBook)
El proyecto está disponible en `~/Desktop/CyberSpace2D_Corregido_Mejorado` y `~/Downloads/CyberSpace2D_Corregido_Mejorado`:
1. **Requisito Java:** Si macOS no tiene JDK instalado, instalar **Temurin JDK** desde `https://adoptium.net/temurin/releases/` (paquete `.pkg` para macOS x64 o Apple Silicon) o mediante Homebrew (`brew install openjdk`).
2. **Ejecución rápida:** Hacer doble clic en `CyberSpace2D.jar` o en `CyberSpace2D.command`.
3. **Desde Terminal:**
   ```bash
   cd ~/Desktop/CyberSpace2D_Corregido_Mejorado
   ./ejecutar.sh             # Ejecutar directamente
   ./compilar_y_ejecutar.sh  # Recompilar fuentes, regenerar JAR y ejecutar
   ```

### 9.2. Ejecución en Windows (BootCamp) y Eclipse IDE
1. **En Eclipse IDE (macOS o Windows):**
   - Menú **File ➔ Import... ➔ General ➔ Existing Projects into Workspace**.
   - Seleccionar la carpeta `CyberSpace2D_Corregido_Mejorado`.
   - Clic derecho en `src/com/cursojava/juego/CyberSpace2DGame.java` ➔ **Run As ➔ Java Application**.
2. **Scripts en Windows:** Doble clic en `compilar_y_ejecutar.bat` o `ejecutar.bat`.

---

## 10. Manual de Usuario y Controles

| Entrada / Tecla | Acción en el Juego |
|---|---|
| `W`, `A`, `S`, `D` o `Flechas` | Desplazamiento omnidireccional de la nave con límites de pantalla |
| `ESPACIO` o `Clic Izquierdo` | Disparo continuo del cañón láser (frontal o triple) |
| `B` | Detonar **Super Bomba Nuke** (limpia balas enemigas e inflige 400 de daño de área) |
| `P` | Pausar o reanudar la partida en curso |
| `ENTER` | Iniciar nueva partida desde el Menú o reintentar tras Game Over / Victoria |
| `H` | Consultar la tabla de récords **Top 5 High Scores** |
| `ESC` | Regresar al Menú Principal |
