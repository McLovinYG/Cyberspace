# Memoria Técnica del Proyecto: CyberSpace 2D: Rogue Engine

**Alumno:** Yohaan Chavez Astochado  
**Ciclo y Módulo:** 1º DAM — Programación (Código `0485`)  
**Profesor:** Juan Francisco Espinosa Fernández  
**Curso:** 2026–2027  
**Paquete principal:** `com.cursojava.juego`  
**Lenguaje:** Java (JDK estándar, AWT / Swing, `java.io`, `java.util`)  
**Archivo ejecutable:** `CyberSpace2D.jar` (`com.cursojava.juego.CyberSpace2DGame`)  
**Repositorio GitHub:** https://github.com/McLovinYG/Cyberspace

---

## 1. Ciclo de vida del software

El desarrollo de **CyberSpace 2D: Rogue Engine** siguió las siete fases clásicas del ciclo de vida del software, adaptadas al alcance de una práctica individual en Java sin motores externos:

1. **Análisis de factibilidad:** Se comprobó que era viable construir un *shoot 'em up* 2D a 60 FPS usando únicamente la biblioteca estándar de Java (`Canvas`, `BufferStrategy`, `Graphics2D` y `Thread`), sin instalar librerías de terceros ni cargar imágenes externas (sprites). Dibujar todas las naves, balas y partículas con primitivas vectoriales eliminó el riesgo de rutas rotas de recursos y simplificó el empaquetado en un único `.jar`.
2. **Análisis de requerimientos:** Se fijaron los requisitos funcionales a partir de los 10 hitos del proyecto: ventana fija de 800×600, bucle estable a 60 FPS, movimiento fluido, disparo, enemigos con comportamientos distintos, colisiones AABB, partículas y textos flotantes, *power-ups* + bomba Nuke, jefe final en la oleada 10 y guardado binario del Top 5 en `highscores.dat` con excepciones verificadas propias (`PersistenciaException` y `PuntuacionInvalidaException`).
3. **Diseño del sistema:** Antes de escribir el motor completo se separó la arquitectura en 14 clases dentro de `com.cursojava.juego`: un coordinador central (`CyberSpace2DGame`), una jerarquía de herencia abstracta para los enemigos (`Enemy` → `DroneEnemy`, `InterceptorEnemy`, `BossEnemy`), entidades simples (`Player`, `Bullet`, `PowerUp`, `Particle`, `FloatingText`) y una capa de persistencia independiente (`GestorPersistencia`, `HighScoreRecord` y las dos excepciones).
4. **Implementación (progresión por hitos):** Se programó de forma incremental, validando cada pieza antes de añadir la siguiente:
   - *Hitos 1–2:* Ventana `JFrame` + `Canvas`, `KeyAdapter`/`MouseAdapter` y `GameLoopThread` con paso fijo (`System.nanoTime()`) y `createBufferStrategy(3)`.
   - *Hitos 3–4:* `Player` con banderas booleanas de dirección, límites de pantalla y sistema de disparo con `Bullet` y *cooldown* de 10 ticks.
   - *Hitos 5–6:* Superclase `Enemy`, `DroneEnemy`, `InterceptorEnemy`, spawner por oleadas y detección de colisiones con `Rectangle.intersects()`.
   - *Hitos 7–8:* `Particle` con `AlphaComposite`, `FloatingText`, `PowerUp` (5 tipos) y detonación sincronizada de la Super Bomba Nuke (`[B]`).
   - *Hitos 9–10:* `BossEnemy` con 3 fases según salud, y persistencia binaria en `highscores.dat` mediante `ObjectOutputStream` / `ObjectInputStream`.
5. **Validación y pruebas:** Se realizaron pruebas manuales en ejecución comprobando estabilidad a 60 FPS, colisiones con múltiples balas en pantalla, transición entre las 10 oleadas, activación de la Nuke en medio de una ráfaga enemiga (donde inicialmente aparecieron problemas de concurrencia entre el hilo de teclado y el de renderizado) y pruebas de lectura/escritura/corrupción sobre `highscores.dat`.
6. **Explotación:** Se generaron scripts de compilación y lanzamiento para macOS (`compilar_y_ejecutar.sh`, `ejecutar.sh`, `CyberSpace2D.command`) y el archivo empaquetado `CyberSpace2D.jar`, además de dejar el proyecto importable directamente en Eclipse IDE.
7. **Mantenimiento:** Durante las revisiones posteriores se corrigieron bloqueos y excepciones de concurrencia sustituyendo iteradores `for-each` por bucles indexados en `renderJuego()`, desacoplando la activación de la Nuke mediante `volatile boolean solicitarNuke`, y limpiando entidades fuera de pantalla en recorridos inversos para evitar que las listas crecieran indefinidamente.

---

## 2. Documento de Especificaciones de Requisitos (ERS - Norma IEEE 830)

### I. Introducción

#### A. Referencia del sistema
- **Nombre del sistema:** CyberSpace 2D: Rogue Engine.
- **Identificador de paquete y punto de entrada:** `com.cursojava.juego.CyberSpace2DGame` (`main(String[] args)`).
- **Ámbito:** Aplicación de escritorio monousuario en Java nativo.

#### B. Descripción general
Es un juego arcade de disparos espaciales en 2D con perspectiva cenital. El jugador pilota una nave dentro de un espacio de 800×600 píxeles, esquiva proyectiles y embestidas, recoge mejoras temporales (*power-ups*) y supera 9 oleadas progresivas de drones e interceptores hasta enfrentarse en la oleada 10 al jefe final (`BossEnemy`, *Cyber Overlord*). Al perder toda la salud o derrotar al jefe, el sistema solicita el nombre del piloto y actualiza el Top 5 guardado en disco (`highscores.dat`).

#### C. Restricciones del proyecto
- **Lenguaje y bibliotecas:** Java estándar únicamente (`java.awt`, `javax.swing`, `java.io`, `java.util`, `java.text`). No se permite ningún motor de juegos ni dependencia externa.
- **Gráficos:** Dibujo 100% procedural con `Graphics2D` (polígonos, óvalos, rectángulos y texto). No se cargan archivos de imagen ni audio.
- **Ventana y resolución:** Tamaño fijo de `800 × 600` px (`ventana.setResizable(false)`).
- **Plataforma:** Cualquier equipo de escritorio con JDK/JRE instalado (probado en macOS y compatible con Windows/Linux mediante el mismo `.jar`).
- **Persistencia:** Archivo binario local `highscores.dat` en el directorio de ejecución, gestionado por `ObjectOutputStream` y `ObjectInputStream`.

---

### II. Descripción de la información

#### Requisitos de hardware y software

| Categoría | Requisito mínimo |
|---|---|
| **Sistema operativo** | macOS, Windows o Linux con entorno gráfico de escritorio |
| **Entorno Java** | JRE 8 o superior para ejecutar (`CyberSpace2D.jar`); JDK 8+ (`javac`, `jar`) para compilar |
| **Procesador** | Cualquier CPU x64 o Apple Silicon capaz de sostener 1 hilo de lógica + 1 hilo EDT |
| **Memoria RAM** | ~64–128 MB asignados a la JVM (las colecciones en memoria se purgan cada tick) |
| **Pantalla** | Resolución mínima de 800×600 px |
| **Periféricos** | Teclado (obligatorio para movimiento, pausa y Nuke) y ratón (opcional para menú y disparo) |

