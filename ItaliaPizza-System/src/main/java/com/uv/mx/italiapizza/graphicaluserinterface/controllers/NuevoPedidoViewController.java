package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.dataaccessobject.ClienteDAO;
import com.uv.mx.italiapizza.logic.dataaccessobject.PedidoDAO;
import com.uv.mx.italiapizza.logic.dataaccessobject.ProductoDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.DetallePedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class NuevoPedidoViewController {

    private static final Logger LOGGER = Logger.getLogger(
            NuevoPedidoViewController.class.getName()
    );

    private final ClienteDAO clienteDAO;
    private final ProductoDAO productoDAO;
    private final PedidoDAO pedidoDAO;
    private final ObservableList<ClienteDTO> clientes;
    private final ObservableList<ProductoDTO> productos;
    private final ObservableList<DetallePedidoDTO> detallesPedido;

    @FXML
    private ComboBox<ClienteDTO> clienteComboBox;
    @FXML
    private TextField buscarProductoTextField;
    @FXML
    private ListView<ProductoDTO> productosListView;
    @FXML
    private Spinner<Integer> cantidadSpinner;
    @FXML
    private Button agregarProductoButton;
    @FXML
    private TableView<DetallePedidoDTO> detallePedidoTableView;
    @FXML
    private TableColumn<DetallePedidoDTO, String> productoColumn;
    @FXML
    private TableColumn<DetallePedidoDTO, Integer> cantidadColumn;
    @FXML
    private TableColumn<DetallePedidoDTO, Double> subtotalColumn;
    @FXML
    private Button quitarProductoButton;
    @FXML
    private Label totalLabel;
    @FXML
    private Button cancelarButton;
    @FXML
    private Button guardarPedidoButton;

    public NuevoPedidoViewController() {
        this.clienteDAO = new ClienteDAO();
        this.productoDAO = new ProductoDAO();
        this.pedidoDAO = new PedidoDAO();
        this.clientes = FXCollections.observableArrayList();
        this.productos = FXCollections.observableArrayList();
        this.detallesPedido = FXCollections.observableArrayList();
    }

    @FXML
    private void initialize() {
        configurarTabla();
        configurarControles();
        cargarClientes();
        cargarProductos();
    }

    private void configurarTabla() {
        productoColumn.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(
                        obtenerNombreProducto(celda.getValue())
                )
        );
        cantidadColumn.setCellValueFactory(
                celda -> new ReadOnlyObjectWrapper<>(
                        celda.getValue().getCantidadPedido()
                )
        );
        subtotalColumn.setCellValueFactory(
                celda -> new ReadOnlyObjectWrapper<>(
                        celda.getValue().getPrecioSubTotal()
                )
        );

        detallePedidoTableView.setItems(detallesPedido);
    }

    private void configurarControles() {
        cantidadSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1)
        );

        agregarProductoButton.setOnAction(event -> agregarProducto());
        quitarProductoButton.setOnAction(event -> quitarProducto());
        cancelarButton.setOnAction(event -> cerrarVentana());
        guardarPedidoButton.setOnAction(event -> guardarPedido());

        buscarProductoTextField.textProperty().addListener(
                (observable, valorAnterior, valorNuevo) -> filtrarProductos()
        );
    }

    private void cargarClientes() {
        try {
            clientes.setAll(clienteDAO.obtenerTodos());
            clienteComboBox.setItems(clientes);
        } catch (ExcepcionSistemaBaseDatos excepcion) {
            LOGGER.log(Level.SEVERE, "No fue posible cargar los clientes.", excepcion);
            mostrarError("No fue posible cargar los clientes.", excepcion.getMessage());
        }
    }

    private void cargarProductos() {
        try {
            productos.setAll(productoDAO.obtenerTodos());
            productosListView.setItems(productos);
        } catch (ExcepcionSistemaBaseDatos excepcion) {
            LOGGER.log(Level.SEVERE, "No fue posible cargar los productos.", excepcion);
            mostrarError("No fue posible cargar los productos.", excepcion.getMessage());
        }
    }

    private void filtrarProductos() {
        String criterio = buscarProductoTextField.getText();
        List<ProductoDTO> productosFiltrados = new ArrayList<>();

        if (criterio == null || criterio.trim().isEmpty()) {
            productosListView.setItems(productos);
        } else {
            for (ProductoDTO producto : productos) {
                if (producto.getNombreProducto() != null
                        && producto.getNombreProducto().toLowerCase().contains(
                                criterio.trim().toLowerCase()
                        )) {
                    productosFiltrados.add(producto);
                }
            }

            productosListView.setItems(
                    FXCollections.observableArrayList(productosFiltrados)
            );
        }
    }

    private void agregarProducto() {
        ProductoDTO producto = productosListView.getSelectionModel()
                .getSelectedItem();

        if (producto == null) {
            mostrarError("Producto no seleccionado.", "Selecciona un producto.");
        } else {
            DetallePedidoDTO detalle = crearDetalle(producto);
            detallesPedido.add(detalle);
            actualizarTotal();
        }
    }

    private DetallePedidoDTO crearDetalle(ProductoDTO producto) {
        int cantidad = cantidadSpinner.getValue();
        DetallePedidoDTO detalle = new DetallePedidoDTO();

        detalle.setProducto(producto);
        detalle.setCantidadPedido(cantidad);
        detalle.setPrecioSubTotal(producto.getPrecioUnitorio() * cantidad);

        return detalle;
    }

    private void quitarProducto() {
        DetallePedidoDTO detalle = detallePedidoTableView
                .getSelectionModel()
                .getSelectedItem();

        if (detalle != null) {
            detallesPedido.remove(detalle);
            actualizarTotal();
        }
    }

    private void guardarPedido() {
        ClienteDTO cliente = clienteComboBox.getSelectionModel().getSelectedItem();

        if (cliente == null) {
            mostrarError("Cliente no seleccionado.", "Selecciona un cliente.");
        } else if (detallesPedido.isEmpty()) {
            mostrarError("Pedido vacío.", "Agrega al menos un producto.");
        } else {
            registrarPedido(cliente);
        }
    }

    private void registrarPedido(ClienteDTO cliente) {
        PedidoDTO pedido = new PedidoDTO();

        pedido.setCliente(cliente);
        pedido.setEstatusPedido(ConstantesSistema.PEDIDO_EN_PROCESO);
        pedido.setDetalles(new ArrayList<>(detallesPedido));
        pedido.setTotalPagar(calcularTotal());

        try {
            pedidoDAO.registrarPedido(pedido);
            cerrarVentana();
        } catch (ExcepcionSistemaBaseDatos excepcion) {
            LOGGER.log(Level.SEVERE, "No fue posible registrar el pedido.", excepcion);
            mostrarError("No fue posible registrar el pedido.", excepcion.getMessage());
        }
    }

    private void actualizarTotal() {
        totalLabel.setText(String.format("Total: $%.2f", calcularTotal()));
    }

    private double calcularTotal() {
        double total = 0;

        for (DetallePedidoDTO detalle : detallesPedido) {
            total += detalle.getPrecioSubTotal();
        }

        return total;
    }

    private String obtenerNombreProducto(DetallePedidoDTO detalle) {
        String nombre = "Producto";

        if (detalle != null
                && detalle.getProducto() != null
                && detalle.getProducto().getNombreProducto() != null) {
            nombre = detalle.getProducto().getNombreProducto();
        }

        return nombre;
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) cancelarButton.getScene().getWindow();
        escenario.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Italia Pizza");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}