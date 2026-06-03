package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.dataaccessobject.PedidoDAO;
import com.uv.mx.italiapizza.logic.dataaccessobject.ProductoDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.DetallePedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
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
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EditarPedidoViewController {

    private static final Logger LOGGER = Logger.getLogger(
            EditarPedidoViewController.class.getName()
    );

    private final ProductoDAO productoDAO;
    private final PedidoDAO pedidoDAO;
    private final ObservableList<ProductoDTO> productos;
    private final ObservableList<DetallePedidoDTO> detallesPedido;

    private PedidoDTO pedidoSeleccionado;

    @FXML
    private Label tituloPedidoLabel;
    @FXML
    private Label clienteLabel;
    @FXML
    private Label estatusLabel;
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
    private Button guardarCambiosButton;

    public EditarPedidoViewController() {
        this.productoDAO = new ProductoDAO();
        this.pedidoDAO = new PedidoDAO();
        this.productos = FXCollections.observableArrayList();
        this.detallesPedido = FXCollections.observableArrayList();
    }

    @FXML
    private void initialize() {
        configurarTabla();
        configurarControles();
        cargarProductos();
    }

    public void inicializarPedido(PedidoDTO pedido) {
        this.pedidoSeleccionado = pedido;
        cargarDatosPedido();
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
        guardarCambiosButton.setOnAction(event -> guardarCambios());

        buscarProductoTextField.textProperty().addListener(
                (observable, valorAnterior, valorNuevo) -> filtrarProductos()
        );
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

    private void cargarDatosPedido() {
        if (pedidoSeleccionado != null) {
            tituloPedidoLabel.setText("Editar Pedido #" + pedidoSeleccionado.getIdPedido());
            clienteLabel.setText("Cliente: " + obtenerNombreCliente());
            estatusLabel.setText("Estatus: " + pedidoSeleccionado.getEstatusPedido());

            detallesPedido.clear();
            detallesPedido.addAll(pedidoSeleccionado.getDetalles());
            actualizarTotal();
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

    private void guardarCambios() {
        if (pedidoSeleccionado == null) {
            mostrarError("Pedido no cargado.", "No se recibió el pedido a editar.");
        } else if (detallesPedido.isEmpty()) {
            mostrarError("Pedido vacío.", "El pedido debe tener al menos un producto.");
        } else {
            editarPedido();
        }
    }

    private void editarPedido() {
        pedidoSeleccionado.setDetalles(new ArrayList<>(detallesPedido));
        pedidoSeleccionado.setTotalPagar(calcularTotal());

        try {
            pedidoDAO.editarProductosPedido(pedidoSeleccionado);
            cerrarVentana();
        } catch (ExcepcionSistemaBaseDatos excepcion) {
            LOGGER.log(Level.SEVERE, "No fue posible editar el pedido.", excepcion);
            mostrarError("No fue posible editar el pedido.", excepcion.getMessage());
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

    private String obtenerNombreCliente() {
        String nombre = "Sin cliente";

        if (pedidoSeleccionado.getCliente() != null
                && pedidoSeleccionado.getCliente().getNombre() != null) {
            nombre = pedidoSeleccionado.getCliente().getNombre();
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