#### A. Representación del flujo de la información

##### 1. Flujo de datos
1. **Entrada del usuario:** El teclado (`KeyAdapter`) y el ratón (`MouseAdapter`) capturan eventos del sistema operativo en el hilo de eventos de AWT/Swing (EDT) y modifican banderas de estado (`jugador.moviendoArriba/Abajo/Izquierda/Derecha`, `disparandoEspacio`, `solicitarNuke` o `estadoActual`).
2. **Actualización lógica (`update()`):** El hilo `GameLoopThread` lee esas banderas 60 veces por segundo, actualiza posiciones y temporizadores de todas las colecciones (`Vector<Enemy>`, `Vector<Bullet>`, `Vector<PowerUp>`, `Vector<Particle>`, `Vector<FloatingText>`, `Vector<Star>`), resuelve colisiones y modifica `puntuacion`, `oleadaActual`, `contadorCombo` y `jugador.salud`.
3. **Salida gráfica (`render()`):** `GameLoopThread` toma el contexto `Graphics2D` del `BufferStrategy(3)`, recorre las colecciones por índice para dibujar el estado actual en el *back buffer* y lo vuelca en pantalla con `bs.show()`.
4. **Persistencia (`highscores.dat`):** Al arrancar, `GestorPersistencia.cargarRecords()` deserializa el archivo en `listaRecords`. Al finalizar una partida, `guardarRecordSiCalifica()` abre un `JOptionPane` en un hilo auxiliar, valida los datos en `GestorPersistencia.registrarPuntuacion()` y serializa el Top 5 actualizado a disco.

##### 2. Flujo de control
- El programa arranca en `main()`, crea el `JFrame`, añade `CyberSpace2DGame` y llama a `motorJuego.start()`.
- `start()` lanza `GameLoopThread` (`run()`), que controla el tiempo con `System.nanoTime()` y acumula `delta`.
- Cada vez que `delta >= 1`, el control pasa a `update()`, que decide qué ejecutar según `estadoActual`: si no es `PLAYING`, solo mueve estrellas y efectos visuales (`actualizarEfectosVisuales()`); si es `PLAYING`, ejecuta la secuencia completa de jugador, combos, spawner, enemigos, balas, *power-ups*, colisiones y avance de oleadas.
- Tras vaciar los ticks pendientes de `delta`, `render()` selecciona la rutina de dibujo correspondiente al valor actual de `estadoActual`.

#### B. Representación del contenido de la información

| Estructura / Recurso | Contenido almacenado | Ciclo de vida |
|---|---|---|
| `Player jugador` | Posición `(x, y)`, dimensiones `38×38`, `salud` (0–100), `velocidad`, banderas de dirección, temporizadores de escudo/triple/velocidad, `cantidadNukes`, `tiempoParaDisparar`, `tiempoInvulnerable` | Se instancia en `iniciarNuevaPartida()` |
| `Vector<Enemy> listaEnemigos` | Instancias polimórficas de `DroneEnemy`, `InterceptorEnemy` y `BossEnemy` activas en pantalla | Se añaden en `actualizarSpawner()` / `prepararOleada()` y se eliminan al morir o salir de pantalla |
| `Vector<Bullet> listaBalasJugador` | Proyectiles disparados por `Player` (`x, y, velX, velY, danio=25`) | Se crean en `Player.disparar()` y se borran al impactar o salir de límites |
| `Vector<Bullet> listaBalasEnemigas` | Proyectiles de `InterceptorEnemy` (`danio=12`) y `BossEnemy` (`danio=14/16/18`) | Se crean en `Enemy.disparar()` y se borran al impactar, salir o al usar Nuke |
| `Vector<PowerUp> listaPowerUps` | Ítems cayendo (`tipo` 0 a 4, `velY=1.6`, `pulso`) | Drop del 28% al destruir enemigo (100% en jefe); se borran al recogerse o salir por abajo |
| `Vector<Particle> listaParticulas` | Partículas de explosiones/chispas con `velX, velY`, fricción `0.96` y `tiempoVida` | Se crean en `generarExplosion()` y se borran cuando `tiempoVida <= 0` |
| `Vector<FloatingText> listaTextosFlotantes` | Textos de puntuación, daño, alertas de oleada/Nuke y nombre de *power-up* | Ascienden (`velY = -1.2`) hasta que `tiempoVida <= 0` |
| `Vector<Star> listaEstrellas` | 90 estrellas de fondo con velocidad `0.5–3.0`, brillo y tamaño `1` o `2` px | Permanentes; al superar `ALTO` reaparecen en `y = 0` |
| `Vector<HighScoreRecord> listaRecords` | Hasta 5 registros (`nombre`, `puntuacion`, `fecha` en formato `dd/MM/yyyy HH:mm`) | Cargados al inicio desde `highscores.dat` y guardados tras cada partida |

#### C. Descripción de la interfaz del sistema

**Pantallas y menús:**
- **`MENU`:** Fondo estelar en movimiento, título `CYBERSPACE 2D` / `--- ROGUE ENGINE ---`, instrucciones de inicio/récords, **selector interactivo de dificultad (`[1] NORMAL`, `[2] DIFÍCIL`, `[3] PESADILLA`)** con resumen de multiplicadores y recuadro inferior con los controles principales.
- **`PLAYING` (HUD):** Barra superior translúcida de `42 px` de alto con: barra de salud (`HP: X/100`, verde > 50, naranja > 25, rojo ≤ 25), contador `ESCUDO: Xs` si está activo, `[B] NUKES: N`, `PUNTOS: X`, `COMBO xN` (si es > 1) y `OLEADA: X/10` (o `OLEADA: ¡JEFE!`). En la oleada 10, `BossEnemy` dibuja además su barra de salud en `y = 48` indicando fase (`1/3`, `2/3`, `3/3`) y HP exactos. En el borde inferior aparece la ayuda rápida `[P] Pausar | [B] Super Nuke | [ESPACIO] Láser` y el indicador `DIFICULTAD: NORMAL / DIFÍCIL / PESADILLA`.
- **`PAUSED`:** Velo oscuro semitransparente (`alpha=180`) sobre el último fotograma congelado con opciones `[P]` y `[ESC]`.
- **`GAME_OVER` / `VICTORY`:** Superposición translúcida (rojiza en derrota, verdosa en victoria) con oleada alcanzada / mensaje de victoria, puntuación final y atajos de teclado.
- **`HIGH_SCORES`:** Panel central con las 5 primeras marcas ordenadas por puntuación, destacando oro, plata y bronce en los tres primeros puestos.
- **Diálogo modal externo:** `JOptionPane.showInputDialog` al finalizar partida para introducir el nombre del piloto.

**Tabla de controles:**

