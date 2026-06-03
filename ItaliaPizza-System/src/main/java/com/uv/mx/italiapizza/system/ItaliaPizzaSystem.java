/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.uv.mx.italiapizza.system;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * 
 * @author andre
 */
public class ItaliaPizzaSystem extends Application {

    private static final Logger LOGGER = Logger.getLogger(ItaliaPizzaSystem.class.getName());

    @Override
    public void start(Stage escenarioPrincipal) {
        try {
            FXMLLoader cargadorVista = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            Parent raizCargada = cargadorVista.load();
            
            Scene escenaLogin = new Scene(raizCargada, 800, 600);
            
            escenarioPrincipal.setTitle("Italia Pizza - Inicio de Sesión");
            escenarioPrincipal.setScene(escenaLogin);
            escenarioPrincipal.setResizable(false);
            escenarioPrincipal.show();
            
        } catch (IOException excepcionCarga) {
            LOGGER.log(Level.SEVERE, "Error crítico: No se pudo cargar el archivo FXML del Login", excepcionCarga);
        }
    }

    public static void main(String[] args) {
        launch(args); 
    }
}