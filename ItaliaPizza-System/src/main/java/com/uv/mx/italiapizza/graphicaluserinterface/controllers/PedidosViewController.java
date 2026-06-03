/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.utils.SesionSistema;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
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

/**
 *
 * @author andre
 */
public class PedidosViewController {
    private static final Logger LOGGER = Logger.getLogger(PedidosViewController.class.getName());

    @FXML
    private Label empleadoActivoLabel;
    @FXML
    private Label horaAccesoLabel;
    @FXML
    private Button exportarCsvButton;
    @FXML
    private Button nuevoPedidoButton;
    @FXML
    private TextField buscarPedidoTextField;
    @FXML
    private ComboBox<String> estatusComboBox;
    @FXML
    private DatePicker fechaDatePicker;
    @FXML
    private ComboBox<String> clientesComboBox;
    @FXML
    private VBox contenedorPedidosVBox;
    @FXML
    private MenuItem usuariosMenuItem;
    @FXML
    private MenuItem cerrarSesionMenuItem;
    @FXML
    private MenuItem productosMenuItem;
    @FXML
    private MenuItem validacionInventariosMenuItem;
    @FXML
    private MenuItem pedidosMenuItem;
    @FXML
    private MenuItem acercaDeMenuItem;
    @FXML 
    private ScrollPane pedidosScrollPane;

    @FXML
    private void initialize() {
        configurarTrazabilidadSesion();
        cargarCombosFiltros();
        
        cerrarSesionMenuItem.setOnAction(event -> procesarCierreSesion());
        acercaDeMenuItem.setOnAction(event -> abrirVentanaAcercaDe());
        nuevoPedidoButton.setOnAction(event -> abrirFormularioNuevoPedido());
        
        cargarTarjetasPedidosDemo();
    }

    private void configurarTrazabilidadSesion() {
        SesionSistema sesion = SesionSistema.getInstancia();
        EmpleadoDTO empleado = sesion.getEmpleadoAutenticado();

        if (empleado != null) {
            String nombreCompleto = empleado.getNombre() + " " + empleado.getApellidoPaterno();
            empleadoActivoLabel.setText("👤 Usuario: " + nombreCompleto + " (" + empleado.getTipoUsuario() + ")");
            horaAccesoLabel.setText("⏱ Acceso: " + sesion.getHoraInicioSesionFormateada());
        } else {
            empleadoActivoLabel.setText("👤 Usuario: Modo Desarrollo");
            horaAccesoLabel.setText("⏱ Acceso: Temporal");
        }
    }

    private void cargarCombosFiltros() {
        estatusComboBox.setItems(javafx.collections.FXCollections.observableArrayList("Todos los estatus", "En Proceso", "Entregado", "Cancelar"));
        clientesComboBox.setItems(javafx.collections.FXCollections.observableArrayList("Todos los clientes"));
    }

    private void cargarTarjetasPedidosDemo() {
        contenedorPedidosVBox.getChildren().clear();
        
        AnchorPane tarjeta1 = crearTarjetaPedido("Pedido #1", "Entregado", "#2ECC71", "María González López", "10/5/2026, 2:30:00 p.m.", "• Pizza Margarita x2 - $300\n• Refresco Cola x2 - $50", "$350", true);     
        AnchorPane tarjeta2 = crearTarjetaPedido("Pedido #2", "En Proceso", "#F1C40F", "Carlos Ramírez Sánchez", "12/5/2026, 12:00:00 p.m.", "• Pizza Pepperoni x1 - $180\n• Alitas BBQ x1 - $120", "$300", false);
        
        contenedorPedidosVBox.getChildren().addAll(tarjeta1, tarjeta2);
    }