| Entrada | Estado(s) donde aplica | Acción |
|---|---|---|
| `W`, `A`, `S`, `D` o `Flechas` | `PLAYING` | Mueve la nave del jugador dentro de los límites de pantalla |
| `ESPACIO` o `Clic Izquierdo` | `PLAYING` | Disparo continuo respetando `cooldownDisparo` (10 ticks) |
| `B` | `PLAYING` | Activa `solicitarNuke = true` para detonar una Super Bomba Nuke |
| `P` | `PLAYING` ↔ `PAUSED` | Pausa o reanuda la partida |
| `ENTER` | `MENU`, `GAME_OVER`, `VICTORY` | Inicia una nueva partida (`iniciarNuevaPartida()`) con la dificultad elegida |
| `1`, `2`, `3` o `←/→` (`A`/`D`) | `MENU` | Selecciona la dificultad (`NORMAL`, `DIFÍCIL` o `PESADILLA`) antes de empezar |
| `Clic Izquierdo` | `MENU`, `GAME_OVER`, `VICTORY` | En `MENU`, permite pulsar los 3 botones de dificultad o iniciar nueva partida haciendo clic fuera de ellos |
| `H` | `MENU`, `GAME_OVER`, `VICTORY` | Abre la pantalla `HIGH_SCORES` |
| `ESC` | `PAUSED`, `GAME_OVER`, `VICTORY`, `HIGH_SCORES` | Vuelve a `MENU` |
| `M` | `GAME_OVER`, `VICTORY` | Atajo adicional para volver a `MENU` |
| `ENTER` o `Clic Izquierdo` | `HIGH_SCORES` | Vuelve a `MENU` |

---

### III. Descripción funcional

#### A. Partición funcional
El sistema se divide en 5 módulos funcionales reales:
1. **Motor gráfico y bucle principal (`CyberSpace2DGame`):** Gestión de ventana, `GameLoopThread`, `BufferStrategy(3)`, máquina de estados y renderizado de pantallas/HUD.
2. **Control del jugador y arsenal (`Player`, `Bullet`, `PowerUp`):** Movimiento acotado, cadencia de disparo, escudo, disparo triple, aumento de velocidad, invulnerabilidad temporal y bombas Nuke.
3. **Oleadas e inteligencia artificial (`Enemy`, `DroneEnemy`, `InterceptorEnemy`, `BossEnemy`):** Generación progresiva de oleadas 1–10 y comportamiento diferenciado de movimiento y ataque.
4. **Física de colisiones y feedback visual (`CyberSpace2DGame.comprobarColisiones`, `Particle`, `FloatingText`):** Intersecciones AABB, cálculo de combos, explosiones de partículas, `screenShake` y `flashPantalla`.
5. **Persistencia y validación (`GestorPersistencia`, `HighScoreRecord`, `PersistenciaException`, `PuntuacionInvalidaException`):** Lectura, ordenación, recorte al Top 5 y escritura binaria en `highscores.dat`.

#### B. Descripción funcional

##### 1. Narrativa de procesamiento
- **Bucle de juego:** `run()` mide el tiempo transcurrido en nanosegundos respecto a `1_000_000_000.0 / 60`. Por cada tick acumulado llama a `update()`, y después dibuja el estado actual en `render()`.
- **Movimiento y disparo del jugador:** `Player.update()` actualiza contadores de *power-ups*, invulnerabilidad y *cooldown*, y aplica desplazamiento limitado a `x ∈ [12, 750]` y `y ∈ [45, 547]` (teniendo en cuenta `ancho = 38`, `alto = 38` y el HUD superior). Al disparar, si `disparoTriple` está activo crea 3 balas (`velX = 0, -2.5, +2.5`); si no, 1 bala frontal (`velY = -8.5`).
- **Oleadas, dificultad y spawner:** Antes de iniciar, el jugador selecciona en el menú un nivel del `enum Difficulty` (`NORMAL`, `DIFICIL` o `PESADILLA`), que escala HP (`x1.00 / x1.45 / x2.00`), velocidad (`x1.00 / x1.25 / x1.50`), daño (`x1.00 / x1.30 / x1.60`), cantidad de enemigos (`x1.00 / x1.20 / x1.40`), cadencia (`x1.00 / x0.78 / x0.60`) y puntos (`x1.00 / x1.35 / x1.80`) mediante `Enemy.aplicarDificultad(...)`. En las oleadas 1 a 9 se generan `(6 + oleada * 3) * multCantidad` enemigos con intervalo escalado `Math.max(16, round(max(25, 65 - oleada * 4) * multCadencia))`. Desde la oleada 2, cada enemigo tiene probabilidad `Math.min(0.80, (0.25 + oleada * 0.05) * multCantidad)` de ser `InterceptorEnemy`; en caso contrario es `DroneEnemy`. Al vaciarse la oleada hay una pausa de 90 ticks (1.5 s) antes de pasar a la siguiente. En la oleada 10 se instancia `BossEnemy` con salud, cadencia y densidad de patrones escalados según dificultad (1,000 / 1,450 / 2,000 HP).
- **Colisiones y destrucción:** En cada tick se evalúan 4 bloques AABB: balas jugador vs enemigos, balas enemigas vs jugador, enemigos vs jugador (embestida: -30 HP al jugador, -50 HP al enemigo) y *power-ups* vs jugador. Al morir un enemigo se incrementa `contadorCombo`, se calcula `multiplicadorCombo = Math.min(5, 1 + contadorCombo / 3)` con ventana de 150 ticks (2.5 s), se suman `puntosBase * multiplicadorCombo`, se lanzan 18 partículas (60 si es jefe) y hay un 28% de probabilidad de soltar un `PowerUp` aleatorio (100% en jefe).
- **Super Bomba Nuke (`[B]`):** Si `jugador.usarNuke()` devuelve `true`, vacía `listaBalasEnemigas`, activa `flashPantalla = 12` y `screenShake = 22`, genera 50 partículas alrededor del jugador e inflige 400 de daño a todos los enemigos en `listaEnemigos`.
- **Fin de partida y guardado:** Si `jugador.salud <= 0` se pasa a `GAME_OVER`; si muere `BossEnemy` se suman 10,000 puntos extra y se pasa a `VICTORY`. En ambos casos `guardarRecordSiCalifica()` lanza un hilo con `JOptionPane`, valida `0 <= puntuacion <= 9999999`, ordena y guarda el Top 5 en `highscores.dat`.

##### 2. Restricciones / Limitaciones conocidas
- **Sin audio:** No hay efectos de sonido ni música de fondo.
- **Resolución fija y límites hardcodeados:** La ventana no es redimensionable y el ancho `800` está escrito directamente en el rebote lateral de `InterceptorEnemy` y `BossEnemy`.
- **Hitboxes rectangulares (AABB):** Las colisiones usan `Rectangle` sobre el tamaño completo de cada entidad, sin ajustar a los triángulos/rombos dibujados.
- **Velocidad diagonal no normalizada:** Moverse en diagonal en `Player.update()` aplica `velocidad` en ambos ejes a la vez (~1.41× la velocidad cardinal).
- **Teclas bloqueadas al pausar:** Como `keyReleased` solo desactiva las banderas si `estadoActual == GameState.PLAYING`, soltar una tecla mientras el juego está en `PAUSED` deja esa bandera activa al reanudar hasta pulsarla de nuevo.
- **Banderas de `Player` sin `volatile`:** A diferencia de `disparandoEspacio` y `solicitarNuke`, los booleanos `moviendoArriba/Abajo/Izquierda/Derecha` de `Player` no llevan `volatile`.
- **Diálogo Swing fuera del EDT:** `JOptionPane.showInputDialog` se invoca desde `new Thread(...)` en lugar de `SwingUtilities.invokeLater`, y `renderHighScores()` ordena `listaRecords` desde `GameLoopThread` sin bloqueo mutuo con el hilo de guardado.
- **Fuente `"Consolas"`:** En sistemas sin esta fuente (como macOS por defecto), Java sustituye la tipografía automáticamente.

