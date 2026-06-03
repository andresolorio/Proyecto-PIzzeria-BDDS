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
                redirigirAMenuUsuarios();
            }

        } catch (ExcepcionSistemaBaseDatos excepcionBD) {
            mostrarAlertaError("Error de Conexión", excepcionBD.getMessage());
        }
    }

    private void redirigirAMenuUsuarios() {
        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/fxml/UsuariosView.fxml"));
            Parent raizUsuarios = cargadorVista.load();          
            Stage escenarioActual = (Stage) iniciarSesionButton.getScene().getWindow();         
            Scene escenaUsuarios = new Scene(raizUsuarios, 1100, 700);
            
            escenarioActual.setTitle("Italia Pizza - Gestión de Usuarios");
            escenarioActual.setScene(escenaUsuarios);
            escenarioActual.setResizable(true);
            escenarioActual.centerOnScreen();  
            escenarioActual.show();
            
        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Error crítico: No se pudo cargar o inflar el archivo FXML de UsuariosView", excepcionCarga);
            
            mostrarAlertaError("Error de Infraestructura", 
                    "No se pudo desplegar el menú principal del sistema. Por favor, comuníquese con soporte técnico.");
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