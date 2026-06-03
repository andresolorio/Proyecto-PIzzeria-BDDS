/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.controllers.ProductoServicio;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
/**
 *
 * @author akyer
 */
public class EliminarProductoControlador {

    private final ProductoServicio productoServicio = new ProductoServicio();

    @FXML private TextField idProductoTextField;

    @FXML
    private void eliminarProducto() {
        try {
            int idProducto = Integer.parseInt(idProductoTextField.getText());

            boolean eliminado = productoServicio.eliminarProducto(idProducto);

            if (eliminado) {
                mostrarAlerta("Producto eliminado", "El producto fue dado de baja correctamente.");
                idProductoTextField.clear();
            } else {
                mostrarAlerta("Producto no encontrado", "No se encontró el producto.");
            }

        } catch (NumberFormatException e) {
            mostrarAlerta("Dato inválido", "El ID debe ser un número válido.");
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
