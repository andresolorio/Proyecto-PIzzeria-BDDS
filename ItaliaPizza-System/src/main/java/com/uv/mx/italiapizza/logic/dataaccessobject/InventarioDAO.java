/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.CategoriaDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IInventarioDAO;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Yeray
 */
public class InventarioDAO implements IInventarioDAO{
    private static final Logger LOGGER = Logger.getLogger(InventarioDAO.class.getName());
    private final DatabaseConnection databaseConnection;
 
    public InventarioDAO() {
        this.databaseConnection = new DatabaseConnection();
    }

    @Override
    public List<ProductoDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos {

        String sql = "SELECT v.id_producto, v.codigo_producto, v.nombre_producto, " +
                     "       v.precio, v.restricciones, " +
                     "       p.foto, p.caducidad, " +
                     "       cat.idCategoria, cat.nombreCategoria " +
                     "FROM vw_inventario_disponible v " +
                     "INNER JOIN Producto p ON v.id_producto = p.idProducto " +
                     "LEFT JOIN Categoria cat ON p.idCategoria = cat.idCategoria " +
                     "ORDER BY v.nombre_producto";
 
        List<ProductoDTO> lista = new ArrayList<>();
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
 
            while (resultado.next()) {
                lista.add(mapearProducto(resultado));
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al generar el reporte de inventario", excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo generar el reporte de inventario. Intente más tarde.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public boolean registrarProducto(ProductoDTO producto) throws ExcepcionSistemaBaseDatos {
        String sql = "INSERT INTO Producto " +
                     "(codigoProducto, nombreProducto, precioUnitorio, restriccion, " +
                     " foto, caducidad, estatus, idCategoria) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 'Activo', ?)";
 
        boolean exito = false;
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
 
            sentencia.setString(1, producto.getCodigoProducto());
            sentencia.setString(2, producto.getNombreProducto());
            sentencia.setDouble(3, producto.getPrecioUnitorio());
            sentencia.setString(4, producto.getRestriccion());
 
            if (producto.getFoto() != null) {
                sentencia.setBytes(5, producto.getFoto());
            } else {
                sentencia.setNull(5, java.sql.Types.BLOB);
            }
 
            if (producto.getCaducidad() != null) {
                sentencia.setDate(6, Date.valueOf(producto.getCaducidad()));
            } else {
                sentencia.setNull(6, java.sql.Types.DATE);
            }
 
            if (producto.getCategoria() != null) {
                sentencia.setInt(7, producto.getCategoria().getIdCategoria());
            } else {
                sentencia.setNull(7, java.sql.Types.INTEGER);
            }
 
            exito = sentencia.executeUpdate() > 0;
 
            if (exito) {
                try (ResultSet llavesGeneradas = sentencia.getGeneratedKeys()) {
                    if (llavesGeneradas.next()) {
                        producto.setIdProducto(llavesGeneradas.getInt(1));
                    }
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al registrar el producto: " + producto.getNombreProducto(), excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo registrar el producto. Verifique que el código de producto no esté duplicado.",
                    excepcionSql);
        }
 
        return exito;
    }
 
    private ProductoDTO mapearProducto(ResultSet resultado) throws SQLException {
        ProductoDTO producto = new ProductoDTO();
 
        producto.setIdProducto(resultado.getInt("id_producto"));
        producto.setCodigoProducto(resultado.getString("codigo_producto"));
        producto.setNombreProducto(resultado.getString("nombre_producto"));
        producto.setPrecioUnitorio(resultado.getDouble("precio"));
        producto.setRestriccion(resultado.getString("restricciones"));
        producto.setEstatus("Activo"); 
        producto.setFoto(resultado.getBytes("foto"));
 
        Date fechaCaducidad = resultado.getDate("caducidad");
        if (fechaCaducidad != null) {
            producto.setCaducidad(fechaCaducidad.toLocalDate());
        }
 
        int idCategoria = resultado.getInt("idCategoria");
        if (!resultado.wasNull()) {
            CategoriaDTO categoria = new CategoriaDTO();
            categoria.setIdCategoria(idCategoria);
            categoria.setNombre(resultado.getString("nombreCategoria"));
            producto.setCategoria(categoria);
        }
 
        return producto;
    }
}
