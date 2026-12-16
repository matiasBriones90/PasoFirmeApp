package cl.duoc.pasofirme.util;

import javafx.scene.image.Image;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public final class ImagenUtil {
    private ImagenUtil() {
    }

    public static byte[] leer(File archivo) throws IOException {
        if (archivo == null || !archivo.isFile()) {
            throw new IOException("No se encontró el archivo de la imagen.");
        }
        return Files.readAllBytes(archivo.toPath());
    }

    public static Image crear(byte[] datos, double ancho, double alto) {
        if (datos == null || datos.length == 0) {
            return null;
        }
        return new Image(new ByteArrayInputStream(datos), ancho, alto, true, true);
    }
}
