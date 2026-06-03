package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.dataaccessobject.PedidoDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.DetallePedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;
import com.uv.mx.italiapizza.logic.utils.SesionSistema;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class PedidosViewController {

    private static final Logger LOGGER =
            Logger.getLogger(PedidosViewController.class.getName());

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    @FXML private Label empleadoActivoLabel;
    @FXML private Label horaAccesoLabel;
    @FXML private Button exportarCsvButton;
    @FXML private Button nuevoPedidoButton;
    @FXML private TextField buscarPedidoTextField;
    @FXML private ComboBox<String> estatusComboBox;
    @FXML private DatePicker fechaDatePicker;
    @FXML private ComboBox<String> clientesComboBox;
    @FXML private VBox contenedorPedidosVBox;
    @FXML private MenuItem cerrarSesionMenuItem;
    @FXML private MenuItem acercaDeMenuItem;
    @FXML private ScrollPane pedidosScrollPane;

    @FXML
    private void initialize() {
        configurarTrazabilidadSesion();
        cargarCombosFiltros();
        configurarEventos();
        cargarPedidosDesdeBaseDatos();
    }

    private void configurarEventos() {
        cerrarSesionMenuItem.setOnAction(event -> procesarCierreSesion());
        acercaDeMenuItem.setOnAction(event -> abrirVentanaAcercaDe());
        nuevoPedidoButton.setOnAction(event -> abrirFormularioNuevoPedido());

        buscarPedidoTextField.textProperty().addListener(
                (observable, valorAnterior, valorNuevo) -> cargarPedidosDesdeBaseDatos()
        );

        estatusComboBox.setOnAction(event -> cargarPedidosDesdeBaseDatos());
        fechaDatePicker.setOnAction(event -> cargarPedidosDesdeBaseDatos());
    }

    private void cargarCombosFiltros() {
        estatusComboBox.getItems().setAll(
                "Todos los estatus",
                ConstantesSistema.PEDIDO_EN_PROCESO,
                ConstantesSistema.PEDIDO_ENTREGADO,
                ConstantesSistema.PEDIDO_CANCELADO
        );
        estatusComboBox.getSelectionModel().selectFirst();

        clientesComboBox.getItems().setAll("Todos los clientes");
        clientesComboBox.getSelectionModel().selectFirst();
    }

    private void cargarPedidosDesdeBaseDatos() {
        String criterio = buscarPedidoTextField.getText();
        String estatus = obtenerEstatusSeleccionado();
        LocalDate fecha = fechaDatePicker.getValue();

        try {
            List<PedidoDTO> pedidos = pedidoDAO.buscarPedidos(
                    criterio,
                    estatus,
                    fecha,
                    0
            );

            mostrarPedidos(pedidos);
        } catch (ExcepcionSistemaBaseDatos excepcion) {
            mostrarAlertaError(
                    "No fue posible cargar los pedidos.",
                    excepcion.getMessage()
            );
        }
    }

    private String obtenerEstatusSeleccionado() {
        String estatus = "";

        if (estatusComboBox.getValue() != null
                && !"Todos los estatus".equals(estatusComboBox.getValue())) {
            estatus = estatusComboBox.getValue();
        }

        return estatus;
    }

    private void mostrarPedidos(List<PedidoDTO> pedidos) {
        contenedorPedidosVBox.getChildren().clear();

        if (pedidos.isEmpty()) {
            Label mensaje = new Label("No se encontraron pedidos.");
            mensaje.setStyle("-fx-text-fill: #64748B; -fx-font-size: 15;");
            contenedorPedidosVBox.getChildren().add(mensaje);
        } else {
            for (PedidoDTO pedido : pedidos) {
                contenedorPedidosVBox.getChildren().add(
                        crearTarjetaPedido(pedido)
                );
            }
        }
    }

    private AnchorPane crearTarjetaPedido(PedidoDTO pedido) {
        AnchorPane tarjetaRoot = new AnchorPane();
        tarjetaRoot.setStyle(
                "-fx-background-color: #FFFFFF;"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: #E2E8F0;"
                + "-fx-padding: 20;"
        );
        tarjetaRoot.setPrefWidth(990.0);

        VBox layoutVertical = new VBox(15);
        AnchorPane.setTopAnchor(layoutVertical, 0.0);
        AnchorPane.setBottomAnchor(layoutVertical, 0.0);
        AnchorPane.setLeftAnchor(layoutVertical, 0.0);
        AnchorPane.setRightAnchor(layoutVertical, 0.0);

        Label numeroPedido = new Label("Pedido #" + pedido.getIdPedido());
        numeroPedido.setFont(Font.font(
                "System",
                javafx.scene.text.FontWeight.BOLD,
                16
        ));

        Label etiquetaEstatus = new Label(pedido.getEstatusPedido());
        etiquetaEstatus.setStyle(
                "-fx-background-color: " + obtenerColorEstatus(pedido.getEstatusPedido()) + ";"
                + "-fx-text-fill: white;"
                + "-fx-background-radius: 10;"
                + "-fx-padding: 2 10;"
                + "-fx-font-size: 11;"
                + "-fx-font-weight: bold;"
        );

        Label total = new Label("$" + pedido.getTotalPagar());
        total.setFont(Font.font(
                "System",
                javafx.scene.text.FontWeight.BOLD,
                18
        ));
        total.setTextFill(javafx.scene.paint.Color.web("#E67E22"));

        HBox ladoIzquierdo = new HBox(12, numeroPedido, etiquetaEstatus);
        ladoIzquierdo.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(ladoIzquierdo, Priority.ALWAYS);

        HBox ladoDerecho = new HBox(total);
        ladoDerecho.setAlignment(Pos.CENTER_RIGHT);

        HBox filaSuperior = new HBox(10, ladoIzquierdo, ladoDerecho);
        filaSuperior.setAlignment(Pos.CENTER_LEFT);

        Label cliente = new Label("Cliente: " + obtenerNombreCliente(pedido));
        cliente.setStyle("-fx-text-fill: #475569; -fx-font-weight: bold;");

        Label fecha = new Label("Fecha: " + formatearFechaPedido(pedido));
        fecha.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12;");

        VBox bloqueDatos = new VBox(4, cliente, fecha);

        Label tituloProductos = new Label("Productos:");
        tituloProductos.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-text-fill: #64748B;"
                + "-fx-font-size: 12;"
        );

        Label desgloseProductos = new Label(obtenerDesgloseProductos(pedido));
        desgloseProductos.setStyle("-fx-text-fill: #334155; -fx-font-size: 13;");

        VBox bloqueProductos = new VBox(5, tituloProductos, desgloseProductos);
        bloqueProductos.setStyle(
                "-fx-background-color: #F8FAFC;"
                + "-fx-background-radius: 8;"
                + "-fx-padding: 12;"
                + "-fx-border-color: #F1F5F9;"
                + "-fx-border-radius: 8;"
        );

        HBox filaBotones = crearBotonesPedido(pedido);

        layoutVertical.getChildren().addAll(
                filaSuperior,
                bloqueDatos,
                bloqueProductos,
                filaBotones
        );

        tarjetaRoot.getChildren().add(layoutVertical);

        return tarjetaRoot;
    }

    private HBox crearBotonesPedido(PedidoDTO pedido) {
        HBox filaBotones = new HBox(10);
        filaBotones.setAlignment(Pos.CENTER_LEFT);

        Button editarButton = new Button("✏ Editar");
        editarButton.setStyle(obtenerEstiloBoton("#EFF6FF", "#2563EB"));
        editarButton.setOnAction(event -> abrirFormularioEditarPedido(pedido));

        Button bitacoraButton = new Button("📋 Ver Bitácora");
        bitacoraButton.setStyle(obtenerEstiloBoton("#F5F3FF", "#7C3AED"));
        bitacoraButton.setOnAction(event -> abrirBitacoraPedido(pedido));

        if (ConstantesSistema.PEDIDO_EN_PROCESO.equalsIgnoreCase(
                pedido.getEstatusPedido())) {

            Button entregarButton = new Button("✓ Marcar Entregado");
            entregarButton.setStyle(obtenerEstiloBoton("#ECFDF5", "#059669"));
            entregarButton.setOnAction(
                    event -> cambiarEstatusPedido(
                            pedido,
                            ConstantesSistema.PEDIDO_ENTREGADO
                    )
            );

            Button cancelarButton = new Button("✕ Cancelar");
            cancelarButton.setStyle(obtenerEstiloBoton("#FEF2F2", "#DC2626"));
            cancelarButton.setOnAction(
                    event -> cambiarEstatusPedido(
                            pedido,
                            ConstantesSistema.PEDIDO_CANCELADO
                    )
            );

            filaBotones.getChildren().addAll(
                    editarButton,
                    entregarButton,
                    cancelarButton,
                    bitacoraButton
            );
        } else {
            filaBotones.getChildren().addAll(editarButton, bitacoraButton);
        }

        return filaBotones;
    }

    private void cambiarEstatusPedido(PedidoDTO pedido, String nuevoEstatus) {
        EmpleadoDTO empleado = SesionSistema
                .getInstancia()
                .getEmpleadoAutenticado();

        if (empleado == null) {
            mostrarAlertaError(
                    "No hay empleado activo.",
                    "Inicia sesión para cambiar el estatus del pedido."
            );
        } else {
            try {
                pedidoDAO.modificarEstatusPedido(
                        pedido.getIdPedido(),
                        nuevoEstatus,
                        empleado.getIdUsuario()
                );

                cargarPedidosDesdeBaseDatos();
            } catch (ExcepcionSistemaBaseDatos excepcion) {
                mostrarAlertaError(
                        "No fue posible cambiar el estatus.",
                        excepcion.getMessage()
                );
            }
        }
    }

    private void abrirFormularioNuevoPedido() {
        abrirVentanaModal("/fxml/NuevoPedidoView.fxml", "Nuevo Pedido");
        cargarPedidosDesdeBaseDatos();
    }

    private void abrirFormularioEditarPedido(PedidoDTO pedido) {
        abrirVentanaModal("/fxml/EditarPedidoView.fxml", "Editar Pedido");
        cargarPedidosDesdeBaseDatos();
    }

    private void abrirBitacoraPedido(PedidoDTO pedido) {
        abrirVentanaModal("/fxml/BitacoraPedidoView.fxml", "Bitácora del Pedido");
    }

    private void abrirVentanaModal(String rutaFxml, String titulo) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent raiz = cargador.load();

            Stage modal = new Stage();
            modal.setTitle(titulo);
            modal.setScene(new Scene(raiz));
            modal.initOwner(pedidosScrollPane.getScene().getWindow());
            modal.initModality(Modality.WINDOW_MODAL);
            modal.setResizable(false);
            modal.centerOnScreen();
            modal.showAndWait();
        } catch (IOException excepcion) {
            LOGGER.log(Level.SEVERE, "No fue posible abrir la ventana.", excepcion);
            mostrarAlertaError(
                    "No fue posible abrir la ventana.",
                    "Verifica que exista el archivo FXML: " + rutaFxml
            );
        }
    }

    private String obtenerNombreCliente(PedidoDTO pedido) {
        String nombre = "Sin cliente";

        if (pedido.getCliente() != null
                && pedido.getCliente().getNombre() != null) {
            nombre = pedido.getCliente().getNombre();
        }

        return nombre;
    }

    private String formatearFechaPedido(PedidoDTO pedido) {
        String fechaFormateada = "";

        if (pedido.getFechaPedido() != null) {
            fechaFormateada = pedido.getFechaPedido().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            );
        }

        return fechaFormateada;
    }

    private String obtenerDesgloseProductos(PedidoDTO pedido) {
        StringBuilder desglose = new StringBuilder();

        for (DetallePedidoDTO detalle : pedido.getDetalles()) {
            String nombreProducto = "Producto";

            if (detalle.getProducto() != null
                    && detalle.getProducto().getNombreProducto() != null) {
                nombreProducto = detalle.getProducto().getNombreProducto();
            }

            desglose.append("• ")
                    .append(nombreProducto)
                    .append(" x")
                    .append(detalle.getCantidadPedido())
                    .append(" - $")
                    .append(detalle.getPrecioSubTotal())
                    .append("\n");
        }

        return desglose.toString();
    }

    private String obtenerColorEstatus(String estatus) {
        String color = "#F1C40F";

        if (ConstantesSistema.PEDIDO_ENTREGADO.equalsIgnoreCase(estatus)) {
            color = "#2ECC71";
        } else if (ConstantesSistema.PEDIDO_CANCELADO.equalsIgnoreCase(estatus)) {
            color = "#E74C3C";
        }

        return color;
    }

    private String obtenerEstiloBoton(String fondo, String texto) {
        return "-fx-background-color: " + fondo + ";"
                + "-fx-text-fill: " + texto + ";"
                + "-fx-cursor: hand;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 6;"
                + "-fx-padding: 6 12;";
    }

    private void configurarTrazabilidadSesion() {
        SesionSistema sesion = SesionSistema.getInstancia();
        EmpleadoDTO empleado = sesion.getEmpleadoAutenticado();

        if (empleado != null) {
            String nombreCompleto = empleado.getNombre()
                    + " "
                    + empleado.getApellidoPaterno();

            empleadoActivoLabel.setText(
                    "👤 Usuario: "
                    + nombreCompleto
                    + " ("
                    + empleado.getTipoUsuario()
                    + ")"
            );
            horaAccesoLabel.setText(
                    "⏱ Acceso: "
                    + sesion.getHoraInicioSesionFormateada()
            );
        } else {
            empleadoActivoLabel.setText("👤 Usuario: Modo Desarrollo");
            horaAccesoLabel.setText("⏱ Acceso: Temporal");
        }
    }

    private void abrirVentanaAcercaDe() {
        abrirVentanaModal(
                "/fxml/AcercaDeView.fxml",
                "Italia Pizza - Acerca del Sistema"
        );
    }

    @FXML
    private void manejarRegresarMenuPrincipal() {
        String rutaRegresoFxml = "/fxml/UsuariosView.fxml";
        String tituloVentana = "Italia Pizza - Gestión de Usuarios";

        EmpleadoDTO empleado = SesionSistema
                .getInstancia()
                .getEmpleadoAutenticado();

        if (empleado != null
                && "Cajero".equalsIgnoreCase(empleado.getTipoUsuario())) {
            rutaRegresoFxml = "/fxml/MenuCajeroView.fxml";
            tituloVentana = "Italia Pizza - Panel de Ventas (Caja)";
        }

        cambiarEscena(rutaRegresoFxml, tituloVentana, 1100, 700);
    }

    private void procesarCierreSesion() {
        SesionSistema.getInstancia().cerrarSesion();
        cambiarEscena(
                "/fxml/LoginView.fxml",
                "Italia Pizza - Inicio de Sesión",
                800,
                600
        );
    }

    private void cambiarEscena(
            String rutaFxml,
            String titulo,
            int ancho,
            int alto
    ) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent raiz = cargador.load();

            Stage escenarioActual =
                    (Stage) pedidosScrollPane.getScene().getWindow();

            escenarioActual.setTitle(titulo);
            escenarioActual.setScene(new Scene(raiz, ancho, alto));
            escenarioActual.centerOnScreen();
        } catch (IOException excepcion) {
            LOGGER.log(Level.SEVERE, "No fue posible cambiar de ventana.", excepcion);
            mostrarAlertaError(
                    "No fue posible cambiar de ventana.",
                    "Verifica que exista el archivo FXML: " + rutaFxml
            );
        }
    }

    private void mostrarAlertaError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Italia Pizza");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}