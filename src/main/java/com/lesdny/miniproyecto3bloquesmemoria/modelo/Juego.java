package com.lesdny.miniproyecto3bloquesmemoria.modelo;

import java.util.*;

public class Juego {
    public enum Resultado { IGNORADO, PRIMERO, PAREJA, NO_PAREJA }

    private static final String[] SIMBOLOS =
            {"★","♥","♣","♦","☀","☂","♫","⚑","✿","☎","⚓","✈"};

    private final Nivel nivel;
    private final String[] simbolos;
    private final boolean[] encontrados;
    private int intentos, primero = -1, segundo = -1;
    private boolean bloqueado;

    public Juego(Nivel nivel) {
        this.nivel = nivel;
        List<String> lista = new ArrayList<>();
        for (int i = 0; i < nivel.parejas(); i++) {
            lista.add(SIMBOLOS[i]);
            lista.add(SIMBOLOS[i]);
        }
        Collections.shuffle(lista);
        simbolos = lista.toArray(new String[0]);
        encontrados = new boolean[nivel.bloques()];
    }

    // Reconstruye desde un guardado, validando el estado
    public Juego(PartidaGuardada p) {
        if (p.nivel == null || p.simbolos == null || p.encontrados == null
                || p.simbolos.length != p.nivel.bloques()
                || p.encontrados.length != p.nivel.bloques() || p.intentos < 0)
            throw new IllegalArgumentException("Estado inválido");

        Map<String, Integer> cuenta = new HashMap<>();
        for (String s : p.simbolos) {
            if (s == null) throw new IllegalArgumentException("Símbolo nulo");
            cuenta.merge(s, 1, Integer::sum);
        }
        for (int c : cuenta.values())
            if (c != 2) throw new IllegalArgumentException("Símbolo sin pareja");

        // Cada bloque encontrado debe tener su pareja también encontrada
        for (int i = 0; i < p.encontrados.length; i++) {
            if (!p.encontrados[i]) continue;
            boolean parejaOk = false;
            for (int j = 0; j < p.simbolos.length; j++)
                if (j != i && p.simbolos[j].equals(p.simbolos[i]) && p.encontrados[j]) parejaOk = true;
            if (!parejaOk) throw new IllegalArgumentException("Pareja incompleta");
        }

        nivel = p.nivel;
        simbolos = p.simbolos.clone();
        encontrados = p.encontrados.clone();
        intentos = p.intentos;
    }

    public Resultado seleccionar(int i) {
        if (bloqueado || encontrados[i] || i == primero) return Resultado.IGNORADO;
        if (primero == -1) { primero = i; return Resultado.PRIMERO; }
        segundo = i;
        intentos++;
        if (simbolos[primero].equals(simbolos[segundo])) {
            encontrados[primero] = encontrados[segundo] = true;
            primero = segundo = -1;
            return Resultado.PAREJA;
        }
        bloqueado = true;   // pausa: ignora clics
        return Resultado.NO_PAREJA;
    }

    public int[] ocultarFallo() {   // llamar al terminar la pausa de 1 s
        int[] par = {primero, segundo};
        primero = segundo = -1;
        bloqueado = false;
        return par;
    }

    public boolean puedeGuardar() { return !bloqueado && primero == -1 && !terminado(); }
    public boolean terminado() { return parejasEncontradas() == nivel.parejas(); }
    public int parejasEncontradas() { int n = 0; for (boolean b : encontrados) if (b) n++; return n / 2; }
    public int getIntentos() { return intentos; }
    public Nivel getNivel() { return nivel; }
    public String simbolo(int i) { return simbolos[i]; }
    public boolean encontrado(int i) { return encontrados[i]; }

    public PartidaGuardada aPartida() {
        return new PartidaGuardada(nivel, simbolos.clone(), encontrados.clone(), intentos);
    }
}