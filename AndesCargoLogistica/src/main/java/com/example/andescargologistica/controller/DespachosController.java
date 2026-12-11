package com.example.andescargologistica.controller;

import com.example.andescargologistica.dao.PersistenciaException;
import com.example.andescargologistica.model.Cliente;
import com.example.andescargologistica.model.Despacho;
import com.example.andescargologistica.model.DespachoExpres;
import com.example.andescargologistica.model.DespachoRefrigerado;
import com.example.andescargologistica.repository.ClienteRepository;
import com.example.andescargologistica.repository.DespachoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.util.Locale;

public class DespachosController {

    @FXML private ToggleGroup grupoTipoDespacho;
    @FXML private Label lblCupoExpres;
    @FXML private Label lblCupoRefrigerado;
    @FXML private RadioButton rbExpres;
    @FXML private RadioButton rbRefrigerado;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtPesoKg;
    @FXML private TextField txtDescripcionCarga;
    @FXML private TextField txtCiudadDestino;
    @FXML private VBox boxExpres;
    @FXML private TextField txtPlazoMaxHoras;
    @FXML private CheckBox chkSeguroFragil;
    @FXML private VBox boxRefrigerado;
    @FXML private TextField txtTemperatura;
    @FXML private CheckBox chkMonitoreoTermico;
    @FXML private Button btnRegistrar;
    @FXML private Button btnActualizar;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Label lblMensaje;
    @FXML private TableView<Despacho> tblDespachos;
    @FXML private TableColumn<Despacho, String> colCodigo;
    @FXML private TableColumn<Despacho, String> colTipo;
    @FXML private TableColumn<Despacho, String> colCliente;
    @FXML private TableColumn<Despacho, String> colDescripcion;
    @FXML private TableColumn<Despacho, String> colDestino;
    @FXML private TableColumn<Despacho, String> colPeso;
    @FXML private TableColumn<Despacho, String> colEstado;
    @FXML private TableColumn<Despacho, String> colCostoTotal;
    @FXML private Label lblInstruccionBodega;

