/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.dataaccess;

import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author andre
 */
public class DatabaseConnectionTest {

    public static void main(String[] args) {
        try {
            DatabaseConnection db = new DatabaseConnection();

            try (Connection connection = db.getConnection()) {
                if (connection != null && !connection.isClosed()) {
                    System.out.println("Conexion establecida con MySQL.");
                    System.out.println("Base de Datos actual: " 
                            + connection.getCatalog());
                }
            }
            
        } catch (IllegalStateException e) {
            System.err.println("ERROR DE CONFIGURACION: " + e.getMessage());
            System.err.println("Asegurate de que 'configdb.properties' "
                    + "esté en src/main/resources");
        } catch (SQLException e) {
            System.err.println("ERROR DE SQL: No se pudo conectar a la "
                    + "base de datos.");
            System.err.println("Verifica que MySQL esté encendido y que el "
                    + "usuario/password sean correctos.");
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("Prueba finalizada");
    }
}