    private AnchorPane crearTarjetaPedido(String noPedido, String textoEstatus, String colorHexEstatus, 
                                          String cliente, String fecha, String productos, String total, boolean esEntregado) {
        
        AnchorPane tarjetaRoot = new AnchorPane();
        tarjetaRoot.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: #E2E8F0; -fx-padding: 20;");
        tarjetaRoot.setPrefWidth(990.0);

        VBox layoutVertical = new VBox(15);
        AnchorPane.setTopAnchor(layoutVertical, 0.0);
        AnchorPane.setBottomAnchor(layoutVertical, 0.0);
        AnchorPane.setLeftAnchor(layoutVertical, 0.0);
        AnchorPane.setRightAnchor(layoutVertical, 0.0);

        HBox filaSuperior = new HBox(10);
        filaSuperior.setAlignment(Pos.CENTER_LEFT);
        
        Label lblNum = new Label(noPedido);
        lblNum.setFont(Font.font("System", javafx.scene.text.FontWeight.BOLD, 16));
        
        Label lblBadge = new Label(textoEstatus);
        lblBadge.setStyle("-fx-background-color: " + colorHexEstatus + "; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 2 10; -fx-font-size: 11; -fx-font-weight: bold;");
        
        Label lblTotal = new Label(total);
        lblTotal.setFont(Font.font("System", javafx.scene.text.FontWeight.BOLD, 18));
        lblTotal.setTextFill(javafx.scene.paint.Color.web("#E67E22"));
        
        HBox contenedorIzquierdo = new HBox(12, lblNum, lblBadge);
        contenedorIzquierdo.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(contenedorIzquierdo, Priority.ALWAYS);
        
        HBox contenedorDerecho = new HBox(lblTotal);
        contenedorDerecho.setAlignment(Pos.CENTER_RIGHT);
        
        filaSuperior.getChildren().addAll(contenedorIzquierdo, contenedorDerecho);

        VBox bloqueDatos = new VBox(4);
        Label lblCliente = new Label("Cliente: " + cliente);
        lblCliente.setStyle("-fx-text-fill: #475569; -fx-font-weight: bold;");
        Label lblFecha = new Label("Fecha: " + fecha);
        lblFecha.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12;");
        bloqueDatos.getChildren().addAll(lblCliente, lblFecha);

        VBox bloqueProductos = new VBox(5);
        bloqueProductos.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8; -fx-padding: 12; -fx-border-color: #F1F5F9; -fx-border-radius: 8;");
        Label lblTituloProd = new Label("Productos:");
        lblTituloProd.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748B; -fx-font-size: 12;");
        Label lblDesglose = new Label(productos);
        lblDesglose.setStyle("-fx-text-fill: #334155; -fx-font-size: 13;");
        bloqueProductos.getChildren().addAll(lblTituloProd, lblDesglose);

        HBox filaBotones = new HBox(10);
        filaBotones.setAlignment(Pos.CENTER_LEFT);

        Button btnEditar = new Button("✏ Editar");
        btnEditar.setStyle("-fx-background-color: #EFF6FF; -fx-text-fill: #2563EB; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12;");

        Button btnBitacora = new Button("📋 Ver Bitácora");
        btnBitacora.setStyle("-fx-background-color: #F5F3FF; -fx-text-fill: #7C3AED; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12;");

        if (esEntregado) {
            filaBotones.getChildren().addAll(btnEditar, btnBitacora);
        } else {
            Button btnEntregar = new Button("✓ Marcar Entregado");
            btnEntregar.setStyle("-fx-background-color: #ECFDF5; -fx-text-fill: #059669; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12;");

            Button btnCancelar = new Button("✕ Cancelar");
            btnCancelar.setStyle("-fx-background-color: #FEF2F2; -fx-text-fill: #DC2626; -fx-cursor: hand; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 6 12;");

            filaBotones.getChildren().addAll(btnEditar, btnEntregar, btnCancelar, btnBitacora);
        }

        layoutVertical.getChildren().addAll(filaSuperior, bloqueDatos, bloqueProductos, filaBotones);
        tarjetaRoot.getChildren().add(layoutVertical);

        return tarjetaRoot;
    }

    private void abrirFormularioNuevoPedido() {
        LOGGER.log(Level.INFO, "Abriendo formulario para levantar una nueva comanda corporativa.");
    }

    private void abrirVentanaAcercaDe() {
        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/fxml/AcercaDeView.fxml"));
            Parent raizAcercaDe = cargadorVista.load();
            Stage escenarioModal = new Stage();
            escenarioModal.setTitle("Italia Pizza - Acerca del Sistema");
            Scene escenaCreditos = new Scene(raizAcercaDe);
            escenarioModal.setScene(escenaCreditos);
            Stage escenarioPrincipal = (Stage) pedidosScrollPane.getScene().getWindow();
            escenarioModal.initOwner(escenarioPrincipal);
            escenarioModal.initModality(Modality.WINDOW_MODAL);
            escenarioModal.setResizable(false);
            escenarioModal.centerOnScreen();
            escenarioModal.showAndWait();
        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Fallo de infraestructura: No se pudo inflar /fxml/AcercaDeView.fxml", excepcionCarga);
        }
    }

    @FXML
    private void manejarRegresarMenuPrincipal() {
        String rutaRegresoFxml = "";
        String tituloVentana = "";

        SesionSistema sesion = SesionSistema.getInstancia();
        EmpleadoDTO empleado = sesion.getEmpleadoAutenticado();

        if (empleado != null && "Cajero".equalsIgnoreCase(empleado.getTipoUsuario())) {
            rutaRegresoFxml = "/fxml/MenuCajeroView.fxml";
            tituloVentana = "Italia Pizza - Panel de Ventas (Caja)";
        } else {
            rutaRegresoFxml = "/fxml/UsuariosView.fxml";
            tituloVentana = "Italia Pizza - Gestión de Usuarios";
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaRegresoFxml));
            Parent raizRegreso = cargador.load();

            Stage escenarioActual = (Stage) pedidosScrollPane.getScene().getWindow();
            Scene escenaNueva = new Scene(raizRegreso, 1100, 700);

            escenarioActual.setTitle(tituloVentana);
            escenarioActual.setScene(escenaNueva);
            escenarioActual.centerOnScreen();

            LOGGER.log(Level.INFO, "Navegación de retorno completada con éxito hacia: {0}", rutaRegresoFxml);
        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Error crítico de E/S al intentar resolver el retorno inteligente", excepcionCarga);
        }
    }
    
    private void procesarCierreSesion() {
        SesionSistema.getInstancia().cerrarSesion();
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            Parent raizLogin = cargador.load();
            Stage escenarioActual = (Stage) pedidosScrollPane.getScene().getWindow();
            Scene escenaLogin = new Scene(raizLogin, 800, 600);
            escenarioActual.setTitle("Italia Pizza - Inicio de Sesión");
            escenarioActual.setScene(escenaLogin);
            escenarioActual.centerOnScreen();
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Fallo de E/S al intentar volver al formulario de Login", ex);
        }
    }
}