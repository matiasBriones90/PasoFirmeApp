package cl.duoc.pasofirme.controller;

import cl.duoc.pasofirme.App;
import cl.duoc.pasofirme.dao.PersistenciaException;
import cl.duoc.pasofirme.model.Cliente;
import cl.duoc.pasofirme.model.EstadoPedido;
import cl.duoc.pasofirme.model.Zapatilla;
import cl.duoc.pasofirme.model.ZapatillaDeportiva;
import cl.duoc.pasofirme.model.ZapatillaNormal;
import cl.duoc.pasofirme.repository.ZapatillaRepository;
import cl.duoc.pasofirme.util.FotosModelo;
import cl.duoc.pasofirme.util.Formato;
import cl.duoc.pasofirme.util.ImagenUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public class MainController {
    private static final String TODOS = "Todos";

    private ZapatillaRepository repositorio;
    private FilteredList<Zapatilla> filtradas;
    private final Map<Zapatilla, Image> miniaturas = new WeakHashMap<>();
    private final List<Image> fotosDetalle = new ArrayList<>();
    private int fotoActual;

    @FXML private TableView<Zapatilla> tabla;
    @FXML private TableColumn<Zapatilla, Image> colFoto;
    @FXML private TableColumn<Zapatilla, String> colCodigo;
    @FXML private TableColumn<Zapatilla, String> colTipo;
    @FXML private TableColumn<Zapatilla, String> colZapatilla;
    @FXML private TableColumn<Zapatilla, Integer> colTalla;
    @FXML private TableColumn<Zapatilla, String> colCliente;
    @FXML private TableColumn<Zapatilla, EstadoPedido> colEstado;
    @FXML private TableColumn<Zapatilla, Integer> colPrecio;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblResultados;

    @FXML private Label lblCantidad;
    @FXML private Label lblNormales;
    @FXML private Label lblDeportivas;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;

    @FXML private VBox panelVacio;
    @FXML private VBox panelDetalle;
    @FXML private ImageView imgDetalle;
    @FXML private Button btnFotoAnterior;
    @FXML private Button btnFotoSiguiente;
    @FXML private Label lblFotoContador;
    @FXML private Label lblDetNombre;
    @FXML private Label lblDetCodigo;
    @FXML private Label lblDetTipo;
    @FXML private Label lblDetEstado;
    @FXML private Label lblDetTalla;
    @FXML private Label lblDetPrecioBase;
    @FXML private Label lblDetPrecioFinal;
    @FXML private Label lblDetGarantia;
    @FXML private Label lblDetCliente;
    @FXML private Label lblDetRut;
    @FXML private Label lblDetTelefono;
    @FXML private Label lblDetPedidos;
    @FXML private Label lblDetAviso;

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFilas();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        for (TableColumn<Zapatilla, ?> columna : tabla.getColumns()) {
            columna.setReorderable(false);
        }

        cbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, ZapatillaNormal.TIPO, ZapatillaDeportiva.TIPO));
        cbFiltroTipo.setValue(TODOS);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> mostrarDetalle(actual));
        tabla.setPlaceholder(new Label("No hay zapatillas para mostrar."));
        redondear(imgDetalle, 18);
        mostrarDetalle(null);
    }

    public void setRepositorio(ZapatillaRepository repositorio) {
        this.repositorio = repositorio;
        filtradas = new FilteredList<>(repositorio.getZapatillas(), z -> true);
        SortedList<Zapatilla> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);
        repositorio.getZapatillas().addListener((ListChangeListener<Zapatilla>) cambio -> {
            actualizarIndicadores();
            mostrarDetalle(tabla.getSelectionModel().getSelectedItem());
        });
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            repositorio.cargar();
            mostrarMensaje("Datos cargados desde la base de datos.");
        } catch (PersistenciaException e) {
            mostrarMensaje("No se pudo conectar con la base de datos.");
            Alertas.error(ventana(), "No se pudo conectar con la base de datos", e.getMessage());
        }
        actualizarIndicadores();
        aplicarFiltro();
    }

    private void configurarColumnas() {
        colFoto.setCellValueFactory(c -> new SimpleObjectProperty<>(miniatura(c.getValue())));
        colFoto.setCellFactory(c -> new TableCell<>() {
            private final ImageView vista = crearVistaMiniatura();

            @Override
            protected void updateItem(Image imagen, boolean empty) {
                super.updateItem(imagen, empty);
                setText(null);
                if (empty || imagen == null) {
                    setGraphic(null);
                } else {
                    vista.setImage(imagen);
                    setGraphic(vista);
                }
            }
        });
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colTipo.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String tipo, boolean empty) {
                super.updateItem(tipo, empty);
                setText(null);
                setGraphic(empty || tipo == null ? null
                        : crearChip(tipo, ZapatillaNormal.TIPO.equals(tipo) ? "chip-normal" : "chip-deportiva"));
            }
        });
        colZapatilla.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTalla.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getTalla()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));
        colEstado.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(EstadoPedido estado, boolean empty) {
                super.updateItem(estado, empty);
                setText(null);
                setGraphic(empty || estado == null ? null : crearChip(estado.getNombre(), claseEstado(estado, "chip-")));
            }
        });
        colPrecio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().calcularPrecioFinal()));
        colPrecio.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Integer precio, boolean empty) {
                super.updateItem(precio, empty);
                setText(empty || precio == null ? null : Formato.pesos(precio));
            }
        });
    }

    private void configurarFilas() {
        tabla.setRowFactory(t -> {
            TableRow<Zapatilla> fila = new TableRow<>() {
                @Override
                protected void updateItem(Zapatilla zapatilla, boolean empty) {
                    super.updateItem(zapatilla, empty);
                    getStyleClass().removeAll("fila-reservada", "fila-pagada", "fila-entregada");
                    if (!empty && zapatilla != null) {
                        getStyleClass().add(claseEstado(zapatilla.getEstado(), "fila-"));
                    }
                }
            };
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    onEditar();
                }
            });
            return fila;
        });
    }

    private void aplicarFiltro() {
        if (filtradas == null) {
            return;
        }
        String texto = txtBuscar.getText();
        String tipo = cbFiltroTipo.getValue();
        filtradas.setPredicate(zapatilla -> zapatilla.coincide(texto, tipo));
        lblResultados.setText("Mostrando " + filtradas.size() + " de " + repositorio.cantidad());
    }

    private void actualizarIndicadores() {
        if (repositorio == null) {
            return;
        }
        lblCantidad.setText(String.valueOf(repositorio.cantidad()));
        lblNormales.setText(String.valueOf(repositorio.contarPorTipo(ZapatillaNormal.TIPO)));
        lblDeportivas.setText(String.valueOf(repositorio.contarPorTipo(ZapatillaDeportiva.TIPO)));
        lblTotal.setText(Formato.pesos(repositorio.sumaPreciosFinales()));
        if (filtradas != null) {
            lblResultados.setText("Mostrando " + filtradas.size() + " de " + repositorio.cantidad());
        }
    }

    private void mostrarDetalle(Zapatilla zapatilla) {
        boolean haySeleccion = zapatilla != null;
        panelDetalle.setVisible(haySeleccion);
        panelDetalle.setManaged(haySeleccion);
        panelVacio.setVisible(!haySeleccion);
        panelVacio.setManaged(!haySeleccion);
        btnEditar.setDisable(!haySeleccion || !zapatilla.esEditable());
        btnEliminar.setDisable(!haySeleccion || !zapatilla.esEditable());
        btnAvanzar.setDisable(!haySeleccion || zapatilla.getEstado().esUltimo());
        if (!haySeleccion) {
            fotosDetalle.clear();
            imgDetalle.setImage(null);
            return;
        }

        cargarFotos(zapatilla);
        lblDetNombre.setText(zapatilla.getNombreCompleto());
        lblDetCodigo.setText(zapatilla.getCodigo());
        lblDetTipo.setText(zapatilla.getTipo());
        lblDetEstado.setText(zapatilla.getEstado().getNombre());
        lblDetEstado.getStyleClass().removeAll("chip-reservada", "chip-pagada", "chip-entregada");
        lblDetEstado.getStyleClass().add(claseEstado(zapatilla.getEstado(), "chip-"));
        lblDetTalla.setText(String.valueOf(zapatilla.getTalla()));
        lblDetPrecioBase.setText(Formato.pesos(zapatilla.getPrecioBase()));
        lblDetPrecioFinal.setText(Formato.pesos(zapatilla.calcularPrecioFinal()));
        lblDetGarantia.setText(zapatilla.describirGarantia());


        Cliente cliente = zapatilla.getCliente();
        lblDetCliente.setText(cliente.getNombre());
        lblDetRut.setText(cliente.getRut());
        lblDetTelefono.setText(cliente.getTelefono());
        int pedidos = cliente.cantidadZapatillas();
        lblDetPedidos.setText(pedidos == 1 ? "1 zapatilla" : pedidos + " zapatillas");

        boolean entregada = zapatilla.getEstado().esUltimo();
        lblDetAviso.setVisible(entregada);
        lblDetAviso.setManaged(entregada);
    }

    private void cargarFotos(Zapatilla zapatilla) {
        fotosDetalle.clear();
        fotosDetalle.add(ImagenUtil.crear(zapatilla.getImagen(), 680, 420));
        List<Path> fotosDelModelo = FotosModelo.delModelo(zapatilla.getTipo(), zapatilla.getMarca(), zapatilla.getModelo());
        for (int i = 1; i < fotosDelModelo.size(); i++) {
            fotosDetalle.add(new Image(fotosDelModelo.get(i).toUri().toString(), 680, 420, true, true));
        }
        fotoActual = 0;
        mostrarFoto();
    }

    private void mostrarFoto() {
        imgDetalle.setImage(fotosDetalle.get(fotoActual));
        boolean variasFotos = fotosDetalle.size() > 1;
        btnFotoAnterior.setVisible(variasFotos);
        btnFotoSiguiente.setVisible(variasFotos);
        lblFotoContador.setVisible(variasFotos);
        lblFotoContador.setText((fotoActual + 1) + " / " + fotosDetalle.size());
    }

    @FXML
    private void onFotoAnterior() {
        if (fotosDetalle.isEmpty()) {
            return;
        }
        fotoActual = (fotoActual - 1 + fotosDetalle.size()) % fotosDetalle.size();
        mostrarFoto();
    }

    @FXML
    private void onFotoSiguiente() {
        if (fotosDetalle.isEmpty()) {
            return;
        }
        fotoActual = (fotoActual + 1) % fotosDetalle.size();
        mostrarFoto();
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Zapatilla seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.informacion(ventana(), "Selecciona una zapatilla", "Primero elige en la tabla la zapatilla que quieres editar.");
            return;
        }
        if (!seleccionada.esEditable()) {
            Alertas.advertencia(ventana(), "No se puede editar",
                    "La zapatilla " + seleccionada.getCodigo() + " ya fue entregada y no se puede modificar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onAvanzarEstado() {
        Zapatilla seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.informacion(ventana(), "Selecciona una zapatilla", "Primero elige en la tabla la zapatilla que quieres avanzar.");
            return;
        }
        try {
            EstadoPedido siguiente = seleccionada.getEstado().siguiente();
            boolean confirmado = Alertas.confirmar(ventana(), "¿Avanzar el estado?",
                    "La zapatilla " + seleccionada.getCodigo() + " pasará de " + seleccionada.getEstado()
                            + " a " + siguiente + ". Este cambio no se puede deshacer.", "Avanzar");
            if (!confirmado) {
                return;
            }
            EstadoPedido nuevo = repositorio.avanzarEstado(seleccionada);
            tabla.refresh();
            tabla.getSelectionModel().select(seleccionada);
            mostrarMensaje("La zapatilla " + seleccionada.getCodigo() + " ahora está " + nuevo + ".");
        } catch (IllegalStateException e) {
            Alertas.advertencia(ventana(), "No se puede avanzar", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error(ventana(), "No se pudo guardar el nuevo estado", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Zapatilla seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Alertas.informacion(ventana(), "Selecciona una zapatilla", "Primero elige en la tabla la zapatilla que quieres eliminar.");
            return;
        }
        boolean confirmado = Alertas.confirmar(ventana(), "¿Eliminar la zapatilla " + seleccionada.getCodigo() + "?",
                seleccionada.getNombreCompleto() + " de " + seleccionada.getCliente().getNombre()
                        + " se borrará de la base de datos.", "Eliminar");
        if (!confirmado) {
            return;
        }
        try {
            repositorio.eliminar(seleccionada);
            mostrarMensaje("Zapatilla " + seleccionada.getCodigo() + " eliminada.");
        } catch (IllegalStateException e) {
            Alertas.advertencia(ventana(), "No se puede eliminar", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error(ventana(), "No se pudo eliminar", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        txtBuscar.clear();
        cbFiltroTipo.setValue(TODOS);
        tabla.getSelectionModel().clearSelection();
        cargarDatos();
        if (!tabla.getItems().isEmpty()) {
            tabla.scrollTo(0);
        }
        mostrarMensaje("Mostrando todas las zapatillas: " + repositorio.cantidad() + " en total.");
    }

    private void abrirFormulario(Zapatilla aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Parent raiz = loader.load();
            FormularioController formulario = loader.getController();
            formulario.setRepositorio(repositorio);
            if (aEditar == null) {
                formulario.prepararNueva();
            } else {
                formulario.prepararEdicion(aEditar);
            }

            Stage ventanaFormulario = new Stage();
            ventanaFormulario.initOwner(ventana());
            ventanaFormulario.initModality(Modality.WINDOW_MODAL);
            ventanaFormulario.setTitle(aEditar == null ? "Nueva zapatilla" : "Editar zapatilla " + aEditar.getCodigo());
            ventanaFormulario.setScene(new Scene(raiz));
            ventanaFormulario.setResizable(false);
            ventanaFormulario.showAndWait();

            Zapatilla guardada = formulario.getGuardada();
            if (guardada != null) {
                txtBuscar.clear();
                cbFiltroTipo.setValue(TODOS);
                tabla.refresh();
                tabla.getSelectionModel().select(guardada);
                tabla.scrollTo(guardada);
                mostrarMensaje(aEditar == null
                        ? "Zapatilla " + guardada.getCodigo() + " registrada correctamente."
                        : "Cambios de la zapatilla " + guardada.getCodigo() + " guardados.");
            }
        } catch (IOException e) {
            Alertas.error(ventana(), "No se pudo abrir el formulario", e.getMessage());
        }
    }

    private Image miniatura(Zapatilla zapatilla) {
        return miniaturas.computeIfAbsent(zapatilla, z -> ImagenUtil.crear(z.getImagen(), 152, 96));
    }

    private ImageView crearVistaMiniatura() {
        ImageView vista = new ImageView();
        vista.setFitWidth(76);
        vista.setFitHeight(48);
        vista.setPreserveRatio(true);
        vista.setSmooth(true);
        redondear(vista, 10);
        return vista;
    }

    private void redondear(ImageView vista, double radio) {
        Rectangle recorte = new Rectangle();
        recorte.setArcWidth(radio);
        recorte.setArcHeight(radio);
        vista.layoutBoundsProperty().addListener((obs, anterior, limites) -> {
            recorte.setWidth(limites.getWidth());
            recorte.setHeight(limites.getHeight());
        });
        vista.setClip(recorte);
    }

    private Label crearChip(String texto, String clase) {
        Label chip = new Label(texto);
        chip.getStyleClass().addAll("chip", clase);
        return chip;
    }

    private String claseEstado(EstadoPedido estado, String prefijo) {
        return prefijo + switch (estado) {
            case RESERVADA -> "reservada";
            case PAGADA -> "pagada";
            case ENTREGADA -> "entregada";
        };
    }

    private void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }

    private Window ventana() {
        return tabla.getScene() == null ? null : tabla.getScene().getWindow();
    }
}