    private final ObservableList<Despacho> listaDespachos = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    private DespachoRepository despachoRepository;
    private ClienteRepository clienteRepository;
    private Despacho despachoSeleccionado;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getCliente() != null ? d.getValue().getCliente().toString() : "ID " + d.getValue().getIdCliente()));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcionCarga()));
        colDestino.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCiudadDestino()));
        colPeso.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f kg", d.getValue().getPesoKg())));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colCostoTotal.setCellValueFactory(d -> new SimpleStringProperty(formatoMoneda.format(d.getValue().calcularCostoTotal())));

        tblDespachos.setItems(listaDespachos);
        tblDespachos.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> seleccionarDespacho(actual));
    }

    public void inicializar(DespachoRepository despachoRepository, ClienteRepository clienteRepository, Cliente clientePreseleccionado) {
        this.despachoRepository = despachoRepository;
        this.clienteRepository = clienteRepository;
        cargarDatos();
        if (clientePreseleccionado != null) {
            cmbCliente.getSelectionModel().select(clientePreseleccionado);
        }
    }

    @FXML
    public void onCambiarTipoDespacho() {
        boolean esExpres = rbExpres.isSelected();
        boxExpres.setDisable(!esExpres);
        boxRefrigerado.setDisable(esExpres);
    }

    @FXML
    public void onRegistrarDespacho() {
        try {
            Despacho nuevo = construirDespachoDesdeFormulario();
            despachoRepository.registrar(nuevo);
            cargarDatos();
            onLimpiarFormulario();
            mostrarExito("Despacho " + nuevo.getCodigo() + " registrado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onActualizarDespacho() {
        if (despachoSeleccionado == null) {
            return;
        }
        try {
            Despacho editado = construirDespachoDesdeFormulario();
            despachoRepository.actualizar(editado);
            cargarDatos();
            onLimpiarFormulario();
            mostrarExito("Despacho " + editado.getCodigo() + " actualizado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onAvanzarEstado() {
        if (despachoSeleccionado == null) {
            return;
        }
        try {
            String codigo = despachoSeleccionado.getCodigo();
            String nuevoEstado = despachoRepository.avanzarEstado(despachoSeleccionado);
            cargarDatos();
            onLimpiarFormulario();
            mostrarExito("El despacho " + codigo + " avanzó a estado: " + nuevoEstado + ".");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onEliminarDespacho() {
        if (despachoSeleccionado == null) {
            return;
        }
        try {
            String codigo = despachoSeleccionado.getCodigo();
            despachoRepository.eliminar(codigo);
            cargarDatos();
            onLimpiarFormulario();
            mostrarExito("Despacho " + codigo + " eliminado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onLimpiarFormulario() {
        despachoSeleccionado = null;
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        rbExpres.setDisable(false);
        rbRefrigerado.setDisable(false);
        cmbCliente.getSelectionModel().clearSelection();
        txtPesoKg.clear();
        txtDescripcionCarga.clear();
        txtCiudadDestino.clear();
        txtPlazoMaxHoras.clear();
        chkSeguroFragil.setSelected(false);
        txtTemperatura.clear();
        chkMonitoreoTermico.setSelected(false);

        rbExpres.setSelected(true);
        onCambiarTipoDespacho();

        tblDespachos.getSelectionModel().clearSelection();
        lblInstruccionBodega.setText("Seleccione un despacho para ver su instrucción operativa.");

        btnRegistrar.setDisable(false);
        btnActualizar.setDisable(true);
        btnAvanzarEstado.setDisable(true);
        btnEliminar.setDisable(true);
    }

    private Despacho construirDespachoDesdeFormulario() {
        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }

        double pesoKg = parsearDouble(txtPesoKg.getText(), "El peso debe ser un número válido.");
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcionCarga.getText();
        String destino = txtCiudadDestino.getText();

        if (rbExpres.isSelected()) {
            int plazo = parsearEntero(txtPlazoMaxHoras.getText(), "El plazo máximo debe ser un número entero de horas.");
            return new DespachoExpres(codigo, cliente, descripcion, destino, pesoKg, plazo, chkSeguroFragil.isSelected());
        } else {
            double temp = parsearDouble(txtTemperatura.getText(), "La temperatura debe ser un número válido.");
            return new DespachoRefrigerado(codigo, cliente, descripcion, destino, pesoKg, temp, chkMonitoreoTermico.isSelected());
        }
    }

    private void seleccionarDespacho(Despacho despacho) {
        despachoSeleccionado = despacho;
        boolean haySeleccion = despacho != null;
        boolean esEntregado = haySeleccion && Despacho.ESTADO_ENTREGADO.equals(despacho.getEstado());

        btnRegistrar.setDisable(haySeleccion);
        btnActualizar.setDisable(!haySeleccion || esEntregado);
        btnEliminar.setDisable(!haySeleccion);
        btnAvanzarEstado.setDisable(!haySeleccion || !despacho.puedeAvanzarEstado());
        txtCodigo.setDisable(haySeleccion);
        rbExpres.setDisable(haySeleccion);
        rbRefrigerado.setDisable(haySeleccion);

        if (!haySeleccion) {
            lblInstruccionBodega.setText("Seleccione un despacho para ver su instrucción operativa.");
            return;
        }

        txtCodigo.setText(despacho.getCodigo());
        cmbCliente.getSelectionModel().select(despacho.getCliente());
        txtPesoKg.setText(String.valueOf(despacho.getPesoKg()));
        txtDescripcionCarga.setText(despacho.getDescripcionCarga());
        txtCiudadDestino.setText(despacho.getCiudadDestino());

        if (despacho instanceof DespachoExpres expres) {
            rbExpres.setSelected(true);
            onCambiarTipoDespacho();
            txtPlazoMaxHoras.setText(String.valueOf(expres.getPlazoMaxHoras()));
            chkSeguroFragil.setSelected(expres.isSeguroCargaFragil());
            txtTemperatura.clear();
            chkMonitoreoTermico.setSelected(false);
        } else if (despacho instanceof DespachoRefrigerado refrig) {
            rbRefrigerado.setSelected(true);
            onCambiarTipoDespacho();
            txtTemperatura.setText(String.valueOf(refrig.getTemperaturaRequerida()));
            chkMonitoreoTermico.setSelected(refrig.isMonitoreoTermicoActivo());
            txtPlazoMaxHoras.clear();
            chkSeguroFragil.setSelected(false);
        }

        lblInstruccionBodega.setText(despacho.obtenerInstruccionBodega());
    }

    private void cargarDatos() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.listarTodos()));
            listaDespachos.setAll(despachoRepository.listarTodos());

            int expresActivos = despachoRepository.contarActivosExpres();
            int refrigActivos = despachoRepository.contarActivosRefrigerados();
            lblCupoExpres.setText("Exprés activos: " + expresActivos + " / " + DespachoRepository.MAX_EXPRES_ACTIVOS);
            lblCupoRefrigerado.setText("Refrigerados activos: " + refrigActivos + " / " + DespachoRepository.MAX_REFRIGERADOS_ACTIVOS);
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private double parsearDouble(String texto, String mensajeError) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        try {
            double valor = Double.parseDouble(texto.trim().replace(",", "."));
            if (!Double.isFinite(valor)) {
                throw new IllegalArgumentException(mensajeError);
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private int parsearEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold; -fx-font-size: 13px;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 13px;");
        lblMensaje.setText(mensaje);
    }
}
