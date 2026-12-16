package cl.duoc.pasofirme.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;

import java.util.Optional;

public final class Alertas {
    private static final String HOJA_ESTILOS = "/cl/duoc/pasofirme/css/pasofirme.css";

    private Alertas() {
    }

    public static void informacion(Window duenio, String titulo, String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, duenio, titulo, mensaje);
    }

    public static void advertencia(Window duenio, String titulo, String mensaje) {
        mostrar(Alert.AlertType.WARNING, duenio, titulo, mensaje);
    }

    public static void error(Window duenio, String titulo, String mensaje) {
        mostrar(Alert.AlertType.ERROR, duenio, titulo, mensaje);
    }

    public static boolean confirmar(Window duenio, String titulo, String mensaje, String textoAceptar) {
        Alert alerta = crear(Alert.AlertType.CONFIRMATION, duenio, titulo, mensaje);
        ButtonType aceptar = new ButtonType(textoAceptar, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        alerta.getButtonTypes().setAll(aceptar, cancelar);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == aceptar;
    }

    private static void mostrar(Alert.AlertType tipo, Window duenio, String titulo, String mensaje) {
        crear(tipo, duenio, titulo, mensaje).showAndWait();
    }

    private static Alert crear(Alert.AlertType tipo, Window duenio, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        if (duenio != null) {
            alerta.initOwner(duenio);
        }
        alerta.setTitle("PasoFirme");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        DialogPane panel = alerta.getDialogPane();
        panel.getStylesheets().add(Alertas.class.getResource(HOJA_ESTILOS).toExternalForm());
        panel.getStyleClass().add("alerta");
        return alerta;
    }
}
