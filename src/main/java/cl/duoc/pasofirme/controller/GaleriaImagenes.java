package cl.duoc.pasofirme.controller;

import cl.duoc.pasofirme.model.ZapatillaDeportiva;
import cl.duoc.pasofirme.model.ZapatillaNormal;
import cl.duoc.pasofirme.util.FotosModelo;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

public class GaleriaImagenes {
    public record Seleccion(File archivo, String tipo, String marca, String modelo) {
    }

    private static final double ANCHO_FOTO = 236;
    private static final double ALTO_FOTO = 148;

    private final Path carpetaMedia;
    private final TilePane mosaico = new TilePane();
    private Path carpetaActual;
    private final Label lblElegida = new Label("Elige una imagen");
    private final Button btnUsar = new Button("Usar esta imagen");
    private Stage ventana;
    private VBox tarjetaElegida;
    private Path archivoElegido;
    private String tipoActual;
    private Seleccion resultado;

    public GaleriaImagenes(Path carpetaMedia) {
        this.carpetaMedia = carpetaMedia;
    }

    public Optional<Seleccion> mostrar(Window duenio, String tipoInicial) {
        ventana = new Stage();
        ventana.initOwner(duenio);
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle("Galería de zapatillas");

        Label titulo = new Label("Galería de zapatillas");
        titulo.getStyleClass().add("galeria-titulo");
        Label subtitulo = new Label("Imágenes de la carpeta media. Haz clic para elegir o doble clic para usarla.");
        subtitulo.getStyleClass().add("galeria-subtitulo");
        VBox textos = new VBox(4, titulo, subtitulo);

        ToggleGroup grupo = new ToggleGroup();
        ToggleButton btnNormales = new ToggleButton("Normales");
        ToggleButton btnDeportivas = new ToggleButton("Deportivas");
        btnNormales.setToggleGroup(grupo);
        btnDeportivas.setToggleGroup(grupo);
        btnNormales.getStyleClass().add("pestana");
        btnDeportivas.getStyleClass().add("pestana");
        HBox pestanas = new HBox(6, btnNormales, btnDeportivas);
        pestanas.getStyleClass().add("pestanas");

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);
        HBox cabecera = new HBox(16, textos, espacio, pestanas);
        cabecera.setAlignment(Pos.CENTER_LEFT);
        cabecera.getStyleClass().add("galeria-cabecera");

        mosaico.setHgap(16);
        mosaico.setVgap(16);
        mosaico.setPrefColumns(3);
        mosaico.setPadding(new Insets(20));
        mosaico.getStyleClass().add("galeria-mosaico");
        ScrollPane scroll = new ScrollPane(mosaico);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("galeria-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("boton-secundario");
        btnCancelar.setCancelButton(true);
        btnCancelar.setOnAction(e -> ventana.close());
        btnUsar.getStyleClass().add("boton-primario");
        btnUsar.setDefaultButton(true);
        btnUsar.setDisable(true);
        btnUsar.setOnAction(e -> confirmar());
        lblElegida.getStyleClass().add("texto-secundario");
        Region espacioPie = new Region();
        HBox.setHgrow(espacioPie, Priority.ALWAYS);
        HBox pie = new HBox(10, lblElegida, espacioPie, btnCancelar, btnUsar);
        pie.setAlignment(Pos.CENTER_LEFT);
        pie.getStyleClass().add("galeria-pie");

        VBox raiz = new VBox(cabecera, scroll, pie);
        raiz.getStyleClass().addAll("raiz", "galeria");

        btnNormales.setOnAction(e -> {
            btnNormales.setSelected(true);
            cargar(ZapatillaNormal.TIPO);
        });
        btnDeportivas.setOnAction(e -> {
            btnDeportivas.setSelected(true);
            cargar(ZapatillaDeportiva.TIPO);
        });
        if (ZapatillaDeportiva.TIPO.equals(tipoInicial)) {
            btnDeportivas.setSelected(true);
            cargar(ZapatillaDeportiva.TIPO);
        } else {
            btnNormales.setSelected(true);
            cargar(ZapatillaNormal.TIPO);
        }

        Scene escena = new Scene(raiz, 860, 620);
        escena.getStylesheets().add(
                GaleriaImagenes.class.getResource("/cl/duoc/pasofirme/css/pasofirme.css").toExternalForm());
        ventana.setScene(escena);
        ventana.setMinWidth(620);
        ventana.setMinHeight(460);
        ventana.showAndWait();
        return Optional.ofNullable(resultado);
    }

