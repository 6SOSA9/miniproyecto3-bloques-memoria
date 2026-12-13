package com.lesdny.miniproyecto3bloquesmemoria.modelo;

import java.io.Serializable;

public class PartidaGuardada implements Serializable {
    private static final long serialVersionUID = 1L;

    public final Nivel nivel;
    public final String[] simbolos;      // símbolo en cada posición
    public final boolean[] encontrados;  // posiciones ya emparejadas
    public final int intentos;

    public PartidaGuardada(Nivel n, String[] s, boolean[] e, int i) {
        nivel = n; simbolos = s; encontrados = e; intentos = i;
    }
}