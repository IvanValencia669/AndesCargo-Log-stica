package com.example.andescargologistica.controller;

import com.example.andescargologistica.dao.PersistenciaException;
import com.example.andescargologistica.model.Cliente;
import com.example.andescargologistica.repository.ClienteRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClientesController {

    @FXML private TextField txtRut;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtNombreCompleto;
    @FXML private Button btnRegistrar;
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnCrearDespachoCliente;
    @FXML private Label lblMensaje;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, Number> colId;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombreCompleto;
    @FXML private TableColumn<Cliente, String> colTelefono;

    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private ClienteRepository clienteRepository;
    private MainController mainController;
    private Cliente clienteSeleccionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getId()));
        colRut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRut()));
        colNombreCompleto.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTelefono()));

        tblClientes.setItems(listaClientes);
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> seleccionarCliente(actual));
    }

    public void inicializar(ClienteRepository clienteRepository, MainController mainController) {
        this.clienteRepository = clienteRepository;
        this.mainController = mainController;
        cargarClientes();
    }

    @FXML
    public void onRegistrarCliente() {
        try {
            Cliente nuevo = new Cliente(txtRut.getText(), txtNombreCompleto.getText(), txtTelefono.getText());
            clienteRepository.registrar(nuevo);
            cargarClientes();
            onLimpiarFormulario();
            mostrarExito("Cliente registrado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onActualizarCliente() {
        if (clienteSeleccionado == null) {
            return;
        }
        try {
            Cliente editado = new Cliente(txtRut.getText(), txtNombreCompleto.getText(), txtTelefono.getText());
            editado.setId(clienteSeleccionado.getId());
            clienteRepository.actualizar(editado);
            cargarClientes();
            onLimpiarFormulario();
            mostrarExito("Datos del cliente actualizados correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onEliminarCliente() {
        if (clienteSeleccionado == null) {
            return;
        }
        try {
            clienteRepository.eliminar(clienteSeleccionado.getId());
            cargarClientes();
            onLimpiarFormulario();
            mostrarExito("Cliente eliminado correctamente.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void onLimpiarFormulario() {
        clienteSeleccionado = null;
        txtRut.clear();
        txtNombreCompleto.clear();
        txtTelefono.clear();
        tblClientes.getSelectionModel().clearSelection();

        btnRegistrar.setDisable(false);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
        btnCrearDespachoCliente.setDisable(true);
    }

    @FXML
    public void onCrearDespachoParaCliente() {
        if (clienteSeleccionado != null && mainController != null) {
            mainController.abrirDespachosParaCliente(clienteSeleccionado);
        }
    }

    private void seleccionarCliente(Cliente cliente) {
        clienteSeleccionado = cliente;
        boolean haySeleccion = cliente != null;

        btnRegistrar.setDisable(haySeleccion);
        btnActualizar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);
        btnCrearDespachoCliente.setDisable(!haySeleccion);

        if (haySeleccion) {
            txtRut.setText(cliente.getRut());
            txtNombreCompleto.setText(cliente.getNombreCompleto());
            txtTelefono.setText(cliente.getTelefono());
        }
    }

    private void cargarClientes() {
        try {
            listaClientes.setAll(clienteRepository.listarTodos());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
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
