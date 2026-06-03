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
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * 
 * @author andre
 */
public class MenuCajeroViewController {
    private static final Logger LOGGER = Logger.getLogger(MenuCajeroViewController.class.getName());

    @FXML
    private Label cajeroActivoLabel;
    @FXML
    private Label horaAccesoLabel;
    @FXML
    private Button nuevoPedidoButton;
    @FXML
    private MenuItem cerrarSesionMenuItem;
    @FXML
    private MenuItem historialPedidosMenuItem;
    @FXML
    private MenuItem acercaDeMenuItem;
    @FXML
    private TableView<Object> pedidosActivosTableView;
    @FXML
    private TableColumn<Object, String> idPedidoTableColumn;
    @FXML
    private TableColumn<Object, String> clienteTableColumn;
    @FXML
    private TableColumn<Object, String> totalTableColumn;
    @FXML
    private TableColumn<Object, String> tipoEntregaTableColumn;
    @FXML
    private TableColumn<Object, String> estatusTableColumn;
    @FXML
    private TableColumn<Object, String> accionesTableColumn;


    @FXML
    private void initialize() {
        configurarTrazabilidadSesion();
        configurarFabricasCeldasCaja();

        nuevoPedidoButton.setOnAction(event -> abrirFormularioTomarOrden());
        cerrarSesionMenuItem.setOnAction(event -> procesarCierreSesion());
        acercaDeMenuItem.setOnAction(event -> abrirVentanaAcercaDe());
        
        historialPedidosMenuItem.setOnAction(event -> {
            LOGGER.log(Level.INFO, "Cajero solicitó consultar el historial de ventas del turno.");
        });
    }

    private void configurarTrazabilidadSesion() {
        System.out.println("=== DEPURACIÓN VISTA CAJERO ===");
        System.out.println("¿El empleado en Singleton es null?: " + (com.uv.mx.italiapizza.logic.utils.SesionSistema.getInstancia().getEmpleadoAutenticado() == null));

        SesionSistema sesion = SesionSistema.getInstancia();
        EmpleadoDTO empleado = sesion.getEmpleadoAutenticado();

        if (empleado != null) {
            System.out.println("Vista Cajero leyó con éxito a: " + empleado.getNombre());
            String nombreCompleto = empleado.getNombre() + " " + empleado.getApellidoPaterno();
            cajeroActivoLabel.setText("👤 Cajero: " + nombreCompleto);
            horaAccesoLabel.setText("⏱ Acceso: " + sesion.getHoraInicioSesionFormateada());
        } else {
            System.out.println("Vista Cajero cayó en el ELSE (Llegó vacío)");
            cajeroActivoLabel.setText("👤 Cajero: Modo Desarrollo");
            horaAccesoLabel.setText("⏱ Acceso: Temporal");
        }
        System.out.println("===============================");
    }

    private void configurarFabricasCeldasCaja() {
        LOGGER.log(Level.INFO, "Estructurando fábricas de celdas para el monitoreo de comandas.");
    }

    private void abrirFormularioTomarOrden() {
        LOGGER.log(Level.INFO, "Abriendo el módulo de captura de comandas.");
    }

    private void procesarCierreSesion() {
        SesionSistema.getInstancia().cerrarSesion();
        
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            Parent raizLogin = cargador.load();
            
            Stage escenarioActual = (Stage) nuevoPedidoButton.getScene().getWindow();
            Scene escenaLogin = new Scene(raizLogin, 800, 600);
            
            escenarioActual.setTitle("Italia Pizza - Inicio de Sesión");
            escenarioActual.setScene(escenaLogin);
            escenarioActual.centerOnScreen();
            
            LOGGER.log(Level.INFO, "Sesión cerrada correctamente. Redirigiendo al Login.");
        } catch (IOException ex) {
            LOGGER.log(Level.SEVERE, "No se pudo rediriger al Login tras el cierre de sesión", ex);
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

            Stage escenarioPrincipal = (Stage) nuevoPedidoButton.getScene().getWindow();
            escenarioModal.initOwner(escenarioPrincipal);
            escenarioModal.initModality(Modality.WINDOW_MODAL);

            escenarioModal.setResizable(false);
            escenarioModal.centerOnScreen();
            escenarioModal.showAndWait();

        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Fallo de infraestructura: No se pudo inflar /fxml/AcercaDeView.fxml", excepcionCarga);
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Fallo de Carga");
            alerta.setHeaderText(null);
            alerta.setContentText("No se pudo desplegar la tarjeta de información del equipo.");
            alerta.showAndWait();
        }
    }
}