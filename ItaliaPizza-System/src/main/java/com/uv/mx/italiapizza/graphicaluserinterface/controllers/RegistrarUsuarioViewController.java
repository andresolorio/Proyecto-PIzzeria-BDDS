/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.controllers.UserController;
import com.uv.mx.italiapizza.logic.dataaccessobject.UsuarioDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.UsuarioDTO;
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
import javafx.scene.control.Label;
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
    private Label tituloVentanaLabel;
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

    private UsuarioDTO usuarioAEditar = null;
    private boolean esModoEdicion = false;

    @FXML
    private void initialize() {
        cargarCiudadesDesdeJson();        
        tipoUsuarioComboBox.setItems(FXCollections.observableArrayList("Cliente", "Empleado"));

        tipoUsuarioComboBox.getSelectionModel().selectedItemProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            boolean esEmpleado = "Empleado".equals(valorNuevo);
            camposEmpleadoVBox.setVisible(esEmpleado);
            camposEmpleadoVBox.setManaged(esEmpleado);
            
            Stage ventanaActual = (Stage) tipoUsuarioComboBox.getScene().getWindow();
            if (ventanaActual != null) {
                ventanaActual.sizeToScene();
            }
        });

        cancelarButton.setOnAction(event -> cerrarVentana());
        registrarButton.setOnAction(event -> procesarAccionPrincipal());
    }

    private void procesarAccionPrincipal() {
        if (!validarCamposObligatorios()) {
            mostrarAlerta("Campos Requeridos", "Por favor, complete todos los campos marcados como obligatorios (*).", Alert.AlertType.WARNING);
            return;
        }

        if (esModoEdicion) {
            ejecutarModificacion();
        } else {
            ejecutarRegistroNuevo();
        }
    }

    private void ejecutarRegistroNuevo() {
        EmpleadoDTO nuevoUsuario = new EmpleadoDTO();
        mapearCamposGraficosADto(nuevoUsuario);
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


    private void ejecutarModificacion() {
        try {
            boolean actualizacionExitosa = false;
            
            if ("Cliente".equals(usuarioAEditar.getTipoUsuario())) {
                UsuarioDAO usuarioDAO = new UsuarioDAO();
                usuarioAEditar.setNombre(nombreTextField.getText().trim());
                usuarioAEditar.setApellidoPaterno(apellidoPaternoTextField.getText().trim());
                usuarioAEditar.setApellidoMaterno(apellidoMaternoTextField.getText().trim());
                usuarioAEditar.setTelefono(telefonoTextField.getText().trim());
                usuarioAEditar.setDireccion(direccionTextField.getText().trim());
                usuarioAEditar.setCodigoPostal(codigoPostalTextField.getText().trim());
                usuarioAEditar.setCiudad(ciudadComboBox.getValue());
                
                actualizacionExitosa = usuarioDAO.editarUsuario(usuarioAEditar);
            } else {
                EmpleadoDTO empleadoModificado = (EmpleadoDTO) usuarioAEditar;
                empleadoModificado.setNombre(nombreTextField.getText().trim());
                empleadoModificado.setApellidoPaterno(apellidoPaternoTextField.getText().trim());
                empleadoModificado.setApellidoMaterno(apellidoMaternoTextField.getText().trim());
                empleadoModificado.setTelefono(telefonoTextField.getText().trim());
                empleadoModificado.setDireccion(direccionTextField.getText().trim());
                empleadoModificado.setCodigoPostal(codigoPostalTextField.getText().trim());
                empleadoModificado.setCiudad(ciudadComboBox.getValue());
                empleadoModificado.setNombreUsuario(nombreUsuarioTextField.getText().trim());
                empleadoModificado.setEsAdministrador(esAdministradorCheckBox.isSelected());
                
                com.uv.mx.italiapizza.logic.dataaccessobject.EmpleadoDAO empleadoDAO = new com.uv.mx.italiapizza.logic.dataaccessobject.EmpleadoDAO();
                actualizacionExitosa = empleadoDAO.editarEmpleado(empleadoModificado);
            }

            if (actualizacionExitosa) {
                mostrarAlerta("Cambios Guardados", "La información del usuario ha sido actualizada correctamente en el sistema.", Alert.AlertType.INFORMATION);
                cerrarVentana();
            }
            
        } catch (ExcepcionSistemaBaseDatos excepcionBD) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al intentar guardar las modificaciones del usuario ID: " + usuarioAEditar.getIdUsuario(), excepcionBD);
            mostrarAlerta("Error de Actualización", excepcionBD.getMessage(), Alert.AlertType.ERROR);
        }
    }

  
    public void configurarModoEdicion(UsuarioDTO usuarioSeleccionado) {
        if (usuarioSeleccionado == null) {
            return;
        }
        
        this.usuarioAEditar = usuarioSeleccionado;
        this.esModoEdicion = true;

        tituloVentanaLabel.setText("Editar Usuario");
        registrarButton.setText("Guardar Cambios");      
        tipoUsuarioComboBox.setDisable(true);
        emailTextField.setDisable(true);
        nombreTextField.setText(usuarioSeleccionado.getNombre());
        apellidoPaternoTextField.setText(usuarioSeleccionado.getApellidoPaterno());
        apellidoMaternoTextField.setText(usuarioSeleccionado.getApellidoMaterno());
        telefonoTextField.setText(usuarioSeleccionado.getTelefono());
        emailTextField.setText(usuarioSeleccionado.getEmail());
        direccionTextField.setText(usuarioSeleccionado.getDireccion());
        codigoPostalTextField.setText(usuarioSeleccionado.getCodigoPostal());
        ciudadComboBox.setValue(usuarioSeleccionado.getCiudad());
        tipoUsuarioComboBox.setValue(usuarioSeleccionado.getTipoUsuario());

        if ("Empleado".equals(usuarioSeleccionado.getTipoUsuario()) || "Administrador".equals(usuarioSeleccionado.getTipoUsuario())) {
            try {
                com.uv.mx.italiapizza.logic.dataaccessobject.EmpleadoDAO empleadoDAO = new com.uv.mx.italiapizza.logic.dataaccessobject.EmpleadoDAO();
                EmpleadoDTO datosCorporativos = empleadoDAO.buscarPorId(usuarioSeleccionado.getIdUsuario());
                
                if (datosCorporativos != null) {
                    this.usuarioAEditar = datosCorporativos;
                    nombreUsuarioTextField.setText(datosCorporativos.getNombreUsuario());
                    esAdministradorCheckBox.setSelected(datosCorporativos.isEsAdministrador());                 
                    contrasenaPasswordField.setDisable(true);
                    contrasenaPasswordField.setPromptText("Modificación deshabilitada");
                }
            } catch (ExcepcionSistemaBaseDatos ex) {
                LOGGER.log(Level.SEVERE, "No se pudieron precargar las credenciales del empleado corporativo", ex);
            }
        }
    }

    private void mapearCamposGraficosADto(EmpleadoDTO dto) {
        dto.setNombre(nombreTextField.getText().trim());
        dto.setApellidoPaterno(apellidoPaternoTextField.getText().trim());
        dto.setApellidoMaterno(apellidoMaternoTextField.getText().trim());
        dto.setTelefono(telefonoTextField.getText().trim());
        dto.setEmailEmpleado(emailTextField.getText().trim());
        dto.setEmail(emailTextField.getText().trim());
        dto.setDireccion(direccionTextField.getText().trim());
        dto.setCodigoPostal(codigoPostalTextField.getText().trim());
        dto.setCiudad(ciudadComboBox.getValue());
    }

    private void cargarCiudadesDesdeJson() {
        List<String> ciudadesMexico = new ArrayList<>();
        try (InputStream streamArchivo = getClass().getResourceAsStream("/json/countries+cities.json")) {
            if (streamArchivo == null) {
                ciudadComboBox.setItems(FXCollections.observableArrayList("Xalapa", "Playa del Carmen", "Coatepec", "Veracruz", "Banderilla"));
                return;
            }
            try (InputStreamReader lectorStream = new InputStreamReader(streamArchivo, StandardCharsets.UTF_8); 
                 BufferedReader lectorLineas = new BufferedReader(lectorStream)) {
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
                    Matcher buscadorCadenas = patronNombreCiudad.matcher(bloqueCiudades);
                    while (buscadorCadenas.find()) {
                        String ciudad = buscadorCadenas.group(1).trim();
                        if (!ciudad.isEmpty() && !ciudadesMexico.contains(ciudad)) {
                            ciudadesMexico.add(ciudad);
                        }
                    }
                }
            }
            if (!ciudadesMexico.isEmpty()) {
                Collections.sort(ciudadesMexico);
                ciudadComboBox.setItems(FXCollections.observableArrayList(ciudadesMexico));
            } else {
                ciudadComboBox.setItems(FXCollections.observableArrayList("Xalapa", "Playa del Carmen", "Coatepec", "Veracruz", "Banderilla"));
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al parsear el archivo geográfico JSON", ex);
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

        if (camposValidos && "Empleado".equals(tipoUsuarioComboBox.getValue()) && !esModoEdicion) {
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