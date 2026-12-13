package com.lesdny.miniproyecto3bloquesmemoria.persistencia;

import com.lesdny.miniproyecto3bloquesmemoria.modelo.PartidaGuardada;

import java.io.*;
import java.nio.file.*;

public class GestorArchivo {
    public static final Path ARCHIVO = Paths.get("partida.dat");

    public static void guardar(PartidaGuardada p) throws IOException {
        // Se escribe primero en un temporal para no dañar el guardado anterior si algo falla
        Path tmp = Paths.get("partida.dat.tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(tmp))) {
            out.writeObject(p);
        }
        Files.move(tmp, ARCHIVO, StandardCopyOption.REPLACE_EXISTING);
    }

    public static PartidaGuardada cargar() throws IOException, ClassNotFoundException {
        if (!Files.exists(ARCHIVO)) {
            throw new FileNotFoundException("No hay una partida guardada");
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(ARCHIVO))) {
            Object o = in.readObject();
            if (o instanceof PartidaGuardada p) {
                return p;
            }
            throw new InvalidObjectException("El archivo no contiene una partida válida");
        }
    }
}