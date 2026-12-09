package cl.duoc.rutalimpia.controller;

import cl.duoc.rutalimpia.model.Acceso;
import cl.duoc.rutalimpia.model.Contratante;
import cl.duoc.rutalimpia.model.EstadoOrden;
import cl.duoc.rutalimpia.model.LimpiezaTapices;
import cl.duoc.rutalimpia.model.LimpiezaVidrios;
import cl.duoc.rutalimpia.model.Material;
import cl.duoc.rutalimpia.model.OrdenLimpieza;
import cl.duoc.rutalimpia.model.Tratamiento;
import cl.duoc.rutalimpia.service.RutaLimpiaService;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioController {

    private static final String TIPO_VIDRIOS = "Limpieza de Vidrios";
    private static final String TIPO_TAPICES = "Limpieza de Tapices";

    @FXML private Label lblTitulo;
    @FXML private CheckBox chkNuevoContratante;
    @FXML private ComboBox<Contratante> cmbContratante;
    @FXML private GridPane gridNuevoContratante;
    @FXML private TextField txtCodigoContratante;
    @FXML private TextField txtNombreContratante;
    @FXML private TextField txtCorreoContratante;

    @FXML private TextField txtCodigoOrden;
    @FXML private ComboBox<String> cmbTipoServicio;
    @FXML private ComboBox<EstadoOrden> cmbEstado;
    @FXML private Spinner<Integer> spnVisitas;
    @FXML private TextArea txtDescripcion;

    @FXML private GridPane gridVidrios;
    @FXML private TextField txtMetrosCuadrados;
    @FXML private ComboBox<Acceso> cmbAcceso;

    @FXML private GridPane gridTapices;
    @FXML private ComboBox<Material> cmbMaterial;
    @FXML private ComboBox<Tratamiento> cmbTratamiento;

    private RutaLimpiaService service;
    private OrdenLimpieza ordenEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipoServicio.setItems(FXCollections.observableArrayList(TIPO_VIDRIOS, TIPO_TAPICES));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cmbAcceso.setItems(FXCollections.observableArrayList(Acceso.values()));
        cmbMaterial.setItems(FXCollections.observableArrayList(Material.values()));
        cmbTratamiento.setItems(FXCollections.observableArrayList(Tratamiento.values()));

        spnVisitas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 1));
    }

    public void inicializarDatos(RutaLimpiaService service, OrdenLimpieza orden) {
        this.service = service;
        this.ordenEditar = orden;

        cargarContratantes();

        if (orden == null) {
            lblTitulo.setText("Nueva Solicitud de Limpieza");
            cmbTipoServicio.getSelectionModel().select(TIPO_VIDRIOS);
            cmbEstado.getSelectionModel().select(EstadoOrden.PENDIENTE);
            actualizarCamposPorTipo(TIPO_VIDRIOS);
            try {
                txtCodigoOrden.setText(service.generarSiguienteCodigoOrden());
                txtCodigoContratante.setText(service.generarSiguienteCodigoContratante());
            } catch (SQLException e) {
                mostrarError("Error de Base de Datos", "No se pudo generar el código correlativo: " + e.getMessage());
            }
        } else {
            lblTitulo.setText("Editar Solicitud: " + orden.getCodigo());
            txtCodigoOrden.setText(orden.getCodigo());
            txtCodigoOrden.setDisable(true);
            cmbTipoServicio.setDisable(true);

            txtDescripcion.setText(orden.getDescripcion());
            spnVisitas.getValueFactory().setValue(orden.getCantidadVisitas());
            cmbEstado.getSelectionModel().select(orden.getEstado());

            for (Contratante c : cmbContratante.getItems()) {
                if (c.getId() == orden.getContratante().getId()) {
                    cmbContratante.getSelectionModel().select(c);
                    break;
                }
            }

            if (orden instanceof LimpiezaVidrios vidrios) {
                cmbTipoServicio.getSelectionModel().select(TIPO_VIDRIOS);
                actualizarCamposPorTipo(TIPO_VIDRIOS);
                txtMetrosCuadrados.setText(String.valueOf(vidrios.getMetrosCuadrados()));
                cmbAcceso.getSelectionModel().select(vidrios.getAcceso());
            } else if (orden instanceof LimpiezaTapices tapices) {
                cmbTipoServicio.getSelectionModel().select(TIPO_TAPICES);
                actualizarCamposPorTipo(TIPO_TAPICES);
                cmbMaterial.getSelectionModel().select(tapices.getMaterial());
                cmbTratamiento.getSelectionModel().select(tapices.getTratamiento());
            }
        }
    }

    private void cargarContratantes() {
        try {
            cmbContratante.setItems(FXCollections.observableArrayList(service.listarContratantes()));
        } catch (SQLException e) {
            mostrarError("Error de Conexión", "No se pudieron cargar los contratantes: " + e.getMessage());
        }
    }

    @FXML
    private void onToggleNuevoContratante() {
        boolean nuevo = chkNuevoContratante.isSelected();
        cmbContratante.setDisable(nuevo);
        gridNuevoContratante.setVisible(nuevo);
        gridNuevoContratante.setManaged(nuevo);
        txtCodigoContratante.setDisable(!nuevo);
        txtNombreContratante.setDisable(!nuevo);
        txtCorreoContratante.setDisable(!nuevo);
    }

    @FXML
    private void onCambiarTipoServicio() {
        String tipo = cmbTipoServicio.getValue();
        if (tipo != null) {
            actualizarCamposPorTipo(tipo);
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esVidrios = TIPO_VIDRIOS.equals(tipo);

        gridVidrios.setVisible(esVidrios);
        gridVidrios.setManaged(esVidrios);
        txtMetrosCuadrados.setDisable(!esVidrios);
        cmbAcceso.setDisable(!esVidrios);

        gridTapices.setVisible(!esVidrios);
        gridTapices.setManaged(!esVidrios);
        cmbMaterial.setDisable(esVidrios);
        cmbTratamiento.setDisable(esVidrios);
    }

    @FXML
    private void onGuardar() {
        try {
            Contratante contratanteSeleccionado;
            if (chkNuevoContratante.isSelected()) {
                String codCont = txtCodigoContratante.getText() != null ? txtCodigoContratante.getText().trim() : "";
                String nomCont = txtNombreContratante.getText() != null ? txtNombreContratante.getText().trim() : "";
                String corCont = txtCorreoContratante.getText() != null ? txtCorreoContratante.getText().trim() : "";

                Contratante nuevoCont = new Contratante(0, codCont, nomCont, corCont);
                contratanteSeleccionado = service.registrarContratante(nuevoCont);
            } else {
                contratanteSeleccionado = cmbContratante.getValue();
                if (contratanteSeleccionado == null) {
                    throw new IllegalArgumentException("Debe seleccionar un contratante o registrar uno nuevo.");
                }
            }

            String codigoOrden = txtCodigoOrden.getText() != null ? txtCodigoOrden.getText().trim() : "";
            String descripcion = txtDescripcion.getText() != null ? txtDescripcion.getText().trim() : "";
            int visitas = spnVisitas.getValue() != null ? spnVisitas.getValue() : 0;
            EstadoOrden estado = cmbEstado.getValue();
            String tipo = cmbTipoServicio.getValue();

            if (estado == null) {
                throw new IllegalArgumentException("Debe seleccionar un estado para la solicitud.");
            }
            if (tipo == null) {
                throw new IllegalArgumentException("Debe seleccionar el tipo de servicio.");
            }

            int idActual = (ordenEditar != null) ? ordenEditar.getId() : 0;
            OrdenLimpieza ordenProcesada;

            if (TIPO_VIDRIOS.equals(tipo)) {
                int metros;
                try {
                    metros = Integer.parseInt(txtMetrosCuadrados.getText().trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Los metros cuadrados deben ser un número entero válido.");
                }
                Acceso acceso = cmbAcceso.getValue();
                if (acceso == null) {
                    throw new IllegalArgumentException("Debe seleccionar el tipo de acceso.");
                }
                ordenProcesada = new LimpiezaVidrios(idActual, codigoOrden, descripcion, visitas, estado, contratanteSeleccionado, metros, acceso);
            } else {
                Material material = cmbMaterial.getValue();
                Tratamiento tratamiento = cmbTratamiento.getValue();
                if (material == null || tratamiento == null) {
                    throw new IllegalArgumentException("Debe seleccionar material y tratamiento para la limpieza de tapices.");
                }
                ordenProcesada = new LimpiezaTapices(idActual, codigoOrden, descripcion, visitas, estado, contratanteSeleccionado, material, tratamiento);
            }

            if (ordenEditar == null) {
                service.registrarOrden(ordenProcesada);
            } else {
                service.actualizarOrden(ordenProcesada);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            mostrarError("Validación de Negocio", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de Base de Datos", "No se pudo guardar en MySQL: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        guardadoExitoso = false;
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) lblTitulo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}