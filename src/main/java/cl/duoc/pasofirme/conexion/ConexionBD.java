package cl.duoc.pasofirme.conexion;

import cl.duoc.pasofirme.util.RutasApp;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ConexionBD {
    private static final String DRIVER = "org.sqlite.JDBC";
    private static final String URL = "jdbc:sqlite:" + RutasApp.archivoBD();
    private static final String USUARIO = "";
    private static final String CLAVE = "";
    private static final String SCRIPT_ESQUEMA = "/cl/duoc/pasofirme/db/pasofirme_sqlite.sql";

    private static boolean esquemaCreado = false;

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        cargarDriver();
        Connection conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
        try {
            activarClavesForaneas(conexion);
            crearEsquemaSiNoExiste(conexion);
            return conexion;
        } catch (SQLException e) {
            cerrar(conexion);
            throw e;
        }
    }

    public static void cerrar(AutoCloseable... recursos) {
        for (AutoCloseable recurso : recursos) {
            if (recurso != null) {
                try {
                    recurso.close();
                } catch (Exception e) {
                    System.err.println("No se pudo cerrar un recurso: " + e.getMessage());
                }
            }
        }
    }

    private static void cargarDriver() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver de SQLite. Revisa la dependencia sqlite-jdbc del pom.xml.", e);
        }
    }

    private static void activarClavesForaneas(Connection conexion) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement("PRAGMA foreign_keys = ON")) {
            ps.execute();
        }
    }

    private static synchronized void crearEsquemaSiNoExiste(Connection conexion) throws SQLException {
        if (esquemaCreado) {
            return;
        }
        for (String sentencia : leerScript().split(";")) {
            if (!sentencia.isBlank()) {
                try (PreparedStatement ps = conexion.prepareStatement(sentencia.trim())) {
                    ps.execute();
                }
            }
        }
        esquemaCreado = true;
    }

    private static String leerScript() throws SQLException {
        try (InputStream in = ConexionBD.class.getResourceAsStream(SCRIPT_ESQUEMA)) {
            if (in == null) {
                throw new SQLException("No se encontró el script " + SCRIPT_ESQUEMA);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el script " + SCRIPT_ESQUEMA, e);
        }
    }
}
