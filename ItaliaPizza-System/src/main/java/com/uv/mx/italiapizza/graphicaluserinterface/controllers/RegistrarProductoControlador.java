/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.controllers.ProductoServicio;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 *
 * @author akyer
 */

public class RegistrarProductoControlador {

    private final ProductoServicio productoServicio = new ProductoServicio();

    @FXML private TextField nombreProductoTextField;
    @FXML private TextField codigoProductoTextField;
    @FXML private TextArea descripcionTextArea;
    @FXML private TextField precioTextField;
    @FXML private TextArea restriccionesTextArea;
    @FXML private TextField cantidadTextField;

    @FXML
    private void registrarProducto() {
        try {
            ProductoDTO producto = new ProductoDTO();

            producto.setNombreProducto(nombreProductoTextField.getText());
            producto.setCodigoProducto(codigoProductoTextField.getText());
            producto.setRestriccion(restriccionesTextArea.getText());
            producto.setPrecioUnitorio(Double.parseDouble(precioTextField.getText()));

            boolean registrado = productoServicio.registrarProducto(producto);

            if (registrado) {
                mostrarAlerta("Producto registrado", "El producto fue registrado correctamente.");
                limpiarCampos();
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Dato inválido", "El precio debe ser un número válido.");
        } catch (IllegalArgumentException | ExcepcionSistemaBaseDatos e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    private void limpiarCampos() {
        nombreProductoTextField.clear();
        codigoProductoTextField.clear();
        descripcionTextArea.clear();
        precioTextField.clear();
        restriccionesTextArea.clear();
        cantidadTextField.clear();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
