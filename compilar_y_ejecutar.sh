#!/bin/bash
cd "$(dirname "$0")"
echo "==================================================="
echo "  Compilador CyberSpace 2D: Rogue Engine (macOS)"
echo "==================================================="
echo ""

if ! command -v javac &> /dev/null; then
    echo "[ERROR] No se encontró el compilador 'javac'."
    echo "Por favor instala JDK desde https://adoptium.net o ejecuta: brew install openjdk"
    exit 1
fi

mkdir -p bin
echo "[*] Compilando clases Java con codificación UTF-8..."
javac -encoding UTF-8 -d bin src/com/cursojava/juego/*.java

if [ $? -eq 0 ]; then
    echo "[OK] Compilación exitosa en la carpeta 'bin'."
    echo "[*] Empaquetando JAR ejecutable..."
    jar cfe CyberSpace2D.jar com.cursojava.juego.CyberSpace2DGame -C bin .
    echo "[OK] CyberSpace2D.jar generado con éxito."
    echo "[*] Lanzando juego a 60 FPS..."
    java -cp bin com.cursojava.juego.CyberSpace2DGame
else
    echo "[ERROR] Falló la compilación. Revisa los errores."
    exit 1
fi
