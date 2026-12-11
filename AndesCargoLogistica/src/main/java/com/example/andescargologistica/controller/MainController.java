package com.example.andescargologistica.controller;

import com.example.andescargologistica.HelloApplication;
import com.example.andescargologistica.model.Cliente;
import com.example.andescargologistica.repository.ClienteRepository;
import com.example.andescargologistica.repository.DespachoRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML private BorderPane rootPane;
    @FXML private Button btnNavDespachos;
    @FXML private Button btnNavClientes;
    @FXML private Label lblVistaActual;
    @FXML private StackPane contenedorVistas;

    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final DespachoRepository despachoRepository = new DespachoRepository();

    @FXML
    public void initialize() {
        mostrarDespachos();
    }

    @FXML
    public void mostrarDespachos() {
        cargarVistaDespachos(null);
    }

    @FXML
    public void mostrarClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("clientes-view.fxml"));
            Parent vista = loader.load();

            ClientesController controller = loader.getController();
            controller.inicializar(clienteRepository, this);

            contenedorVistas.getChildren().setAll(vista);
            lblVistaActual.setText("Vista actual: Clientes");
            actualizarEstilosNavegacion(false);
        } catch (IOException e) {
            lblVistaActual.setText("Error al cargar vista de clientes: " + e.getMessage());
        }
    }

    public void abrirDespachosParaCliente(Cliente cliente) {
        cargarVistaDespachos(cliente);
    }

    private void cargarVistaDespachos(Cliente clientePreseleccionado) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("despachos-view.fxml"));
            Parent vista = loader.load();

            DespachosController controller = loader.getController();
            controller.inicializar(despachoRepository, clienteRepository, clientePreseleccionado);

            contenedorVistas.getChildren().setAll(vista);
            lblVistaActual.setText("Vista actual: Despachos");
            actualizarEstilosNavegacion(true);
        } catch (IOException e) {
            lblVistaActual.setText("Error al cargar vista de despachos: " + e.getMessage());
        }
    }

    private void actualizarEstilosNavegacion(boolean despachosActivo) {
        String estiloActivo = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
        String estiloInactivo = "-fx-background-color: #374151; -fx-text-fill: white;";

        btnNavDespachos.setStyle(despachosActivo ? estiloActivo : estiloInactivo);
        btnNavClientes.setStyle(despachosActivo ? estiloInactivo : estiloActivo);
    }
}
