/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.controllers.ProductoServicio;
import com.uv.mx.italiapizza.logic.dataaccessobject.CategoriaDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.CategoriaDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/**
 * 
 * @author akyer
 */
public class RegistrarProductoControlador {

    private static final Logger LOGGER = Logger.getLogger(RegistrarProductoControlador.class.getName());
    private final ProductoServicio productoServicio = new ProductoServicio();
    
    private byte[] bytesFotoSeleccionada; 

    @FXML
    private TextField nombreProductoTextField;
    @FXML
    private TextField codigoProductoTextField;
    @FXML
    private TextArea descripcionTextArea;
    @FXML
    private TextField precioTextField;
    @FXML
    private TextArea restriccionesTextArea;
    @FXML
    private TextField cantidadTextField;
    @FXML
    private ComboBox<CategoriaDTO> categoriaComboBox;
    @FXML
    private ComboBox<String> estatusComboBox;
    @FXML
    private DatePicker caducidadDatePicker;
    @FXML
    private ImageView fotoImageView;
    @FXML
    private Button seleccionarFotoButton;
    @FXML
    private Button registrarButton;
    @FXML
    private Button cancelarButton;

    @FXML
    private void initialize() {
        poblarComponentesEstaticos();
        
        seleccionarFotoButton.setOnAction(event -> manejarSelecciónFotografía());
        registrarButton.setOnAction(event -> registrarProducto());
        cancelarButton.setOnAction(event -> cerrarVentanaFlotante());
    }


    private void poblarComponentesEstaticos() {
        estatusComboBox.setItems(FXCollections.observableArrayList(ConstantesSistema.ESTATUS_ACTIVO, ConstantesSistema.ESTATUS_INACTIVE));
        estatusComboBox.setValue(ConstantesSistema.ESTATUS_ACTIVO);
        
        CategoriaDAO categoriaDAO = new CategoriaDAO();
        try {
            List<CategoriaDTO> lista = categoriaDAO.obtenerTodas();
            categoriaComboBox.setItems(FXCollections.observableArrayList(lista));
            
            categoriaComboBox.setConverter(new javafx.util.StringConverter<CategoriaDTO>() {
                @Override
                public String toString(CategoriaDTO objeto) {
                    return (objeto == null) ? "" : objeto.getNombre();
                }

                @Override
                public CategoriaDTO fromString(String string) {
                    return null; 
                }
            });
            
        } catch (ExcepcionSistemaBaseDatos e) {
            LOGGER.log(Level.SEVERE, "Error al refrescar las categorías dinámicas", e);
            mostrarAlerta("Error de Conexión", e.getMessage());
        }
    }

    private void manejarSelecciónFotografía() {
        FileChooser exploradorArchivos = new FileChooser();
        exploradorArchivos.setTitle("Italia Pizza - Seleccionar Imagen del Producto");
        
        exploradorArchivos.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Archivos de Imagen (*.png, *.jpg, *.jpeg)", "*.png", "*.jpg", "*.jpeg")
        );
        
        Stage escenarioActual = (Stage) seleccionarFotoButton.getScene().getWindow();
        File archivoImagen = exploradorArchivos.showOpenDialog(escenarioActual);
        
        if (archivoImagen != null) {
            try {
                bytesFotoSeleccionada = Files.readAllBytes(archivoImagen.toPath());
                
                Image previsualizacion = new Image(archivoImagen.toURI().toString());
                fotoImageView.setImage(previsualizacion);
                
                LOGGER.log(Level.INFO, "Archivo binario de imagen cargado con éxito. Tamaño: {0} bytes", bytesFotoSeleccionada.length);
            } catch (IOException excepcionLectura) {
                LOGGER.log(Level.SEVERE, "Fallo crítico de E/S al leer la fotografía seleccionada", excepcionLectura);
                mostrarAlerta("Fallo de Archivo", "No se pudo procesar la imagen seleccionada. Intente con otra.");
            }
        }
    }

    @FXML
    private void registrarProducto() {
        if (validarCamposVacios()) {
            mostrarAlerta("Campos Vacíos", "Por favor, complete todos los campos marcados como obligatorios (*) y seleccione una foto.");
            return;
        }

        try {
            ProductoDTO producto = new ProductoDTO();
            
            producto.setIdProducto(1); 

            producto.setNombreProducto(nombreProductoTextField.getText().trim());
            producto.setCodigoProducto(codigoProductoTextField.getText().trim());
            producto.setRestriccion(restriccionesTextArea.getText().trim());
            producto.setPrecioUnitorio(Double.parseDouble(precioTextField.getText().trim()));
            producto.setEstatus(estatusComboBox.getValue());
            producto.setFoto(bytesFotoSeleccionada);

            LocalDate fechaCaducidad = caducidadDatePicker.getValue();
            producto.setCaducidad(fechaCaducidad);
            
            int idCategoriaSimulado = categoriaComboBox.getSelectionModel().getSelectedIndex() + 1;
            CategoriaDTO categoriaSeleccionada = categoriaComboBox.getValue();
            producto.setCategoria(categoriaSeleccionada);

            boolean registrado = productoServicio.registrarProducto(producto);

            if (registrado) {
                mostrarAlerta("Producto registrado", "El producto fue registrado correctamente en el catálogo.");
                limpiarCampos();
                cerrarVentanaFlotante();
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Dato inválido", "El precio unitario y la cantidad inicial deben ser valores numéricos válidos.");
        } catch (IllegalArgumentException | ExcepcionSistemaBaseDatos e) {
            LOGGER.log(Level.SEVERE, "Error de persistencia al registrar el producto", e);
            mostrarAlerta("Error de Registro", e.getMessage());
        }
    }


    private boolean validarCamposVacios() {
        return nombreProductoTextField.getText().trim().isEmpty() ||
               codigoProductoTextField.getText().trim().isEmpty() ||
               precioTextField.getText().trim().isEmpty() ||
               categoriaComboBox.getValue() == null ||
               caducidadDatePicker.getValue() == null ||
               bytesFotoSeleccionada == null;
    }

    private void limpiarCampos() {
        nombreProductoTextField.clear();
        codigoProductoTextField.clear();
        descripcionTextArea.clear();
        precioTextField.clear();
        restriccionesTextArea.clear();
        cantidadTextField.clear();
        caducidadDatePicker.setValue(null);
        categoriaComboBox.setValue(null);
        fotoImageView.setImage(null);
        bytesFotoSeleccionada = null;
    }

    private void cerrarVentanaFlotante() {
        Stage escenarioActual = (Stage) cancelarButton.getScene().getWindow();
        if (escenarioActual != null) {
            escenarioActual.close();
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}