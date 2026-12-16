package cl.duoc.pasofirme.util;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class RutasApp {
    public static final String NOMBRE_BD = "pasofirme.db";
    public static final String NOMBRE_CARPETA_MEDIA = "media";

    private static Path carpetaBase;

    private RutasApp() {
    }

    public static synchronized Path carpetaBase() {
        if (carpetaBase == null) {
            carpetaBase = resolverCarpetaBase();
        }
        return carpetaBase;
    }

    public static Path archivoBD() {
        return carpetaBase().resolve(NOMBRE_BD);
    }

    public static Path carpetaMedia() {
        return carpetaBase().resolve(NOMBRE_CARPETA_MEDIA);
    }

    private static Path resolverCarpetaBase() {
        try {
            Path origen = Paths.get(RutasApp.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(origen) && origen.toString().endsWith(".jar")) {
                return origen.getParent();
            }
        } catch (URISyntaxException | SecurityException | NullPointerException e) {
            System.err.println("No se pudo ubicar el .jar, se usa la carpeta actual: " + e.getMessage());
        }
        return Paths.get(System.getProperty("user.dir")).toAbsolutePath();
    }
}