##### 3. Requisitos de rendimiento
- Tasa lógica fija de **60 actualizaciones por segundo** (`FPS = 60`).
- Renderizado continuo con **triple búfer (`createBufferStrategy(3)`)** y suavizado `KEY_ANTIALIASING`.
- Memoria acotada: toda bala, enemigo, *power-up*, partícula o texto fuera de pantalla o expirado se elimina en el mismo tick mediante recorridos inversos.
- Pausa de `Thread.sleep(1)` en cada iteración del bucle para evitar que el hilo sature un núcleo de CPU al 100%.

##### 4. Restricciones de diseño
- Separación obligatoria del bucle de lógica/dibujo en un hilo propio (`GameLoopThread`) para no congelar la ventana de Swing/AWT.
- Uso de herencia y polimorfismo mediante `Enemy` como clase abstracta y `Vector<Enemy>` como colección única de hostiles.
- Uso de excepciones verificadas propias (`extends Exception`) declaradas con `throws` en la capa de persistencia y capturadas en el motor sin cerrar la aplicación.

##### 5. Diagramas de soporte

**Flujo de un fotograma en `GameLoopThread` (`run()`):**

```mermaid
flowchart TD
    A["Inicio iteración run()"] --> B["Calcular delta con System.nanoTime()"]
    B --> C{"delta >= 1?"}
    C -- Sí --> D["update(): estrellas, shake y flash"]
    D --> E{"estadoActual == PLAYING?"}
    E -- No --> F["actualizarEfectosVisuales()"]
    E -- Sí --> G["Player.update(), disparo y Nuke"]
    G --> H["Combos, actualizarSpawner() y Enemy mover/disparar"]
    H --> I["Actualizar y purgar balas y PowerUps"]
    I --> J["comprobarColisiones() AABB"]
    J --> K["actualizarEfectosVisuales() y verificarProgresoJuego()"]
    F --> L["delta--"]
    K --> L
    L --> C
    C -- No --> M["render(): BufferStrategy(3) + Graphics2D"]
    M --> N["Thread.sleep(1)"]
    N --> A
```

**Flujo de progresión de oleadas y persistencia:**

```mermaid
flowchart LR
    W1["Oleadas 1..9: 6 + oleada*3 enemigos"] --> CHECK{"enemigosRestantes == 0 y listaEnemigos vacía?"}
    CHECK -- Sí --> WAIT["Pausa 90 ticks (1.5 s)"]
    WAIT --> NEXT{"oleadaActual + 1 == 10?"}
    NEXT -- No --> W1
    NEXT -- Sí --> BOSS["Oleada 10: BossEnemy (1000 HP, 3 fases)"]
    BOSS -- "Boss muere" --> VIC["VICTORY (+10,000 pts)"]
    W1 -- "jugador.salud <= 0" --> GO["GAME_OVER"]
    BOSS -- "jugador.salud <= 0" --> GO
    VIC --> SAVE["guardarRecordSiCalifica() -> GestorPersistencia -> highscores.dat"]
    GO --> SAVE
```

#### C. Descripción del control

##### 1. Especificación del control
El control del programa se centraliza en `CyberSpace2DGame` a través de tres mecanismos:
- **Máquina de estados (`GameState`):** Filtra qué entradas son válidas en cada pantalla y qué métodos de lógica y renderizado se ejecutan.
- **Control temporal del bucle (`delta`):** Garantiza que `update()` avance a 60 ticks/s independientemente de la velocidad de la CPU.
- **Control de concurrencia:** `enEjecucion`, `disparandoEspacio` y `solicitarNuke` son `volatile` para propagar cambios entre el EDT y `GameLoopThread`; el bloque `try-catch (Exception ex)` dentro de `while (enEjecucion)` impide que un error puntual mate el hilo gráfico.

##### 2. Restricciones de diseño del control
- Ningún listener de teclado o ratón debe modificar directamente `listaEnemigos` o `listaBalasEnemigas` (por eso la tecla `B` solo levanta `solicitarNuke = true`).
- El guardado de récords se protege con el flag `recordYaGuardado` para garantizar que el diálogo `JOptionPane` solo se abra una vez por partida finalizada.

---

### IV. Descripción del comportamiento

#### A. Estados del sistema

```mermaid
stateDiagram-v2
    [*] --> MENU
    MENU --> PLAYING : ENTER / Clic
    MENU --> HIGH_SCORES : H
    HIGH_SCORES --> MENU : ESC / ENTER / Clic

    PLAYING --> PAUSED : P
    PAUSED --> PLAYING : P
    PAUSED --> MENU : ESC

    PLAYING --> GAME_OVER : jugador.salud <= 0
    PLAYING --> VICTORY : BossEnemy destruido

    GAME_OVER --> PLAYING : ENTER / Clic
    GAME_OVER --> HIGH_SCORES : H
    GAME_OVER --> MENU : ESC / M

    VICTORY --> PLAYING : ENTER / Clic
    VICTORY --> HIGH_SCORES : H
    VICTORY --> MENU : ESC / M
```

#### B. Sucesos y acciones

