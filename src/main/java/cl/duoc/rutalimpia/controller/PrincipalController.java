package cl.duoc.rutalimpia.controller;

import cl.duoc.rutalimpia.model.EstadoOrden;
import cl.duoc.rutalimpia.model.OrdenLimpieza;
import cl.duoc.rutalimpia.service.RutaLimpiaService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private Label lblContador;

    @FXML private TableView<OrdenLimpieza> tblOrdenes;
    @FXML private TableColumn<OrdenLimpieza, String> colCodigo;
    @FXML private TableColumn<OrdenLimpieza, String> colTipo;
    @FXML private TableColumn<OrdenLimpieza, String> colContratante;
    @FXML private TableColumn<OrdenLimpieza, Number> colVisitas;
    @FXML private TableColumn<OrdenLimpieza, String> colEstado;
    @FXML private TableColumn<OrdenLimpieza, String> colValor;
    @FXML private TableColumn<OrdenLimpieza, String> colResumen;

    private RutaLimpiaService service;
    private final ObservableList<OrdenLimpieza> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<OrdenLimpieza> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosFilaI2();
        configurarFiltros();
    }

    public void inicializarServicio(RutaLimpiaService service) {
        this.service = service;
        recargarDatos();
    }

    private void configurarColumnas() {
        NumberFormat formatoChile = NumberFormat.getInstance(Locale.of("es", "CL"));

        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        colContratante.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getContratante().toString()));
        colVisitas.setCellValueFactory(dato ->
                new SimpleIntegerProperty(dato.getValue().getCantidadVisitas()));
        colEstado.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(dato ->
                new SimpleStringProperty("$" + formatoChile.format(dato.getValue().calcularValor())));
        colResumen.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().obtenerResumen()));
    }

    // Variante I2: aplica clase CSS distinta según EstadoOrden
    private void configurarEstilosFilaI2() {
        tblOrdenes.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenLimpieza orden, boolean empty) {
                super.updateItem(orden, empty);
                getStyleClass().removeAll("fila-pendiente", "fila-en-proceso", "fila-finalizada");
                if (empty || orden == null) {
                    return;
                }
                switch (orden.getEstado()) {
                    case PENDIENTE -> getStyleClass().add("fila-pendiente");
                    case EN_PROCESO -> getStyleClass().add("fila-en-proceso");
                    case FINALIZADA -> getStyleClass().add("fila-finalizada");
                }
            }
        });
    }

    private void configurarFiltros() {
        cmbFiltroEstado.getItems().add("Todos");
        for (EstadoOrden estado : EstadoOrden.values()) {
            cmbFiltroEstado.getItems().add(estado.getEtiqueta());
        }
        cmbFiltroEstado.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, o -> true);
        tblOrdenes.setItems(listaFiltrada);

        // Búsqueda en tiempo real por código o entidad relacionada
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String estadoSeleccionado = cmbFiltroEstado.getValue();

        listaFiltrada.setPredicate(orden -> {
            boolean coincideTexto = texto.isEmpty()
                    || orden.getCodigo().toLowerCase().contains(texto)
                    || orden.getContratante().getNombre().toLowerCase().contains(texto)
                    || orden.getContratante().getCodigo().toLowerCase().contains(texto);

            boolean coincideEstado = estadoSeleccionado == null
                    || "Todos".equals(estadoSeleccionado)
                    || orden.getEstado().getEtiqueta().equals(estadoSeleccionado);

            return coincideTexto && coincideEstado;
        });
        actualizarContador();
    }

    public void recargarDatos() {
        if (service == null) {
            return;
        }
        try {
            listaMaestra.setAll(service.listarOrdenes());
            aplicarFiltros();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos",
                    "No se pudieron cargar las solicitudes desde MySQL:\n" + e.getMessage());
        }
    }

    private void actualizarContador() {
        lblContador.setText(listaFiltrada.size() + " solicitud(es)");
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroEstado.setValue("Todos");
    }

    @FXML
    private void onNuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarSolicitud() {
        OrdenLimpieza seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Selecciona una solicitud de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarSolicitud() {
        OrdenLimpieza seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Selecciona una solicitud de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la solicitud " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de MySQL de forma permanente.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                service.eliminarOrden(seleccionada.getId());
                recargarDatos();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                        "No se pudo eliminar la solicitud en la base de datos:\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void onVerResumen() {
        OrdenLimpieza seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección",
                    "Selecciona una solicitud para ver su resumen.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION,
                "Resumen · " + seleccionada.getCodigo(),
                seleccionada.obtenerResumen());
    }

    private void abrirFormulario(OrdenLimpieza ordenAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/rutalimpia/formulario.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.inicializarDatos(service, ordenAEditar);

            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tblOrdenes.getScene().getWindow());
            modal.setTitle(ordenAEditar == null
                    ? "Nueva Solicitud de Limpieza"
                    : "Editar Solicitud · " + ordenAEditar.getCodigo());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/cl/duoc/rutalimpia/estilos.css").toExternalForm());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                recargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir el formulario:\n" + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}