/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.dataaccessobject.UsuarioDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.UsuarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.utils.SesionSistema;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * 
 * @author andre
 */
public class UsuariosViewController {

    private static final Logger LOGGER = Logger.getLogger(UsuariosViewController.class.getName());
    private final ObservableList<UsuarioDTO> listaUsuariosObservable = FXCollections.observableArrayList();

    @FXML
    private Label administradorActivoLabel;
    @FXML
    private Label horaAccesoLabel;
    @FXML
    private Button nuevoUsuarioButton;
    @FXML
    private TextField buscarUsuarioTextField;
    @FXML
    private TableView<UsuarioDTO> usuariosTableView;
    @FXML
    private TableColumn<UsuarioDTO, String> nombreTableColumn;
    @FXML
    private TableColumn<UsuarioDTO, String> contactoTableColumn;
    @FXML
    private TableColumn<UsuarioDTO, String> direccionTableColumn;
    @FXML
    private TableColumn<UsuarioDTO, String> tipoTableColumn;
    @FXML
    private TableColumn<UsuarioDTO, String> accionesTableColumn;
    @FXML
    private MenuItem acercaDeMenuItem;
    @FXML
    private MenuItem cerrarSesionMenuItem;
    @FXML 
    private MenuItem pedidosMenuItem;
    @FXML 
    private MenuItem productosMenuItem;