| Suceso externo / interno | Acción del sistema |
|---|---|
| Inicio de la aplicación (`main`) | Crea `JFrame` 800×600, inicializa 90 estrellas, carga `highscores.dat` (o crea 5 récords por defecto si no existe) y arranca `GameLoopThread` en estado `MENU`. |
| Pulsar `ENTER` o clic en `MENU` / `GAME_OVER` / `VICTORY` | Reinicia puntuación, oleada, combos, banderas y colecciones; crea `Player` en `(381, 510)`; prepara Oleada 1 y cambia a `PLAYING`. |
| Pulsar/mantener `WASD` o Flechas en `PLAYING` | Activa las banderas de dirección en `Player`; `Player.update()` desplaza la nave `5.0` px/tick (`7.5` px/tick con Hipervelocidad) respetando márgenes. |
| Pulsar/mantener `ESPACIO` o clic en `PLAYING` | Activa `disparandoEspacio = true`; cada 10 ticks `Player.disparar()` añade 1 bala frontal o 3 balas en abanico a `listaBalasJugador`. |
| Pulsar `B` en `PLAYING` | Activa `solicitarNuke = true`; en el siguiente tick `detonarSuperBombaNuke()` consume 1 Nuke, limpia `listaBalasEnemigas`, hace 400 de daño a todos los enemigos y activa flash/shake. Si `cantidadNukes == 0`, muestra `"¡SIN BOMBAS NUKE [0]!"`. |
| Pulsar `P` en `PLAYING` / `PAUSED` | Alterna entre `PAUSED` (detiene lógica de combate y muestra superposición) y `PLAYING`. |
| Bala del jugador impacta con `Enemy` | Resta `bala.danio` (25) al enemigo, elimina la bala, crea 5 partículas de chispa y, si `enemigo.estaMuerto()`, ejecuta `destruirEnemigo()` y lo retira de `listaEnemigos`. |
| Bala enemiga impacta con `Player` | Llama a `jugador.recibirDanio(bala.danio)`: si hay `tiempoInvulnerable > 0` lo ignora; si hay `escudoActivo` reduce `tiempoEscudo` en 120 ticks y da 15 ticks de invulnerabilidad; si no, resta salud y da 35 ticks de invulnerabilidad. Elimina la bala y aplica `screenShake = 6`. |
| Colisión directa `Enemy` vs `Player` | Aplica 30 de daño al jugador y 50 al enemigo, `screenShake = 12` y 15 partículas naranjas. Evalúa muerte de ambos. |
| `Player` recoge un `PowerUp` | Ejecuta `p.aplicar(jugador)` (+25 HP, 600 ticks de escudo, 480 de triple, +1 Nuke o 480 de velocidad), muestra `FloatingText`, crea 12 partículas y elimina el ítem. |
| Muerte de un enemigo (`destruirEnemigo`) | Sube combo (hasta `x5`), suma `puntosBase * multiplicadorCombo`, lanza 18 partículas (60 en jefe), evalúa drop del 28% (100% en jefe) y, si era `BossEnemy`, dispara `activarVictoria()`. |
| `jugador.salud <= 0` | Cambia a `GAME_OVER`, genera explosión roja de 35 partículas, `screenShake = 15` y lanza el registro de récord. |
| Fin de oleada (1–9) | Espera 90 ticks (1.5 s), incrementa `oleadaActual` y llama a `prepararOleada()`. |
| Error de I/O o puntuación fuera de rango al guardar | `GestorPersistencia` lanza `PersistenciaException` o `PuntuacionInvalidaException`, que `CyberSpace2DGame` captura imprimiendo el aviso en `System.err` sin cerrar el juego. |

---

### V. Criterios de validación

#### A. Límites de rendimiento
- El juego debe mantener **60 ticks/s** sin tirones visibles incluso en la Fase 3 del Jefe Final (cuando coexisten espiral continua, anillos de 12 balas y decenas de partículas).
- El tamaño de `listaBalasJugador`, `listaBalasEnemigas`, `listaParticulas` y `listaTextosFlotantes` debe volver a `0` al vaciarse la pantalla, confirmando ausencia de fugas de memoria.
- No debe producirse ninguna `ConcurrentModificationException` al disparar, moverse y detonar la Nuke simultáneamente.

#### B. Clases de pruebas ejecutadas

| Área probada | Caso de prueba | Comportamiento verificado |
|---|---|---|
| **Movimiento y límites** | Mantener `WASD`/Flechas hacia los 4 bordes de la ventana | La nave se detiene en `x=12`, `x=750`, `y=45` (debajo del HUD) y `y=547`. |
| **Disparo y Power-Ups** | Mantener `ESPACIO` en modo normal y tras recoger `TIPO_TRIPLE` | Cadencia constante de 10 ticks; en modo triple salen 3 proyectiles y al expirar los 480 ticks vuelve al cañón simple. |
| **Escudo e invulnerabilidad** | Recibir impactos con escudo activo y sin escudo | Con escudo no baja `salud` y se descuentan 120 ticks de escudo; sin escudo baja `salud`, parpadea 35 ticks y no recibe daño repetido en ese lapso. |
| **Colisiones AABB** | Impacto bala-enemigo, bala-jugador y embestida directa | Se descuentan los HP exactos, se eliminan las balas implicadas y aparecen partículas y textos flotantes. |
| **Super Bomba Nuke (`[B]`)** | Pulsar `B` con cargas > 0 en mitad de una oleada y con cargas = 0 | Con cargas > 0 borra todas las balas enemigas y quita 400 HP a los enemigos sin congelar la pantalla; con 0 muestra aviso naranja. |
| **Oleadas y Jefe Final** | Completar oleadas 1–9 y reducir la vida de `BossEnemy` por debajo de 65% y 30% | Aumenta el número de enemigos (`6 + oleada*3`), aparece el Jefe en oleada 10 y cambia visualmente y en patrones de fuego en fases 1, 2 y 3. |
| **Persistencia y excepciones** | Borrar `highscores.dat`, guardar una nueva puntuación, probar archivo corrupto y límites `< 0` o `> 9999999` | Si no existe el archivo crea los 5 récords iniciales; al guardar mantiene orden descendente y máximo 5 registros; ante corrupción o rango inválido se lanza y captura `PersistenciaException` / `PuntuacionInvalidaException`. |

#### C. Respuesta esperada del SW
- Ante cualquier entrada válida, la transición de estado y el feedback visual ocurren en el siguiente tick (~16.6 ms).
- Si el usuario cancela o deja vacío el `JOptionPane` de nombre, el sistema asigna automáticamente `"Piloto_XXX"` (con número aleatorio de 100 a 999) y completa el guardado.
- Si `highscores.dat` falla al leerse al arrancar, `cargarTablaRecords()` captura `PersistenciaException`, informa por `System.err` y deja `listaRecords` vacía para que el juego siga siendo jugable.

#### D. Consideraciones especiales
- `highscores.dat` se lee y escribe en el directorio de trabajo desde el que se lance Java; si se ejecuta desde otra carpeta distinta, creará un archivo nuevo en esa ubicación.
- Al compilar desde terminal se debe usar `-encoding UTF-8` para conservar tildes y símbolos (`¡`, `×`, `➔`) en las cadenas del HUD y menús.

---

### VI. Bibliografía
- **Oracle Java SE Documentation:** paquetes `java.awt` (`Canvas`, `Graphics2D`, `BufferStrategy`, `Rectangle`, `AlphaComposite`), `javax.swing` (`JFrame`, `JOptionPane`), `java.io` (`Serializable`, `ObjectInputStream`, `ObjectOutputStream`) y `java.util` (`Vector`, `Collections`).
- **Norma IEEE Std 830-1998:** *IEEE Recommended Practice for Software Requirements Specifications* (estructura de referencia para el apartado ERS).
- **Guion de la asignatura:** *Documentación de programas* (fases del ciclo de vida, esquema ERS, Documento de Diseño y documentación de código fuente).
- **Herramientas utilizadas:** OpenJDK / Eclipse Temurin (`javac`, `java`, `jar`) y Eclipse IDE.

---

### VII. Apéndice — Glosario técnico del código

