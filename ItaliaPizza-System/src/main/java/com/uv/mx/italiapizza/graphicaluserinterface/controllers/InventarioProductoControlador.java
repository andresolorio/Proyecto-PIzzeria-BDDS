/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import com.uv.mx.italiapizza.logic.controllers.InventarioServicio;
import com.uv.mx.italiapizza.logic.controllers.ProductoServicio;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoInventarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.DirectoryChooser;

public class InventarioProductoControlador {

    private final ProductoServicio productoServicio = new ProductoServicio();
    private final InventarioServicio inventarioServicio = new InventarioServicio();

    @FXML private TableView<ProductoInventarioDTO> productoInventarioTableView;

    @FXML private TableColumn<ProductoInventarioDTO, Integer> idProductoColumn;
    @FXML private TableColumn<ProductoInventarioDTO, String> nombreProductoColumn;
    @FXML private TableColumn<ProductoInventarioDTO, Integer> cantidadSistemaColumn;
    @FXML private TableColumn<ProductoInventarioDTO, Integer> cantidadFisicaColumn;
    @FXML private TableColumn<ProductoInventarioDTO, Integer> diferenciaColumn;
    @FXML private TableColumn<ProductoInventarioDTO, String> clasificacionColumn;

    @FXML
    private void initialize() {
        configurarColumnas();
        cargarProductos();
    }

    private void configurarColumnas() {
        idProductoColumn.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        nombreProductoColumn.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        cantidadSistemaColumn.setCellValueFactory(new PropertyValueFactory<>("cantidadSistema"));
        cantidadFisicaColumn.setCellValueFactory(new PropertyValueFactory<>("cantidadFisica"));
        diferenciaColumn.setCellValueFactory(new PropertyValueFactory<>("diferencia"));
        clasificacionColumn.setCellValueFactory(new PropertyValueFactory<>("clasificacion"));
    }

    @FXML
    private void cargarProductos() {
        try {
            List<ProductoInventarioDTO> productos =
                    inventarioServicio.obtenerProductosParaValidar();

            productoInventarioTableView.setItems(
                    FXCollections.observableArrayList(productos)
            );

        } catch (ExcepcionSistemaBaseDatos e) {
            mostrarAlerta("Error al cargar productos", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void procesarInventario() {
        try {
            List<ProductoInventarioDTO> capturas =
                    new ArrayList<>(productoInventarioTableView.getItems());

            List<ProductoInventarioDTO> resultados =
                    inventarioServicio.procesarValidacionCompleta(capturas);

            productoInventarioTableView.setItems(
                    FXCollections.observableArrayList(resultados)
            );

            mostrarAlerta(
                    "Inventario validado",
                    "La validación de inventario se procesó correctamente.",
                    Alert.AlertType.INFORMATION
            );

        } catch (IllegalArgumentException | ExcepcionSistemaBaseDatos e) {
            mostrarAlerta("Error al validar inventario", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void limpiarResultados() {
        for (ProductoInventarioDTO producto : productoInventarioTableView.getItems()) {
            producto.setCantidadFisica(0);
            producto.setDiferencia(0);
            producto.setClasificacion("");
        }

        productoInventarioTableView.refresh();
    }

    @FXML
    private void generarReporteCSV() {
        try {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Seleccionar carpeta para guardar el reporte");

            File carpeta = directoryChooser.showDialog(
                    productoInventarioTableView.getScene().getWindow()
            );

            if (carpeta == null) {
                return;
            }

            File reporte = productoServicio.generarReporteCSV(carpeta.getAbsolutePath());

            mostrarAlerta(
                    "Reporte generado",
                    "El reporte se generó correctamente en:\n" + reporte.getAbsolutePath(),
                    Alert.AlertType.INFORMATION
            );

        } catch (IllegalArgumentException | ExcepcionSistemaBaseDatos | IOException e) {
            mostrarAlerta("Error al generar reporte", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}