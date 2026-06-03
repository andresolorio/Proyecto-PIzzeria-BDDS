/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.controllers.AutenticacionControlador;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;
import com.uv.mx.italiapizza.logic.utils.EncriptarContraseña;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * 
 * @author andre
 */
public class LoginViewController {

    private static final Logger LOGGER = Logger.getLogger(LoginViewController.class.getName());

    @FXML
    private TextField usuarioTextField;
    @FXML
    private PasswordField contrasenaPasswordField;
    @FXML
    private Button iniciarSesionButton;

    @FXML
    private void initialize() {
        iniciarSesionButton.setOnAction(event -> manejarInicioSesion());
    }

    private void manejarInicioSesion() {
        String usuarioIngresado = usuarioTextField.getText().trim();
        String contrasenaIngresada = contrasenaPasswordField.getText().trim();

        if (usuarioIngresado.isEmpty() || contrasenaIngresada.isEmpty()) {
            mostrarAlertaAdvertencia("Campos Vacíos", "Por favor, ingrese tanto su correo electrónico como su contraseña.");
            return;
        }

        try {
            String contrasenaCifrada = EncriptarContraseña.hashearContraseña(contrasenaIngresada);

            AutenticacionControlador autenticacionControlador = new AutenticacionControlador();
            String rolObtenido = autenticacionControlador.iniciarSesion(usuarioIngresado, contrasenaCifrada);

            if (rolObtenido.equals(ConstantesSistema.ACCESO_DENEGADO)) {
                mostrarAlertaError("Acceso Rechazado", "Las credenciales ingresadas son incorrectas o la cuenta se encuentra inactiva.");
            } else {
                mostrarAlertaInformacion("Sesión Autorizada", "Bienvenido al sistema. Rol: " + rolObtenido);            
                redirigirPorRol(rolObtenido);
            }

        } catch (ExcepcionSistemaBaseDatos excepcionBD) {
            mostrarAlertaError("Error de Conexión", excepcionBD.getMessage());
        }
    }

    private void redirigirPorRol(String rolObtenido) {
        String rutaFxml = "";
        String tituloVentana = "";

        if (rolObtenido.equals(ConstantesSistema.ROL_CAJERO)) {
            rutaFxml = "/fxml/MenuCajeroView.fxml";
            tituloVentana = "Italia Pizza - Panel de Ventas (Caja)";
        } else {
            rutaFxml = "/fxml/UsuariosView.fxml";
            tituloVentana = "Italia Pizza - Gestión de Usuarios";
        }

        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent raizCargada = cargadorVista.load();          
            
            Stage escenarioActual = (Stage) iniciarSesionButton.getScene().getWindow();         
            Scene escenaNueva = new Scene(raizCargada, 1100, 700);
            
            escenarioActual.setTitle(tituloVentana);
            escenarioActual.setScene(escenaNueva);
            escenarioActual.setResizable(true);
            escenarioActual.centerOnScreen();  
            escenarioActual.show();
            
            LOGGER.log(Level.INFO, "Redirección exitosa hacia: {0}", rutaFxml);

        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Error crítico de E/S: No se pudo cargar o inflar el recurso FXML solicitado: " + rutaFxml, excepcionCarga);
            
            mostrarAlertaError("Error de Infraestructura", 
                    "No se pudo desplegar el menú correspondiente a su rol. Por favor, comuníquese con soporte técnico.");
        }
    }

    private void mostrarAlertaAdvertencia(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarAlertaError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarAlertaInformacion(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}