| Término | Significado en este proyecto |
|---|---|
| **AABB** | *Axis-Aligned Bounding Box*. Caja rectangular alineada a los ejes usada por `getBounds()` y `Rectangle.intersects()` para detectar colisiones. |
| **`AlphaComposite`** | Regla de composición de `Graphics2D` usada en `Particle` y `FloatingText` para desvanecer la opacidad (`alpha` de `1.0` a `0.0`). |
| **`BufferStrategy(3)`** | Triple búfer de `java.awt.Canvas` que dibuja en memoria antes de mostrar el fotograma con `bs.show()`, evitando parpadeos (*flickering*). |
| **Cooldown** | Contador de ticks (`cooldownDisparo`, `cooldownDisparo` en interceptor) que limita cada cuántos fotogramas se puede volver a disparar. |
| **Delta Time (`delta`)** | Fracción de ticks acumulados entre dos mediciones de `System.nanoTime()` para ejecutar `update()` exactamente a 60 Hz. |
| **EDT** | *Event Dispatch Thread*. Hilo de AWT/Swing donde se ejecutan `KeyAdapter` y `MouseAdapter`. |
| **Game Loop** | Bucle `while (enEjecucion)` de `CyberSpace2DGame.run()` que separa actualización lógica (`update`) y pintado (`render`). |
| **HUD** | *Heads-Up Display*. Barra superior (`renderHUD`) y barra del jefe (`dibujarBarraJefeHUD`) superpuestas sobre la partida. |
| **Paralaje** | Efecto de profundidad del fondo estelar (`Star`), donde las estrellas con mayor velocidad se dibujan con tamaño `2 px` y las lentas con `1 px`. |
| **Serialización binaria** | Conversión del `Vector<HighScoreRecord>` a flujo de bytes mediante `ObjectOutputStream` para guardarlo en `highscores.dat`. |
| **`volatile`** | Modificador de Java que asegura que un hilo vea inmediatamente el valor actualizado de una variable escrita por otro hilo (usado en `enEjecucion`, `disparandoEspacio` y `solicitarNuke`). |

---

## 3. Documento de Diseño

### 3.1. Estructuras de datos elegidas

| Estructura | Dónde se usa | Motivo técnico de la elección |
|---|---|---|
| **`Vector<T>`** (`listaEnemigos`, `listaBalasJugador`, `listaBalasEnemigas`, `listaParticulas`, `listaPowerUps`, `listaTextosFlotantes`, `listaEstrellas`, `listaRecords`) | `CyberSpace2DGame`, `GestorPersistencia` | Es una colección dinámica indexada de `java.util` cuyos métodos individuales (`add`, `get`, `remove`, `size`) están sincronizados. Combinada con bucles `for` indexados en `renderJuego()` y recorridos inversos en `update()`, permitió evitar `ConcurrentModificationException` sin añadir bloques `synchronized` manuales en cada recorrido. Además, `Vector` implementa `Serializable`, por lo que `listaRecords` se escribe directamente en `highscores.dat`. |
| **`enum GameState` y `enum Difficulty`** | `CyberSpace2DGame` | `GameState` modela los 6 estados del juego y `Difficulty` encapsula los 3 niveles (`NORMAL`, `DIFICIL`, `PESADILLA`) con sus multiplicadores y color asociado de forma segura en compilación. |
| **Arrays primitivos `int[]`** (`puntosX`, `puntosY`, `cascoX`, `cascoY`, etc.) | `Player`, `DroneEnemy`, `InterceptorEnemy`, `BossEnemy` | Requeridos directamente por `Graphics2D.fillPolygon` / `drawPolygon` para trazar las siluetas vectoriales de las naves. |
| **Clase interna estática `Star`** | `CyberSpace2DGame` | Agrupa los 5 campos primitivos de cada estrella (`x, y, velocidad, brillo, tam`) sin crear un archivo `.java` extra para una estructura usada solo en el fondo. |
| **Constantes `int` (`TIPO_SALUD`..`TIPO_VELOCIDAD`)** | `PowerUp` | Permiten elegir un tipo aleatorio directamente con `random.nextInt(5)` y ramificar con `switch (tipo)`. |

### 3.2. Algoritmos clave del código

#### 1. Bucle principal a paso fijo (`CyberSpace2DGame.run()`)
Se calcula el intervalo objetivo `ns = 1_000_000_000.0 / 60`. En cada iteración se mide `tiempoActual = System.nanoTime()`, se suma `(tiempoActual - tiempoAnterior) / ns` a `delta` y mientras `delta >= 1` se ejecuta `update()` y se resta `1`. Luego se ejecuta `render()` y `Thread.sleep(1)`. Así la física avanza igual en equipos rápidos o lentos, aunque el número de fotogramas dibujados varíe.

#### 2. Inteligencia artificial de los enemigos
- **`DroneEnemy.mover(Player)` (persecución vectorial):** Calcula el vector `(dx, dy)` desde su centro hasta el centro del jugador y su módulo `distancia = Math.hypot(dx, dy)`. Si `distancia > 2`, avanza `(dx / distancia) * velocidad` en X y `Math.max(0.6, (dy / distancia) * velocidad)` en Y (garantizando siempre descenso mínimo). Orienta el polígono con `Math.atan2(dy, dx) - Math.PI / 2`.
- **`InterceptorEnemy.mover()` y `disparar()` (patrullaje y tiro dirigido):** Desciende a velocidad `1.8` hasta `y = 90` y luego desciende lentamente (`0.25` px/tick) mientras patrulla horizontalmente rebotando en `x = 15` y `x = 800 - ancho - 15`. Cada `75` ticks (`cooldownDisparo`), normaliza el vector hacia el jugador y lanza dos balas paralelas desde sus cañones laterales a velocidad `4.2` (`danio = 12`).
- **`BossEnemy.mover()` y `disparar()` (máquina de 3 fases):** Evalúa `porcentajeSalud = (double) salud / saludMax`:
  - *Fase 1 (> 65%):* `velocidad = 1.4`, oscilación senoidal `y = 60 + Math.sin(tickAtaque * 0.03) * 12`. Cada 45 ticks dispara un abanico dirigido de 3 balas (`dispersion = 0.25`, `vel = 4.5`, `danio = 18`).
  - *Fase 2 (30%–65%):* `velocidad = 2.0`, amplitud vertical `24`. Cada 35 ticks dispara abanico dirigido de 3 balas (`dispersion = 0.3`) y cada 80 ticks un anillo circular de 10 balas (`vel = 3.5`, `danio = 14`).
  - *Fase 3 (≤ 30%, Overdrive):* `velocidad = 2.6`, amplitud vertical `36`. Cada 6 ticks incrementa `anguloEspiral += 0.35` y dispara una bala en espiral (`vel = 4.0`, `danio = 16`), combinado cada 60 ticks con un anillo de 12 balas (`vel = 4.0`, `danio = 14`).

#### 3. Detección de colisiones (`CyberSpace2DGame.comprobarColisiones()`)
Recorre las listas en orden inverso (`size() - 1` hacia `0`) para que `remove(i)` no desplace elementos aún pendientes de evaluar. Cada comprobación usa `a.getBounds().intersects(b.getBounds())`. Cuando una bala del jugador impacta con un enemigo se activa `balaImpacto = true` y se hace `break` en el bucle interior para que una sola bala no dañe a dos enemigos superpuestos en el mismo tick.

#### 4. Sistema de oleadas (`prepararOleada`, `actualizarSpawner`, `verificarProgresoJuego`)
- Oleadas 1–9: `enemigosRestantesOleada = 6 + oleada * 3`, `intervaloSpawn = Math.max(25, 65 - oleada * 4)`. Cuando `temporizadorSpawn <= 0`, genera un enemigo en `x ∈ [40, 740]`, `y = -45`, eligiendo `InterceptorEnemy` si `oleadaActual >= 2` y `random.nextDouble() < (0.25 + oleadaActual * 0.05)`.
- Al agotarse tanto `enemigosRestantesOleada` como `listaEnemigos`, espera 90 ticks (`temporizadorTransicionOleada`) y pasa a `oleadaActual + 1`. En `oleadaActual == 10` instancia directamente `BossEnemy`.