    @FXML
    private void initialize() {
        configurarTrazabilidadSesion();
        configurarFabricasCeldasTabla();
        cargarCatalogoUsuarios("");

        buscarUsuarioTextField.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            cargarCatalogoUsuarios(valorNuevo.trim());
        });

        nuevoUsuarioButton.setOnAction(event -> abrirVentanaRegistrarUsuario());
        acercaDeMenuItem.setOnAction(event -> abrirVentanaAcercaDe());
        cerrarSesionMenuItem.setOnAction(event -> procesarCierreSesion());
        pedidosMenuItem.setOnAction(event -> abrirVentanaPedidos());
        productosMenuItem.setOnAction(event -> abrirVentanaRegistrarProducto());
    }

    private void configurarTrazabilidadSesion() {
        SesionSistema sesion = SesionSistema.getInstancia();
        EmpleadoDTO empleado = sesion.getEmpleadoAutenticado();

        if (empleado != null) {
            String nombreCompleto = empleado.getNombre() + " " + empleado.getApellidoPaterno();
            administradorActivoLabel.setText("👤 Administrador: " + nombreCompleto);
            horaAccesoLabel.setText("⏱ Acceso: " + sesion.getHoraInicioSesionFormateada());
        } else {
            administradorActivoLabel.setText("👤 Administrador: Modo Desarrollo");
            horaAccesoLabel.setText("⏱ Acceso: Temporal");
        }
    }
    
    private void abrirVentanaRegistrarProducto() {
        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/fxml/RegistrarProductoView.fxml"));
            Parent raizRegistroProducto = cargadorVista.load();

            Stage escenarioFlotanteModal = new Stage();
            escenarioFlotanteModal.setTitle("Italia Pizza - Registrar Nuevo Producto");
            
            Scene escenaRegistro = new Scene(raizRegistroProducto);
            escenarioFlotanteModal.setScene(escenaRegistro);

            Stage escenarioPrincipal = (Stage) usuariosTableView.getScene().getWindow();
            escenarioFlotanteModal.initOwner(escenarioPrincipal);
            escenarioFlotanteModal.initModality(Modality.WINDOW_MODAL);
            
            escenarioFlotanteModal.setResizable(false);
            escenarioFlotanteModal.centerOnScreen();
            escenarioFlotanteModal.showAndWait();

        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Error crítico de E/S: No se pudo cargar o inflar el recurso /fxml/RegistrarProductoView.fxml", excepcionCarga);
            mostrarAlertaError("Fallo de Infraestructura", 
                    "No se pudo desplegar el formulario de registro de productos. Por favor, intente de nuevo.");
        }
    }

    private void configurarFabricasCeldasTabla() {
        nombreTableColumn.setCellValueFactory(celda -> {
            UsuarioDTO usuario = celda.getValue();
            String nombreCompleto = usuario.getNombre() + " " + 
                                    usuario.getApellidoPaterno() + " " + 
                                    (usuario.getApellidoMaterno() == null ? "" : usuario.getApellidoMaterno());
            return new SimpleStringProperty(nombreCompleto.trim());
        });

        contactoTableColumn.setCellValueFactory(celda -> {
            UsuarioDTO usuario = celda.getValue();
            String datosContacto = "📞 " + usuario.getTelefono() + "\n✉ " + usuario.getEmail();
            return new SimpleStringProperty(datosContacto);
        });

        direccionTableColumn.setCellValueFactory(celda -> 
            new SimpleStringProperty(celda.getValue().getDireccion() + ", " + celda.getValue().getCiudad())
        );

        tipoTableColumn.setCellValueFactory(celda -> 
            new SimpleStringProperty(celda.getValue().getTipoUsuario())
        );

        accionesTableColumn.setCellFactory(columna -> new TableCell<UsuarioDTO, String>() {
            private final Button botonEditar = new Button("✏");
            private final Button botonInactivar = new Button("🗑");
            private final HBox contenedorBotones = new HBox(12, botonEditar, botonInactivar);

            {
                botonEditar.setStyle("-fx-background-color: #34D399; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 4; -fx-padding: 4 8; -fx-font-weight: bold;");
                botonInactivar.setStyle("-fx-background-color: #EF4444; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 4; -fx-padding: 4 8; -fx-font-weight: bold;");
                contenedorBotones.setAlignment(Pos.CENTER);

                botonEditar.setOnAction(event -> {
                    UsuarioDTO usuarioSeleccionado = getTableView().getItems().get(getIndex());
                    abrirVentanaEditarUsuario(usuarioSeleccionado);
                });

                botonInactivar.setOnAction(event -> {
                    UsuarioDTO usuarioSeleccionado = getTableView().getItems().get(getIndex());
                    procesarBajaLogica(usuarioSeleccionado);
                });
            }

            @Override
            protected void updateItem(String elemento, boolean vacio) {
                super.updateItem(elemento, vacio);
                if (vacio) {
                    setGraphic(null);
                } else {
                    setGraphic(contenedorBotones);
                }
            }
        });

        usuariosTableView.setItems(listaUsuariosObservable);
    }

    private void cargarCatalogoUsuarios(String criterio) {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        try {
            listaUsuariosObservable.clear();           
            List<UsuarioDTO> resultadoBusqueda = usuarioDAO.buscarUsuarios(criterio);           
            listaUsuariosObservable.addAll(resultadoBusqueda);         
        } catch (ExcepcionSistemaBaseDatos excepcionBD) {
            LOGGER.log(Level.SEVERE, "Error de persistencia al intentar poblar la tabla de gestión de usuarios", excepcionBD);
            mostrarAlertaError("Error de Comunicación", 
                    "No se pudo actualizar el catálogo de usuarios. Verifique su conexión con el servidor MySQL.");
        }
    }
    
    private void abrirVentanaPedidos() {
        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/fxml/PedidosView.fxml"));
            Parent raizPedidos = cargadorVista.load();

            Stage escenarioActual = (Stage) usuariosTableView.getScene().getWindow();
            Scene escenaPedidos = new Scene(raizPedidos, 1100, 700);

            escenarioActual.setTitle("Italia Pizza - Gestión de Pedidos");
            escenarioActual.setScene(escenaPedidos);
            escenarioActual.centerOnScreen();

            LOGGER.log(Level.INFO, "Administrador navegó hacia el módulo de Pedidos.");
        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Fallo de E/S al intentar cambiar a la vista de Pedidos", excepcionCarga);
            mostrarAlertaError("Error de Navegación", "No se pudo desplegar el entorno de Gestión de Pedidos.");
        }
    }

    private void abrirVentanaRegistrarUsuario() {
        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/fxml/RegistrarUsuarioView.fxml"));
            Parent raizRegistro = cargadorVista.load();

            Stage escenarioFlotanteModal = new Stage();
            escenarioFlotanteModal.setTitle("Italia Pizza - Registrar Nuevo Usuario");
            
            Scene escenaRegistro = new Scene(raizRegistro);
            escenarioFlotanteModal.setScene(escenaRegistro);

            Stage escenarioPrincipal = (Stage) nuevoUsuarioButton.getScene().getWindow();
            escenarioFlotanteModal.initOwner(escenarioPrincipal);
            escenarioFlotanteModal.initModality(Modality.WINDOW_MODAL);
            
            escenarioFlotanteModal.setResizable(false);
            escenarioFlotanteModal.centerOnScreen();
            escenarioFlotanteModal.showAndWait();
            
            cargarCatalogoUsuarios("");

        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Error crítico de E/S: No se pudo cargar o inflar el recurso /fxml/RegistrarUsuarioView.fxml", excepcionCarga);
            mostrarAlertaError("Fallo de Infraestructura", 
                    "No se pudo desplegar el formulario de captura. Por favor, intente de nuevo o contacte a soporte.");
        }
    }

    private void abrirVentanaEditarUsuario(UsuarioDTO usuarioAEditar) {
        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/fxml/RegistrarUsuarioView.fxml"));
            Parent raizRegistro = cargadorVista.load();

            RegistrarUsuarioViewController controladorFormulario = cargadorVista.getController();
            controladorFormulario.configurarModoEdicion(usuarioAEditar);

            Stage escenarioFlotanteModal = new Stage();
            escenarioFlotanteModal.setTitle("Italia Pizza - Editar Usuario");
            
            Scene escenaRegistro = new Scene(raizRegistro);
            escenarioFlotanteModal.setScene(escenaRegistro);

            Stage escenarioPrincipal = (Stage) usuariosTableView.getScene().getWindow();
            escenarioFlotanteModal.initOwner(escenarioPrincipal);
            escenarioFlotanteModal.initModality(Modality.WINDOW_MODAL);
            
            escenarioFlotanteModal.setResizable(false);
            escenarioFlotanteModal.centerOnScreen();
            escenarioFlotanteModal.showAndWait();
            
            cargarCatalogoUsuarios("");

        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Error crítico al intentar inflar el formulario para el modo de edición", excepcionCarga);
            mostrarAlertaError("Fallo de Infraestructura", "No se pudo cargar el entorno de modificación de datos.");
        }
    }

    private void procesarBajaLogica(UsuarioDTO usuarioABorrar) {
        Alert alertaConfirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        alertaConfirmacion.setTitle("Confirmar Baja Lógica");
        alertaConfirmacion.setHeaderText(null);
        alertaConfirmacion.setContentText("¿Está seguro de que desea inactivar al usuario " + 
                usuarioABorrar.getNombre() + "? Esta acción restringirá su acceso inmediato al sistema.");

        Optional<ButtonType> seleccionAdministrador = alertaConfirmacion.showAndWait();
        
        if (seleccionAdministrador.isPresent() && seleccionAdministrador.get() == ButtonType.OK) {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            try {
                boolean exito = usuarioDAO.eliminarUsuario(usuarioABorrar.getIdUsuario());
                
                if (exito) {
                    Alert alertaInformacion = new Alert(Alert.AlertType.INFORMATION);
                    alertaInformacion.setTitle("Baja Procesada");
                    alertaInformacion.setHeaderText(null);
                    alertaInformacion.setContentText("El usuario ha sido inactivado de manera exitosa en el sistema.");
                    alertaInformacion.showAndWait();
                    
                    cargarCatalogoUsuarios("");
                }
            } catch (ExcepcionSistemaBaseDatos excepcionBD) {
                LOGGER.log(Level.SEVERE, "Error al ejecutar la baja lógica del usuario ID: " + usuarioABorrar.getIdUsuario(), excepcionBD);
                mostrarAlertaError("Error de Eliminación", excepcionBD.getMessage());
            }
        }
    }
    
    private void abrirVentanaAcercaDe() {
        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/fxml/AcercaDeView.fxml"));
            Parent raizAcercaDe = cargadorVista.load();

            Stage escenarioModal = new Stage();
            escenarioModal.setTitle("Italia Pizza - Acerca del Sistema");

            Scene escenaCreditos = new Scene(raizAcercaDe);
            escenarioModal.setScene(escenaCreditos);

            Stage escenarioPrincipal = (Stage) usuariosTableView.getScene().getWindow();
            escenarioModal.initOwner(escenarioPrincipal);
            escenarioModal.initModality(Modality.WINDOW_MODAL);

            escenarioModal.setResizable(false);
            escenarioModal.centerOnScreen();
            escenarioModal.showAndWait();

        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Fallo de infraestructura: No se pudo inflar /fxml/AcercaDeView.fxml", excepcionCarga);
            mostrarAlertaError("Fallo de Carga", "No se pudo desplegar la tarjeta de información del equipo.");
        }
    }

    private void procesarCierreSesion() {
        SesionSistema.getInstancia().cerrarSesion();
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            Parent raizLogin = cargador.load();
            
            Stage escenarioActual = (Stage) usuariosTableView.getScene().getWindow();
            Scene escenaLogin = new Scene(raizLogin, 800, 600);
            
            escenarioActual.setTitle("Italia Pizza - Inicio de Sesión");
            escenarioActual.setScene(escenaLogin);
            escenarioActual.centerOnScreen();
            
            LOGGER.log(Level.INFO, "Sesión del Administrador destruida con éxito. Redirigiendo al Login.");
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "Fallo de E/S al intentar volver al formulario de Login", ex);
        }
    }

    private void mostrarAlertaError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}