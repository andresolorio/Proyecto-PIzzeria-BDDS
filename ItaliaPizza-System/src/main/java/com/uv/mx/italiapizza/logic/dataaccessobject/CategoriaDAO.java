/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.CategoriaDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.ICategoriaDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 
 * @author andre
 */
public class CategoriaDAO implements ICategoriaDAO {
    private static final Logger LOGGER = Logger.getLogger(CategoriaDAO.class.getName());
    private final DatabaseConnection databaseConnection;

    public CategoriaDAO() {
        this.databaseConnection = new DatabaseConnection();
    }

    @Override
    public List<CategoriaDTO> obtenerTodas() throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT idCategoria, nombre FROM Categoria ORDER BY nombre ASC";
        List<CategoriaDTO> listaCategorias = new ArrayList<>();

        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                CategoriaDTO categoria = new CategoriaDTO();
                categoria.setIdCategoria(resultado.getInt("idCategoria"));
                categoria.setNombre(resultado.getString("nombre"));
                listaCategorias.add(categoria);
            }

        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Error técnico al recuperar las categorías de la pizzería", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("No se pudo conectar con el catálogo de categorías. Intente más tarde.", excepcionSql);
        }

        return listaCategorias;
    }
}