#### 5. Persistencia binaria (`GestorPersistencia`)
- `cargarRecords()`: si `highscores.dat` no existe, genera 5 marcas de referencia (`CYBER_ACE` 6000 hasta `RECRUIT` 800), las guarda y las devuelve. Si existe, lee el objeto con `ObjectInputStream`, comprueba `instanceof Vector<?>`, ordena con `Collections.sort()` (usando `HighScoreRecord.compareTo` en orden descendente) y recorta a `MAX_TOP_RECORDS = 5`.
- `registrarPuntuacion()`: valida `0 <= puntuacion <= 9999999` (lanzando `PuntuacionInvalidaException` si falla), inserta el nuevo `HighScoreRecord`, ordena, recorta a 5 y persiste con `guardarRecords()`.

### 3.3. Diagrama de clases

```mermaid
classDiagram
    class Canvas
    class Runnable {
        <<interface>>
        +run()
    }
    class Serializable {
        <<interface>>
    }
    class Comparable {
        <<interface>>
        +compareTo(T) int
    }
    class Exception

    class CyberSpace2DGame {
        +int ANCHO$
        +int ALTO$
        +int FPS$
        -GameState estadoActual
        -int puntuacion
        -int oleadaActual
        -int contadorCombo
        -int multiplicadorCombo
        -Player jugador
        -Vector~Enemy~ listaEnemigos
        -Vector~Bullet~ listaBalasJugador
        -Vector~Bullet~ listaBalasEnemigas
        -Vector~Particle~ listaParticulas
        -Vector~PowerUp~ listaPowerUps
        -Vector~FloatingText~ listaTextosFlotantes
        -Vector~HighScoreRecord~ listaRecords
        -volatile boolean enEjecucion
        -volatile boolean disparandoEspacio
        -volatile boolean solicitarNuke
        +start() void
        +stop() void
        +run() void
        -update() void
        -render() void
        -comprobarColisiones() void
        -detonarSuperBombaNuke() void
        +main(String[] args)$ void
    }

    class GameState {
        <<enumeration>>
        MENU
        PLAYING
        PAUSED
        GAME_OVER
        VICTORY
        HIGH_SCORES
    }

    class Player {
        +double x
        +double y
        +int ancho
        +int alto
        +int salud
        +double velocidad
        +boolean escudoActivo
        +boolean disparoTriple
        +boolean velocidadAumentada
        +int cantidadNukes
        +int tiempoInvulnerable
        +update(int, int) void
        +disparar(Vector~Bullet~) boolean
        +usarNuke() boolean
        +recibirDanio(int) void
        +curar(int) void
        +activarEscudo(int) void
        +activarDisparoTriple(int) void
        +activarVelocidad(int) void
        +dibujar(Graphics2D) void
        +getBounds() Rectangle
    }

    class Enemy {
        <<abstract>>
        #double x
        #double y
        #int ancho
        #int alto
        #double velocidad
        #int salud
        #int saludMax
        #int puntosOtorgados
        +mover(Player)* void
        +dibujar(Graphics2D)* void
        +disparar(Vector~Bullet~, Player) void
        +aplicarDificultad(...) void
        #onDificultadAplicada() void
        +recibirDanio(int) void
        +estaMuerto() boolean
        +estaFueraDePantalla(int, int) boolean
        +getBounds() Rectangle
        #dibujarBarraSalud(Graphics2D, int) void
    }

    class DroneEnemy {
        -double anguloRotacion
        +mover(Player) void
        +dibujar(Graphics2D) void
    }

    class InterceptorEnemy {
        -double direccionX
        -int cooldownDisparo
        -double temporizadorDisparo
        +mover(Player) void
        +disparar(Vector~Bullet~, Player) void
        +dibujar(Graphics2D) void
    }

    class BossEnemy {
        -double direccionX
        -int faseActual
        -int tickAtaque
        -double anguloEspiral
        +getFase() int
        +mover(Player) void
        +disparar(Vector~Bullet~, Player) void
        +dibujar(Graphics2D) void
        -dispararHaciaJugador(...) void
        -dispararAnilloCircular(...) void
        -dibujarBarraJefeHUD(Graphics2D) void
    }

    class Bullet {
        +double x
        +double y
        +double velX
        +double velY
        +boolean esDeEnemigo
        +int danio
        +Color colorPersonalizado
        +update() void
        +estaFueraDePantalla(int, int) boolean
        +dibujar(Graphics2D) void
        +getBounds() Rectangle
    }

    class PowerUp {
        +int TIPO_SALUD$
        +int TIPO_ESCUDO$
        +int TIPO_TRIPLE$
        +int TIPO_NUKE$
        +int TIPO_VELOCIDAD$
        +double x
        +double y
        +int tipo
        +update() void
        +aplicar(Player) void
        +getNombre() String
        +getColorPrimario() Color
        +dibujar(Graphics2D) void
        +getBounds() Rectangle
    }

    class Particle {
        +double x
        +double y
        +double velX
        +double velY
        +int tiempoVida
        +int vidaMax
        +Color color
        +update() void
        +estaMuerta() boolean
        +dibujar(Graphics2D) void
    }

    class FloatingText {
        +double x
        +double y
        +String texto
        +Color color
        +int tiempoVida
        +update() void
        +estaMuerto() boolean
        +dibujar(Graphics2D) void
    }

    class HighScoreRecord {
        +String nombre
        +int puntuacion
        +String fecha
        +compareTo(HighScoreRecord) int
        +toString() String
    }

    class GestorPersistencia {
        +String ARCHIVO_RECORDS$
        +int MAX_TOP_RECORDS$
        +cargarRecords()$ Vector~HighScoreRecord~
        +guardarRecords(Vector~HighScoreRecord~)$ void
        +registrarPuntuacion(Vector~HighScoreRecord~, String, int)$ boolean
    }

    class PersistenciaException
    class PuntuacionInvalidaException

    Canvas <|-- CyberSpace2DGame
    Runnable <|.. CyberSpace2DGame
    CyberSpace2DGame *-- GameState
    CyberSpace2DGame *-- Player
    CyberSpace2DGame o-- Enemy
    CyberSpace2DGame o-- Bullet
    CyberSpace2DGame o-- PowerUp
    CyberSpace2DGame o-- Particle
    CyberSpace2DGame o-- FloatingText
    CyberSpace2DGame o-- HighScoreRecord
    CyberSpace2DGame ..> GestorPersistencia

    Enemy <|-- DroneEnemy
    Enemy <|-- InterceptorEnemy
    Enemy <|-- BossEnemy

    Player ..> Bullet : crea
    InterceptorEnemy ..> Bullet : crea
    BossEnemy ..> Bullet : crea
    PowerUp ..> Player : modifica

    Serializable <|.. HighScoreRecord
    Comparable <|.. HighScoreRecord
    GestorPersistencia ..> HighScoreRecord
    GestorPersistencia ..> PersistenciaException : throws
    GestorPersistencia ..> PuntuacionInvalidaException : throws
    Exception <|-- PersistenciaException
    Exception <|-- PuntuacionInvalidaException
```

