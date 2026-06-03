/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.dataaccessobject.UsuarioDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.UsuarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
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
    private void initialize() {
        configurarFabricasCeldasTabla();
        cargarCatalogoUsuarios("");

        buscarUsuarioTextField.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            cargarCatalogoUsuarios(valorNuevo.trim());
        });

        nuevoUsuarioButton.setOnAction(event -> abrirVentanaRegistrarUsuario());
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

        accionesTableColumn.setCellValueFactory(celda -> 
            new SimpleStringProperty("---")
        );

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

    private void mostrarAlertaError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}