    private void cargar(String tipo) {
        tipoActual = tipo;
        archivoElegido = null;
        tarjetaElegida = null;
        btnUsar.setDisable(true);
        lblElegida.setText("Elige una imagen");
        mosaico.getChildren().clear();

        Path carpeta = FotosModelo.carpetaDelTipo(tipo);
        carpetaActual = carpeta;
        List<Path> archivos = listarImagenes(carpeta);
        if (archivos.isEmpty()) {
            Label vacio = new Label("No hay imágenes en " + carpeta.toAbsolutePath()
                    + ".\nAgrega una carpeta por modelo con el nombre \"Marca - Modelo\".");
            vacio.getStyleClass().add("galeria-vacia");
            vacio.setWrapText(true);
            vacio.setMaxWidth(760);
            mosaico.getChildren().add(vacio);
            return;
        }
        for (Path archivo : archivos) {
            mosaico.getChildren().add(crearTarjeta(archivo));
        }
    }

    private List<Path> listarImagenes(Path carpeta) {
        if (!Files.isDirectory(carpeta)) {
            return List.of();
        }
        List<Path> portadas = new ArrayList<>();
        try (Stream<Path> contenido = Files.list(carpeta)) {
            for (Path elemento : contenido.sorted().toList()) {
                if (Files.isDirectory(elemento)) {
                    List<Path> fotos = FotosModelo.listarImagenes(elemento);
                    if (!fotos.isEmpty()) {
                        portadas.add(fotos.get(0));
                    }
                } else if (FotosModelo.esImagen(elemento)) {
                    portadas.add(elemento);
                }
            }
        } catch (IOException e) {
            return List.of();
        }
        return portadas;
    }

    private VBox crearTarjeta(Path archivo) {
        Image imagen = new Image(archivo.toUri().toString(), ANCHO_FOTO * 2, ALTO_FOTO * 2, true, true, true);
        ImageView vista = new ImageView(imagen);
        vista.setFitWidth(ANCHO_FOTO);
        vista.setFitHeight(ALTO_FOTO);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        Rectangle recorte = new Rectangle(ANCHO_FOTO, ALTO_FOTO);
        recorte.setArcWidth(16);
        recorte.setArcHeight(16);
        vista.setClip(recorte);

        Label nombre = new Label(nombreVisible(archivo));
        nombre.getStyleClass().add("galeria-nombre");
        VBox tarjeta = new VBox(10, vista, nombre);
        tarjeta.getStyleClass().add("galeria-tarjeta");
        tarjeta.setOnMouseClicked(evento -> {
            elegir(tarjeta, archivo);
            if (evento.getClickCount() == 2) {
                confirmar();
            }
        });
        return tarjeta;
    }

    private void elegir(VBox tarjeta, Path archivo) {
        if (tarjetaElegida != null) {
            tarjetaElegida.getStyleClass().remove("galeria-elegida");
        }
        tarjetaElegida = tarjeta;
        tarjeta.getStyleClass().add("galeria-elegida");
        archivoElegido = archivo;
        lblElegida.setText("Elegida: " + nombreVisible(archivo));
        btnUsar.setDisable(false);
    }

    private void confirmar() {
        if (archivoElegido == null) {
            return;
        }
        String nombre = nombreVisible(archivoElegido);
        int separador = nombre.indexOf(" - ");
        int largoSeparador = 3;
        if (separador < 0) {
            separador = nombre.indexOf(' ');
            largoSeparador = 1;
        }
        String marca = separador > 0 ? nombre.substring(0, separador).trim() : nombre;
        String modelo = separador > 0 ? nombre.substring(separador + largoSeparador).trim() : "";
        resultado = new Seleccion(archivoElegido.toFile(), tipoActual, marca, modelo);
        ventana.close();
    }

    private String nombreVisible(Path archivo) {
        if (carpetaActual != null && !archivo.getParent().equals(carpetaActual)) {
            return archivo.getParent().getFileName().toString();
        }
        String nombre = archivo.getFileName().toString();
        int punto = nombre.lastIndexOf('.');
        return punto > 0 ? nombre.substring(0, punto) : nombre;
    }
}
