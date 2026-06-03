/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

/**
 *
 * @author akyer
 */
import com.uv.mx.italiapizza.logic.controllers.ProductoServicio;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class BuscarProductoControlador {

    private final ProductoServicio productoServicio = new ProductoServicio();

    @FXML private TextField busquedaTextField;
    @FXML private TableView<ProductoDTO> productoTableView;

    @FXML
    private void buscarPorNombre() {
        try {
            List<ProductoDTO> productos =
                    productoServicio.buscarPorNombre(busquedaTextField.getText());

            productoTableView.setItems(FXCollections.observableArrayList(productos));

        } catch (IllegalArgumentException | ExcepcionSistemaBaseDatos e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    @FXML
    private void buscarPorCodigo() {
        try {
            ProductoDTO producto =
                    productoServicio.buscarPorCodigo(busquedaTextField.getText());

            if (producto != null) {
                productoTableView.setItems(FXCollections.observableArrayList(producto));
            } else {
                productoTableView.getItems().clear();
                mostrarAlerta("Sin resultados", "No se encontró un producto con ese código.");
            }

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