### 3.4. Diagrama de secuencia (evolución de un ciclo de combate y guardado)

```mermaid
sequenceDiagram
    participant EDT as Teclado / Ratón (EDT)
    participant Loop as CyberSpace2DGame (GameLoopThread)
    participant Jug as Player
    participant Enem as Enemy (BossEnemy)
    participant Pers as GestorPersistencia

    EDT->>Loop: keyPressed(ESPACIO) -> disparandoEspacio = true
    Loop->>Jug: update(800, 600) y disparar(listaBalasJugador)
    Loop->>Enem: mover(jugador) y disparar(listaBalasEnemigas, jugador)
    Loop->>Loop: comprobarColisiones() (AABB intersects)
    Loop->>Enem: recibirDanio(25)
    Enem-->>Loop: estaMuerto() == true
    Loop->>Loop: destruirEnemigo() -> activarVictoria() (+10,000 pts)
    Loop->>Pers: registrarPuntuacion(listaRecords, nombre, puntuacion)
    Pers-->>Loop: ordena Top 5 y serializa en highscores.dat
```

### 3.5. Resumen por clase

| Clase | Entradas principales | Salidas principales | Responsabilidad exacta |
|---|---|---|---|
| `CyberSpace2DGame` | Eventos de teclado/ratón (`KeyEvent`, `MouseEvent`) y registros de `GestorPersistencia` | Fotogramas en `Canvas` (`BufferStrategy`) y llamadas de guardado a disco | Coordinar el `GameLoopThread` a 60 FPS, la máquina de estados `GameState`, las colecciones activas, las colisiones AABB, el spawner y el renderizado del HUD y menús. |
| `Player` | Banderas de dirección, límites `(ANCHO, ALTO)`, daño recibido y efectos de `PowerUp` | Proyectiles añadidos a `listaBalasJugador`, caja AABB (`Rectangle`) y dibujo en `Graphics2D` | Mantener el estado de la nave del jugador (posición, salud, invulnerabilidad, escudo, disparo triple, velocidad y Nukes) y su renderizado vectorial. |
| `Enemy` *(abstracta)* | Posición/parámetros base, daño recibido y referencia a `Player` | Estado de vida (`estaMuerto`), límites AABB (`getBounds`), puntos otorgados y barra de salud base | Definir los atributos protegidos y el contrato común (`mover`, `dibujar`, `disparar`) para cualquier enemigo. |
| `DroneEnemy` | Coordenadas iniciales `(x, y)` y posición actual de `Player` | Nueva posición `(x, y)`, `anguloRotacion` y rombo neón dibujado | Implementar un enemigo rápido de persecución vectorial directa sin armas a distancia. |
| `InterceptorEnemy` | Coordenadas iniciales `(x, y)`, referencia a `Player` y `listaBalasEnemigas` | Proyectiles dobles dirigidos añadidos a `listaBalasEnemigas` y dibujo de la nave | Implementar un enemigo de patrullaje lateral que dispara ráfagas dobles periódicas. |
| `BossEnemy` | Coordenadas iniciales `(x, y)`, referencia a `Player` y `listaBalasEnemigas` | Patrones balísticos según fase (1–3), dibujo de nave nodriza y barra de vida en el HUD | Gestionar el combate final de la oleada 10 con 1000 HP y transición automática entre 3 fases. |
| `Bullet` | Posición, vector velocidad `(velX, velY)`, bando (`esDeEnemigo`), daño y color | Nueva posición, bandera `estaFueraDePantalla`, hitbox `Rectangle` y trazado gráfico | Modelar proyectiles rectos o angulados tanto del jugador como de los enemigos. |
| `PowerUp` | Coordenadas `(x, y)` y entero `tipo` (0–4) | Modificación del estado de `Player` al ejecutarse `aplicar(jugador)` y representación visual | Representar los ítems dropeables que otorgan salud, escudo, disparo triple, Nuke o hipervelocidad. |
| `Particle` | Posición, velocidad `(velX, velY)`, duración, color y tamaño | Cuadro dibujado con opacidad decreciente y bandera `estaMuerta()` | Simular chispas y explosiones con desaceleración por fricción (`0.96`) y desvanecimiento alpha. |
| `FloatingText` | Posición, cadena `texto`, color, duración y tamaño de fuente | Texto ascendente con sombra y opacidad decreciente, y bandera `estaMuerto()` | Mostrar feedback numérico y alertas breves en pantalla sin bloquear el juego. |
| `HighScoreRecord` | `nombre`, `puntuacion` y `fecha` opcional | Comparación descendente (`compareTo`), cadena formateada y objeto serializable | Modelar una entrada del Top 5 lista para ordenarse y guardarse en binario. |
| `GestorPersistencia` | `Vector<HighScoreRecord>`, `nombre`, `puntuacion` y archivo `highscores.dat` | `Vector<HighScoreRecord>` ordenado (máx. 5), booleano `calificadoEnTop` y archivo binario en disco | Centralizar la carga, validación de rango, ordenación, recorte al Top 5 y serialización binaria. |
| `PersistenciaException` | Mensaje de error y causa (`Throwable`) opcional | Excepción verificada propagada al motor | Señalar fallos de lectura, escritura o formato inválido en `highscores.dat`. |
| `PuntuacionInvalidaException` | Mensaje de error y causa (`Throwable`) opcional | Excepción verificada propagada al motor | Señalar puntuaciones fuera del rango permitido (`< 0` o `> 9,999,999`). |

---

## 4. Documentación del código fuente

Todos los archivos de `src/com/cursojava/juego/` están comentados con **Javadoc** sobrio orientado a explicar el *por qué* de las decisiones técnicas (no comentarios redundantes):

- **Cabeceras de clase:** Describen la responsabilidad exacta de cada una de las 14 clases y su papel dentro de la arquitectura.
- **Concurrencia y bucle principal (`CyberSpace2DGame.java`):** Documenta el uso de `volatile` entre el EDT y `GameLoopThread`, la razón de los recorridos inversos en `comprobarColisiones()`, los bucles indexados en `renderJuego()` y el hilo auxiliar de `guardarRecordSiCalifica()`.
- **Mecánicas y límites (`Player.java`, `Enemy.java`, `DroneEnemy.java`, `InterceptorEnemy.java`, `BossEnemy.java`):** Explica el margen superior del HUD (`y > 45`), el desgaste del escudo (120 ticks) e invulnerabilidad (15/35 ticks), el descenso mínimo de `DroneEnemy`, las 3 fases del jefe y el aislamiento de transformaciones en `Graphics2D.create()`.
- **Entidades, efectos y persistencia (`Bullet.java`, `PowerUp.java`, `Particle.java`, `FloatingText.java`, `HighScoreRecord.java`, `GestorPersistencia.java`, `PersistenciaException.java`, `PuntuacionInvalidaException.java`):** Documenta las dimensiones de hitbox, la restauración de `AlphaComposite`, el orden descendente de `compareTo()` y las condiciones de lanzamiento de las excepciones verificadas (`@throws`).

