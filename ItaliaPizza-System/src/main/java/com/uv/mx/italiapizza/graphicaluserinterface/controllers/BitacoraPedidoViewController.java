package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.dataaccessobject.PedidoDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.BitacoraEstatusDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

public class BitacoraPedidoViewController {

    private static final Logger LOGGER = Logger.getLogger(
            BitacoraPedidoViewController.class.getName()
    );

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PedidoDAO pedidoDAO;
    private PedidoDTO pedidoSeleccionado;

    @FXML
    private Label tituloBitacoraLabel;
    @FXML
    private Label pedidoLabel;
    @FXML
    private TableView<BitacoraEstatusDTO> bitacoraTableView;
    @FXML
    private TableColumn<BitacoraEstatusDTO, String> fechaColumn;
    @FXML
    private TableColumn<BitacoraEstatusDTO, String> estatusColumn;
    @FXML
    private TableColumn<BitacoraEstatusDTO, String> empleadoColumn;
    @FXML
    private TableColumn<BitacoraEstatusDTO, String> usuarioColumn;
    @FXML
    private Button cerrarButton;

    public BitacoraPedidoViewController() {
        this.pedidoDAO = new PedidoDAO();
    }

    @FXML
    private void initialize() {
        configurarTabla();
        cerrarButton.setOnAction(event -> cerrarVentana());
    }

    public void inicializarPedido(PedidoDTO pedido) {
        this.pedidoSeleccionado = pedido;
        pedidoLabel.setText("Pedido: #" + pedido.getIdPedido());
        cargarBitacora();
    }

    private void configurarTabla() {
        fechaColumn.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(
                        obtenerFechaBitacora(celda.getValue())
                )
        );
        estatusColumn.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(
                        celda.getValue().getHistorialEstatus()
                )
        );
        empleadoColumn.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(
                        obtenerNombreEmpleado(celda.getValue())
                )
        );
        usuarioColumn.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(
                        obtenerUsuarioEmpleado(celda.getValue())
                )
        );
    }

    private void cargarBitacora() {
        if (pedidoSeleccionado != null) {
            try {
                List<BitacoraEstatusDTO> bitacoras =
                        pedidoDAO.obtenerBitacoraPedido(
                                pedidoSeleccionado.getIdPedido()
                        );

                bitacoraTableView.setItems(
                        FXCollections.observableArrayList(bitacoras)
                );
            } catch (ExcepcionSistemaBaseDatos excepcion) {
                LOGGER.log(Level.SEVERE, "No fue posible cargar la bitácora.", excepcion);
                mostrarError("No fue posible cargar la bitácora.", excepcion.getMessage());
            }
        }
    }

    private String obtenerFechaBitacora(BitacoraEstatusDTO bitacora) {
        String fecha = "";

        if (bitacora.getFechaAsignacion() != null) {
            fecha = bitacora.getFechaAsignacion().format(FORMATO_FECHA);
        }

        return fecha;
    }

    private String obtenerNombreEmpleado(BitacoraEstatusDTO bitacora) {
        String nombre = "";

        if (bitacora.getEmpleado() != null
                && bitacora.getEmpleado().getNombre() != null) {
            nombre = bitacora.getEmpleado().getNombre();
        }

        return nombre;
    }

    private String obtenerUsuarioEmpleado(BitacoraEstatusDTO bitacora) {
        String usuario = "";

        if (bitacora.getEmpleado() != null
                && bitacora.getEmpleado().getNombreUsuario() != null) {
            usuario = bitacora.getEmpleado().getNombreUsuario();
        }

        return usuario;
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) cerrarButton.getScene().getWindow();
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