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

public class EditarProductoControlador {

    private final ProductoServicio productoServicio = new ProductoServicio();

    @FXML private TextField idProductoTextField;
    @FXML private TextField nombreProductoTextField;
    @FXML private TextField codigoProductoTextField;
    @FXML private TextArea descripcionTextArea;
    @FXML private TextField precioTextField;
    @FXML private TextArea restriccionesTextArea;
    @FXML private TextField cantidadTextField;

    @FXML
    private void initialize() {
        codigoProductoTextField.setEditable(false);
    }

    @FXML
    private void editarProducto() {
        try {
            ProductoDTO producto = new ProductoDTO();

            producto.setIdProducto(Integer.parseInt(idProductoTextField.getText()));
            producto.setNombreProducto(nombreProductoTextField.getText());
            producto.setCodigoProducto(codigoProductoTextField.getText());
            producto.setRestriccion(restriccionesTextArea.getText());
            producto.setPrecioUnitorio(Double.parseDouble(precioTextField.getText()));

            boolean editado = productoServicio.editarProducto(producto);

            if (editado) {
                mostrarAlerta("Producto editado", "La información del producto fue actualizada.");
            } else {
                mostrarAlerta("Producto no encontrado", "No se encontró el producto para editar.");
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Dato inválido", "El ID y el precio deben ser números válidos.");
        } catch (IllegalArgumentException | ExcepcionSistemaBaseDatos e) {
            mostrarAlerta("Error", e.getMessage());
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
