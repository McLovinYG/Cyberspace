# 🚀 CyberSpace 2D: Rogue Engine - Guía para macOS

Este proyecto ha sido transferido y configurado específicamente para ejecutarse de forma nativa en tu **MacBook (macOS)**.

---

## 📁 Ubicaciones del Proyecto en tu Mac
El proyecto se encuentra disponible en dos ubicaciones de fácil acceso:
1. **Escritorio**: `~/Desktop/CyberSpace2D_Corregido_Mejorado/`
2. **Descargas**: `~/Downloads/CyberSpace2D_Corregido_Mejorado/`

---

## ☕ 1. Requisito: Instalar Java (JDK) en tu MacBook
Si aún no tienes Java instalado en la partición de macOS:

### Opción A (Recomendada y más rápida):
1. Entra en: **[https://adoptium.net/temurin/releases/](https://adoptium.net/temurin/releases/)**
2. Descarga el paquete instalador `.pkg` para macOS (selecciona **macOS x64** si tu MacBook tiene procesador Intel, o **macOS aarch64** si tiene procesador Apple Silicon M1/M2/M3).
3. Abre el archivo `.pkg` descargado y sigue el asistente de instalación.

### Opción B (Si tienes Homebrew instalado):
Abre la Terminal de macOS y ejecuta:
```bash
brew install openjdk
```

---

## 🎮 2. Cómo Ejecutar el Juego en tu Mac

Tienes 3 formas sencillas de jugar:

### Método 1: Doble Clic en el Archivo JAR (El más cómodo)
- En la carpeta del proyecto, haz **doble clic** sobre el archivo **`CyberSpace2D.jar`**.
- El juego se abrirá inmediatamente en su ventana nativa a 60 FPS.

### Método 2: Doble Clic en el Lanzador de macOS
- Haz **doble clic** sobre el archivo **`CyberSpace2D.command`**.
- Se abrirá la Terminal, comprobará el entorno y lanzará el videojuego de forma automática.

### Método 3: Desde la Terminal
Abre la Terminal y escribe:
```bash
cd ~/Desktop/CyberSpace2D_Corregido_Mejorado
./ejecutar.sh
```
*(O `./compilar_y_ejecutar.sh` si deseas recompilar desde el código fuente).*

---

## 🛠️ 3. Si usas Eclipse en macOS
1. Abre **Eclipse IDE** en tu Mac.
2. Ve a **File** ➔ **Import...** ➔ **General** ➔ **Existing Projects into Workspace**.
3. Selecciona la carpeta `CyberSpace2D_Corregido_Mejorado` de tu Escritorio o Descargas.
4. Haz clic derecho sobre `src/com/cursojava/juego/CyberSpace2DGame.java` ➔ **Run As** ➔ **Java Application**.

---

## 🕹️ 4. Controles del Juego

| Tecla / Acción | Función |
|---|---|
| **W, A, S, D** o **Flechas** | Maniobras de vuelo de la nave |
| **ESPACIO** o **Clic Izquierdo** | Disparo láser continuo (frontal o triple) |
| **B** | **Super Bomba Nuke de área** *(limpia proyectiles hostiles e inflige 400 de daño masivo)* |
| **P** | Pausar / Reanudar el combate |
| **ENTER** | Iniciar partida / Reintentar tras Game Over o Victoria |
| **H** | Visualizar tabla de récords (Top 5 en `highscores.dat`) |
| **ESC** | Menú principal |
