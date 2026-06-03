/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.controllers.UserController;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.utils.EncriptarContraseña;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * 
 * @author andre
 */
public class RegistrarUsuarioViewController {

    private static final Logger LOGGER = Logger.getLogger(RegistrarUsuarioViewController.class.getName());

    @FXML
    private TextField nombreTextField;
    @FXML
    private TextField apellidoPaternoTextField;
    @FXML
    private TextField apellidoMaternoTextField;
    @FXML
    private TextField telefonoTextField;
    @FXML
    private TextField emailTextField;
    @FXML
    private TextField direccionTextField;
    @FXML
    private TextField codigoPostalTextField;
    @FXML
    private ComboBox<String> ciudadComboBox;
    @FXML
    private ComboBox<String> tipoUsuarioComboBox;
    @FXML
    private VBox camposEmpleadoVBox;
    @FXML
    private TextField nombreUsuarioTextField;
    @FXML
    private PasswordField contrasenaPasswordField;
    @FXML
    private CheckBox esAdministradorCheckBox;
    @FXML
    private Button registrarButton;
    @FXML
    private Button cancelarButton;


    @FXML
    private void initialize() {
        cargarCiudadesDesdeJson();        
        tipoUsuarioComboBox.setItems(FXCollections.observableArrayList("Cliente", "Empleado"));

        tipoUsuarioComboBox.getSelectionModel().selectedItemProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            boolean esEmpleado = "Empleado".equals(valorNuevo);
            camposEmpleadoVBox.setVisible(esEmpleado);
            camposEmpleadoVBox.setManaged(esEmpleado);
            
            Stage ventanaActual = (Stage) tipoUsuarioComboBox.getScene().getWindow();
            ventanaActual.sizeToScene();
        });

        cancelarButton.setOnAction(event -> cerrarVentana());
        registrarButton.setOnAction(event -> procesarRegistro());
    }

    private void procesarRegistro() {
        if (!validarCamposObligatorios()) {
            mostrarAlerta("Campos Requeridos", "Por favor, complete todos los campos marcados como obligatorios (*).", Alert.AlertType.WARNING);
            return;
        }

        EmpleadoDTO nuevoUsuario = new EmpleadoDTO();
        nuevoUsuario.setNombre(nombreTextField.getText().trim());
        nuevoUsuario.setApellidoPaterno(apellidoPaternoTextField.getText().trim());
        nuevoUsuario.setApellidoMaterno(apellidoMaternoTextField.getText().trim());
        nuevoUsuario.setTelefono(telefonoTextField.getText().trim());
        nuevoUsuario.setEmailEmpleado(emailTextField.getText().trim());
        nuevoUsuario.setEmail(emailTextField.getText().trim());
        nuevoUsuario.setDireccion(direccionTextField.getText().trim());
        nuevoUsuario.setCodigoPostal(codigoPostalTextField.getText().trim());
        nuevoUsuario.setCiudad(ciudadComboBox.getValue());
        nuevoUsuario.setEstatus(true);

        String seleccionTipo = tipoUsuarioComboBox.getValue();
        UserController userController = new UserController();

        try {
            boolean registroExitoso = false;
            
            if ("Cliente".equals(seleccionTipo)) {
                nuevoUsuario.setTipoUsuario("Cliente");
                registroExitoso = userController.registrarNuevoCliente(nuevoUsuario);
            } else {
                nuevoUsuario.setTipoUsuario("Empleado");
                nuevoUsuario.setNombreUsuario(nombreUsuarioTextField.getText().trim());
                
                String contrasenaHasheada = EncriptarContraseña.hashearContraseña(contrasenaPasswordField.getText().trim());
                nuevoUsuario.setContrasena(contrasenaHasheada);
                nuevoUsuario.setEsAdministrador(esAdministradorCheckBox.isSelected());
                
                registroExitoso = userController.registrarNuevoEmpleado(nuevoUsuario);
            }

            if (registroExitoso) {
                mostrarAlerta("Registro Almacenado", "El usuario ha sido dado de alta en el sistema de manera exitosa.", Alert.AlertType.INFORMATION);
                cerrarVentana();
            }

        } catch (ExcepcionSistemaBaseDatos excepcionBD) {
            mostrarAlerta("Error de Persistencia", excepcionBD.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void cargarCiudadesDesdeJson() {
        List<String> ciudadesMexico = new ArrayList<>();

        try (InputStream streamArchivo = getClass().getResourceAsStream("/json/countries+cities.json")) {
            if (streamArchivo == null) {
                LOGGER.log(Level.SEVERE, "Error de infraestructura: El archivo /json/countries+cities.json no se encontró en los recursos.");
                ciudadComboBox.setItems(FXCollections.observableArrayList("Xalapa", "Playa del Carmen", "Coatepec", "Veracruz", "Banderilla"));
                return;
            }

            try (InputStreamReader lectorStream = new InputStreamReader(streamArchivo, StandardCharsets.UTF_8); BufferedReader lectorLineas = new BufferedReader(lectorStream)) {

                StringBuilder constructorJson = new StringBuilder();
                String lineaFila;
                while ((lineaFila = lectorLineas.readLine()) != null) {
                    constructorJson.append(lineaFila);
                }

                String contenidoJson = constructorJson.toString();

                Pattern patronMexico = Pattern.compile("\"name\"\\s*:\\s*\"Mexico\"\\s*,\\s*\"cities\"\\s*:\\s*\\[([^\\]]*)\\]");
                Matcher buscadorMexico = patronMexico.matcher(contenidoJson);

                if (buscadorMexico.find()) {
                    String bloqueCiudades = buscadorMexico.group(1);

                    Pattern patronNombreCiudad = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");
                    Matcher buscadorCiudades = patronNombreCiudad.matcher(bloqueCiudades);

                    while (buscadorCiudades.find()) {
                        String ciudadEncontrada = buscadorCiudades.group(1).trim();
                        if (!ciudadEncontrada.isEmpty() && !ciudadesMexico.contains(ciudadEncontrada)) {
                            ciudadesMexico.add(ciudadEncontrada);
                        }
                    }
                }
            }

            if (!ciudadesMexico.isEmpty()) {
                Collections.sort(ciudadesMexico);
                ciudadComboBox.setItems(FXCollections.observableArrayList(ciudadesMexico));
                LOGGER.log(Level.INFO, "Catálogo geográfico cargado con éxito. Total de ciudades de México: {0}", ciudadesMexico.size());
            } else {
                LOGGER.log(Level.WARNING, "No se encontraron ciudades en el bloque de México del JSON. Usando lista de respaldo.");
                ciudadComboBox.setItems(FXCollections.observableArrayList("Xalapa", "Playa del Carmen", "Coatepec", "Veracruz", "Banderilla"));
            }

        } catch (Exception excepcionLectura) {
            LOGGER.log(Level.SEVERE, "Fallo crítico al procesar el flujo del archivo de recursos JSON", excepcionLectura);
            ciudadComboBox.setItems(FXCollections.observableArrayList("Xalapa", "Playa del Carmen", "Coatepec", "Veracruz", "Banderilla"));
        }
    }

    private boolean validarCamposObligatorios() {
        boolean camposValidos = !(nombreTextField.getText().trim().isEmpty() ||
                                 apellidoPaternoTextField.getText().trim().isEmpty() ||
                                 telefonoTextField.getText().trim().isEmpty() ||
                                 emailTextField.getText().trim().isEmpty() ||
                                 direccionTextField.getText().trim().isEmpty() ||
                                 codigoPostalTextField.getText().trim().isEmpty() ||
                                 ciudadComboBox.getValue() == null ||
                                 tipoUsuarioComboBox.getValue() == null);

        if (camposValidos && "Empleado".equals(tipoUsuarioComboBox.getValue())) {
            camposValidos = !(nombreUsuarioTextField.getText().trim().isEmpty() ||
                             contrasenaPasswordField.getText().trim().isEmpty());
        }
        return camposValidos;
    }

    private void cerrarVentana() {
        Stage escenario = (Stage) cancelarButton.getScene().getWindow();
        escenario.close();
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipoAlerta) {
        Alert alerta = new Alert(tipoAlerta);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}