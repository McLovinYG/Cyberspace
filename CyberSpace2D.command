#!/bin/bash
cd "$(dirname "$0")"
echo "==================================================="
echo "  Lanzador CyberSpace 2D: Rogue Engine (macOS)"
echo "==================================================="
echo ""

if ! command -v java &> /dev/null; then
    echo "[AVISO] No se detectó Java instalado en tu macOS."
    echo ""
    echo "Para instalar Java en tu MacBook:"
    echo "  Opción 1 (Recomendada): Descarga e instala Temurin JDK desde:"
    echo "          https://adoptium.net/temurin/releases/"
    echo "  Opción 2: Desde la terminal ejecuta: brew install openjdk"
    echo ""
    read -p "Presiona Enter para cerrar..."
    exit 1
fi

echo "[*] Iniciando CyberSpace 2D a 60 FPS..."
if [ -f "CyberSpace2D.jar" ]; then
    java -jar CyberSpace2D.jar
else
    java -cp bin com.cursojava.juego.CyberSpace2DGame
fi
