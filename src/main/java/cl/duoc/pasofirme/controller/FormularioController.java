package cl.duoc.pasofirme.controller;

import cl.duoc.pasofirme.dao.PersistenciaException;
import cl.duoc.pasofirme.model.Cliente;
import cl.duoc.pasofirme.model.ModeloZapatilla;
import cl.duoc.pasofirme.model.Zapatilla;
import cl.duoc.pasofirme.model.ZapatillaDeportiva;
import cl.duoc.pasofirme.model.ZapatillaNormal;
import cl.duoc.pasofirme.repository.ZapatillaRepository;
import cl.duoc.pasofirme.util.FotosModelo;
import cl.duoc.pasofirme.util.ImagenUtil;
import cl.duoc.pasofirme.util.RutasApp;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class FormularioController {
    private ZapatillaRepository repositorio;
    private Zapatilla enEdicion;
    private Zapatilla guardada;
    private byte[] imagen;
    private String codigoSugerido = "";

    @FXML private Label lblTitulo;
    @FXML private Label lblModo;

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private ComboBox<ModeloZapatilla> cbModelo;
    @FXML private TextField txtTalla;
    @FXML private TextField txtPrecioBase;


    @FXML private RadioButton rbClienteRegistrado;
    @FXML private RadioButton rbClienteNuevo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefono;

    @FXML private ImageView imgFoto;
    @FXML private Label lblImagen;
    @FXML private Button btnGuardar;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(ZapatillaNormal.TIPO, ZapatillaDeportiva.TIPO));
        mostrarPromptSiEstaVacio(cbTipo);
        mostrarPromptSiEstaVacio(cbModelo);
        mostrarPromptSiEstaVacio(cbCliente);

        cbTipo.valueProperty().addListener((obs, anterior, actual) -> {
            actualizarModelos();
            sugerirCodigo();
        });
        cbModelo.valueProperty().addListener((obs, anterior, actual) -> aplicarModelo(actual));
        rbClienteRegistrado.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());
        rbClienteNuevo.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposCliente());

        Rectangle recorte = new Rectangle();
        recorte.setArcWidth(18);
        recorte.setArcHeight(18);
        imgFoto.layoutBoundsProperty().addListener((obs, anterior, limites) -> {
            recorte.setWidth(limites.getWidth());
            recorte.setHeight(limites.getHeight());
        });
        imgFoto.setClip(recorte);

        actualizarModelos();
        actualizarCamposCliente();
    }

    public void setRepositorio(ZapatillaRepository repositorio) {
        this.repositorio = repositorio;
        cbCliente.setItems(repositorio.getClientes());
        if (repositorio.getClientes().isEmpty()) {
            rbClienteNuevo.setSelected(true);
            rbClienteRegistrado.setDisable(true);
        }
    }

    public void prepararNueva() {
        enEdicion = null;
        lblTitulo.setText("Nueva zapatilla");
        lblModo.setText("Registro");
        lblModo.getStyleClass().remove("modo-edicion");
        btnGuardar.setText("Registrar");
        txtCodigo.setDisable(false);
        cbTipo.setDisable(false);
    }

    public void prepararEdicion(Zapatilla zapatilla) {
        enEdicion = zapatilla;
        lblTitulo.setText("Editar zapatilla " + zapatilla.getCodigo());
        lblModo.setText("Edición");
        if (!lblModo.getStyleClass().contains("modo-edicion")) {
            lblModo.getStyleClass().add("modo-edicion");
        }
        btnGuardar.setText("Guardar cambios");

        cbTipo.setValue(zapatilla.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(zapatilla.getCodigo());
        txtCodigo.setDisable(true);
        seleccionarModelo(zapatilla.getMarca(), zapatilla.getModelo(), zapatilla.getPrecioBase());
        txtTalla.setText(String.valueOf(zapatilla.getTalla()));
        txtPrecioBase.setText(String.valueOf(zapatilla.getPrecioBase()));


        rbClienteRegistrado.setDisable(false);
        rbClienteRegistrado.setSelected(true);
        cbCliente.setValue(zapatilla.getCliente());

        mostrarImagen(zapatilla.getImagen(), "Imagen guardada en la base de datos");
    }

    public Zapatilla getGuardada() {
        return guardada;
    }

    private void actualizarModelos() {
        String tipo = cbTipo.getValue();
        ModeloZapatilla anterior = cbModelo.getValue();
        cbModelo.setItems(FXCollections.observableArrayList(ModeloZapatilla.delTipo(tipo)));
        cbModelo.setDisable(tipo == null);
        if (anterior != null && cbModelo.getItems().contains(anterior)) {
            cbModelo.setValue(anterior);
        } else {
            cbModelo.setValue(null);
            txtMarca.clear();
        }
    }

    private void aplicarModelo(ModeloZapatilla modelo) {
        if (modelo == null) {
            return;
        }
        txtMarca.setText(modelo.marca());
        if (enEdicion == null && modelo.precioSugerido() > 0) {
            txtPrecioBase.setText(String.valueOf(modelo.precioSugerido()));
        }
        File foto = buscarFotoDelModelo(modelo);
        if (foto != null) {
            try {
                mostrarImagen(ImagenUtil.leer(foto), "Foto del modelo: " + foto.getName());
            } catch (IOException e) {
                Alertas.error(ventana(), "No se pudo leer la foto del modelo", e.getMessage());
            }
        }
    }

    private void seleccionarModelo(String marca, String nombre, int precio) {
        for (ModeloZapatilla modelo : cbModelo.getItems()) {
            if (modelo.esDe(marca, nombre)) {
                cbModelo.setValue(modelo);
                return;
            }
        }
        ModeloZapatilla otro = new ModeloZapatilla(cbTipo.getValue(), marca, nombre, precio);
        cbModelo.getItems().add(otro);
        cbModelo.setValue(otro);
    }

    private File buscarFotoDelModelo(ModeloZapatilla modelo) {
        Path foto = FotosModelo.principal(modelo.tipo(), modelo.marca(), modelo.nombre());
        return foto == null ? null : foto.toFile();
    }

    private void actualizarCamposCliente() {
        boolean registrado = rbClienteRegistrado.isSelected();
        cbCliente.setDisable(!registrado);
        txtRut.setDisable(registrado);
        txtNombreCliente.setDisable(registrado);
        txtTelefono.setDisable(registrado);
    }

    private void sugerirCodigo() {
        if (enEdicion != null || repositorio == null || cbTipo.getValue() == null) {
            return;
        }
        String actual = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
        if (actual.isEmpty() || actual.equals(codigoSugerido)) {
            String prefijo = ZapatillaNormal.TIPO.equals(cbTipo.getValue())
                    ? ZapatillaNormal.PREFIJO : ZapatillaDeportiva.PREFIJO;
            codigoSugerido = repositorio.siguienteCodigo(prefijo);
            txtCodigo.setText(codigoSugerido);
        }
    }

    @FXML
    private void onGaleria() {
        GaleriaImagenes galeria = new GaleriaImagenes(RutasApp.carpetaMedia());
        galeria.mostrar(ventana(), cbTipo.getValue()).ifPresent(seleccion -> {
            try {
                byte[] datos = ImagenUtil.leer(seleccion.archivo());
                mostrarImagen(datos, "Galería: " + seleccion.archivo().getName());
                if (enEdicion == null && cbTipo.getValue() == null) {
                    cbTipo.setValue(seleccion.tipo());
                }
                if (cbModelo.getValue() == null) {
                    seleccionarModelo(seleccion.marca(), seleccion.modelo(), 0);
                }
            } catch (IOException e) {
                Alertas.error(ventana(), "No se pudo leer la imagen", e.getMessage());
            }
        });
    }

    @FXML
    private void onArchivo() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir foto de la zapatilla");
        selector.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes", "*.jpg", "*.jpeg", "*.png"));
        File archivo = selector.showOpenDialog(ventana());
        if (archivo == null) {
            return;
        }
        try {
            mostrarImagen(ImagenUtil.leer(archivo), "Archivo: " + archivo.getName());
        } catch (IOException e) {
            Alertas.error(ventana(), "No se pudo leer la imagen", e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            Zapatilla zapatilla = construirZapatilla();
            if (enEdicion == null) {
                repositorio.registrar(zapatilla);
            } else {
                repositorio.actualizar(zapatilla);
            }
            guardada = zapatilla;
            cerrar();
        } catch (IllegalArgumentException | IllegalStateException e) {
            Alertas.advertencia(ventana(), "Revisa los datos", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error(ventana(), "No se pudo guardar en la base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Zapatilla construirZapatilla() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Elige el tipo de zapatilla: Normal o Deportiva.");
        }
        String codigo = txtCodigo.getText();
        ModeloZapatilla elegido = cbModelo.getValue();
        if (elegido == null) {
            throw new IllegalArgumentException("Elige el modelo de la zapatilla.");
        }
        String marca = elegido.marca();
        String modelo = elegido.nombre();
        int talla = leerEntero(txtTalla, "La talla");
        int precioBase = leerEntero(txtPrecioBase, "El precio base");
        Cliente cliente = obtenerCliente();

        Zapatilla zapatilla;
        if (ZapatillaNormal.TIPO.equals(tipo)) {
            zapatilla = new ZapatillaNormal(codigo, marca, modelo, talla, precioBase, cliente);
        } else {
            zapatilla = new ZapatillaDeportiva(codigo, marca, modelo, talla, precioBase, cliente);
        }
        zapatilla.setImagen(imagen);
        return zapatilla;
    }

    private Cliente obtenerCliente() {
        if (rbClienteRegistrado.isSelected()) {
            if (cbCliente.getValue() == null) {
                throw new IllegalArgumentException("Elige un cliente de la lista o marca \"Cliente nuevo\".");
            }
            return cbCliente.getValue();
        }
        return new Cliente(txtRut.getText(), txtNombreCliente.getText(), txtTelefono.getText());
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim().replace(".", "");
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombreCampo + " debe ser un número entero, sin letras ni símbolos.");
        }
    }

    private void mostrarImagen(byte[] datos, String descripcion) {
        imagen = datos;
        imgFoto.setImage(ImagenUtil.crear(datos, 640, 440));
        lblImagen.setText(descripcion);
    }

    private <T> void mostrarPromptSiEstaVacio(ComboBox<T> combo) {
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T valor, boolean empty) {
                super.updateItem(valor, empty);
                setText(empty || valor == null ? combo.getPromptText() : valor.toString());
            }
        });
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

    private Window ventana() {
        return btnGuardar.getScene() == null ? null : btnGuardar.getScene().getWindow();
    }
}
