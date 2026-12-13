package miniproyecto3bloquesmemoria.persistencia;

import miniproyecto3bloquesmemoria.modelo.PartidaGuardada;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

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