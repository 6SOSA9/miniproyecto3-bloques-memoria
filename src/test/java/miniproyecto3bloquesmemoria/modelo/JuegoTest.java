package miniproyecto3bloquesmemoria.modelo;

import com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego;
import com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel;
import com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class JuegoTest {

    // ---- Ayudas (el tablero es aleatorio, así que buscamos las posiciones) ----

    private int[] parejaIgual(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j) {
        for (int a = 0; a < j.getNivel().bloques(); a++)
            for (int b = a + 1; b < j.getNivel().bloques(); b++)
                if (!j.encontrado(a) && !j.encontrado(b) && j.simbolo(a).equals(j.simbolo(b)))
                    return new int[]{a, b};
        throw new IllegalStateException("No quedan parejas");
    }

    private int[] parejaDistinta(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j) {
        for (int a = 0; a < j.getNivel().bloques(); a++)
            for (int b = a + 1; b < j.getNivel().bloques(); b++)
                if (!j.encontrado(a) && !j.encontrado(b) && !j.simbolo(a).equals(j.simbolo(b)))
                    return new int[]{a, b};
        throw new IllegalStateException("No hay dos distintos");
    }

    // ---- P01: parejas y niveles ----

    @Test
    void cadaSimboloApareceDosVecesEnCadaNivel() {
        for (com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel n : com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.values()) {
            com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(n);
            for (int i = 0; i < n.bloques(); i++) {
                int veces = 0;
                for (int k = 0; k < n.bloques(); k++)
                    if (j.simbolo(i).equals(j.simbolo(k))) veces++;
                assertEquals(2, veces, "Símbolo repetido mal en " + n);
            }
        }
    }

    @Test
    void sePuedeCompletarCadaTablero() {
        for (com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel n : com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.values()) {
            com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(n);
            while (!j.terminado()) {
                int[] p = parejaIgual(j);
                assertEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.PRIMERO, j.seleccionar(p[0]));
                assertEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.PAREJA, j.seleccionar(p[1]));
            }
            assertEquals(n.parejas(), j.parejasEncontradas());
            assertEquals(n.parejas(), j.getIntentos());
        }
    }

    @Test
    void dosSimbolosIgualesSonPareja() {
        com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.FACIL);
        int[] p = parejaIgual(j);
        j.seleccionar(p[0]);
        assertEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.PAREJA, j.seleccionar(p[1]));
        assertEquals(1, j.parejasEncontradas());
        assertEquals(1, j.getIntentos());
    }

    @Test
    void dosSimbolosDistintosNoSonPareja() {
        com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.FACIL);
        int[] p = parejaDistinta(j);
        j.seleccionar(p[0]);
        assertEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.NO_PAREJA, j.seleccionar(p[1]));
        assertEquals(0, j.parejasEncontradas());
        assertEquals(1, j.getIntentos());
    }

    @Test
    void clicRepetidoSobreElMismoBloqueSeIgnora() {
        com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.FACIL);
        assertEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.PRIMERO, j.seleccionar(0));
        assertEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.IGNORADO, j.seleccionar(0));
        assertEquals(0, j.getIntentos());
    }

    @Test
    void bloqueYaEmparejadoSeIgnora() {
        com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.FACIL);
        int[] p = parejaIgual(j);
        j.seleccionar(p[0]);
        j.seleccionar(p[1]);
        assertEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.IGNORADO, j.seleccionar(p[0]));
        assertEquals(1, j.getIntentos());
    }

    @Test
    void tercerClicDuranteLaPausaSeIgnora() {
        com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.FACIL);
        int[] p = parejaDistinta(j);
        j.seleccionar(p[0]);
        j.seleccionar(p[1]);                       // inicia la pausa
        int otro = 0;
        while (otro == p[0] || otro == p[1]) otro++;
        assertEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.IGNORADO, j.seleccionar(otro));
        assertEquals(1, j.getIntentos());
        j.ocultarFallo();                          // termina la pausa
        assertNotEquals(com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego.Resultado.IGNORADO, j.seleccionar(otro));
    }

    @Test
    void guardarSoloEstaPermitidoEntreIntentos() {
        com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.FACIL);
        assertTrue(j.puedeGuardar());
        int[] p = parejaDistinta(j);
        j.seleccionar(p[0]);
        assertFalse(j.puedeGuardar());             // selección pendiente
        j.seleccionar(p[1]);
        assertFalse(j.puedeGuardar());             // pausa
        j.ocultarFallo();
        assertTrue(j.puedeGuardar());
    }

    // ---- P02: serialización (round-trip en memoria) ----

    @Test
    void laPartidaSeSerializaYSeRecuperaIgual() throws Exception {
        com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego j = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.INTERMEDIO);
        int[] p = parejaIgual(j);
        j.seleccionar(p[0]);
        j.seleccionar(p[1]);

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(j.aPartida());
        }
        Object leido;
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            leido = in.readObject();
        }
        assertInstanceOf(com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada.class, leido);

        com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego r = new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego((com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada) leido);
        assertEquals(j.getNivel(), r.getNivel());
        assertEquals(j.getIntentos(), r.getIntentos());
        assertEquals(j.parejasEncontradas(), r.parejasEncontradas());
        for (int i = 0; i < j.getNivel().bloques(); i++) {
            assertEquals(j.simbolo(i), r.simbolo(i));
            assertEquals(j.encontrado(i), r.encontrado(i));
        }
    }

    // ---- P03: validación de estados inválidos ----

    @Test
    void estadoConTamanoIncorrectoSeRechaza() {
        com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada p = new com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.FACIL, new String[]{"★"}, new boolean[8], 0);
        assertThrows(IllegalArgumentException.class, () -> new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(p));
    }

    @Test
    void simboloSinParejaSeRechaza() {
        String[] s = {"a", "a", "b", "b", "c", "c", "d", "e"};
        com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada p = new com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada(com.lesdny.miniproyecto3bloquesmemoria.modelo.Nivel.FACIL, s, new boolean[8], 0);
        assertThrows(IllegalArgumentException.class, () -> new com.lesdny.miniproyecto3bloquesmemoria.modelo.Juego(p));
    }

    @Test
    void intentosNegativosSeRechazan() {
        String[] s = {"a", "a", "b", "b", "c", "c", "d", "d"};
        com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada p = new PartidaGuardada(Nivel.FACIL, s, new boolean[8], -1);
        assertThrows(IllegalArgumentException.class, () -> new Juego(p));
    }
}