package com.lesdny.miniproyecto3bloquesmemoria.modelo;

public enum Nivel {
    FACIL(2, 4), INTERMEDIO(4, 4), AVANZADO(4, 6);

    public final int filas, columnas;

    Nivel(int f, int c) { filas = f; columnas = c; }

    public int bloques() { return filas * columnas; }
    public int parejas() { return bloques() / 2; }
}