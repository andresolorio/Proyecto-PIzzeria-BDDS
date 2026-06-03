/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.graphicaluserinterface.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * 
 * @author andre
 */
public class AcercaDeViewController {
    @FXML 
    private Button cerrarButton;


    @FXML
    private void initialize() {
        cerrarButton.setOnAction(event -> cerrarVentana());
    }

    private void cerrarVentana() {
        Stage escenarioActual = (Stage) cerrarButton.getScene().getWindow();
        if (escenarioActual != null) {
            escenarioActual.close();
        }
    }
}