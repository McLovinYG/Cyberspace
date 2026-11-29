#!/bin/bash
cd "$(dirname "$0")"
if [ -f "CyberSpace2D.jar" ]; then
    java -jar CyberSpace2D.jar
else
    java -cp bin com.cursojava.juego.CyberSpace2DGame
fi
