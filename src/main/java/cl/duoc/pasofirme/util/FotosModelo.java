package cl.duoc.pasofirme.util;

import cl.duoc.pasofirme.model.ZapatillaNormal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class FotosModelo {
    private static final String[] EXTENSIONES = {".jpg", ".jpeg", ".png"};

    private FotosModelo() {
    }

    public static Path carpetaDelTipo(String tipo) {
        String nombre = ZapatillaNormal.TIPO.equals(tipo) ? "normales" : "deportivas";
        return RutasApp.carpetaMedia().resolve(nombre);
    }

    public static List<Path> delModelo(String tipo, String marca, String modelo) {
        String nombre = marca + " - " + modelo;
        Path carpeta = carpetaDelTipo(tipo);
        List<Path> fotos = new ArrayList<>(listarImagenes(carpeta.resolve(nombre)));
        if (fotos.isEmpty()) {
            for (String extension : EXTENSIONES) {
                Path archivo = carpeta.resolve(nombre + extension);
                if (Files.isRegularFile(archivo)) {
                    fotos.add(archivo);
                    break;
                }
            }
        }
        return fotos;
    }

    public static Path principal(String tipo, String marca, String modelo) {
        List<Path> fotos = delModelo(tipo, marca, modelo);
        return fotos.isEmpty() ? null : fotos.get(0);
    }

    public static List<Path> listarImagenes(Path carpeta) {
        if (!Files.isDirectory(carpeta)) {
            return List.of();
        }
        try (Stream<Path> contenido = Files.list(carpeta)) {
            return contenido.filter(Files::isRegularFile).filter(FotosModelo::esImagen).sorted().toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    public static boolean esImagen(Path archivo) {
        String nombre = archivo.getFileName().toString().toLowerCase(Locale.ROOT);
        for (String extension : EXTENSIONES) {
            if (nombre.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }
}
