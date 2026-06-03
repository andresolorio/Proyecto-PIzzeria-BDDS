/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.sql.CallableStatement;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoInventarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IProductoInventarioDAO;
import com.uv.mx.italiapizza.logic.utils.ProductoInventarioValidator;

/**
 *
 * @author m1ch3
 */

public class ProductoInventarioDAO implements IProductoInventarioDAO {

    private static final Logger LOGGER = Logger.getLogger(
            ProductoInventarioDAO.class.getName()
    );

    private final DatabaseConnection databaseConnection;

    private static final String REGISTRAR_VALIDACION_CONSULTA =
            "INSERT INTO ValidacionProducto "
            + "(idValidacionInventario, idProducto, cantidadSistema, "
            + "cantidadFisica, diferencia) VALUES (?, ?, ?, ?, ?)";

    private static final String OBTENER_VALIDACION_POR_ID_CONSULTA =
            "SELECT vp.idValidacionInventario, vp.idProducto, "
            + "p.codigoProducto, p.nombreProducto, p.precioUnitorio, "
            + "p.restriccion, vp.cantidadSistema, vp.cantidadFisica, "
            + "vp.diferencia FROM ValidacionProducto vp "
            + "INNER JOIN Producto p ON vp.idProducto = p.idProducto "
            + "WHERE vp.idValidacionInventario = ?";

    private static final String OBTENER_PRODUCTOS_DISPONIBLES_CONSULTA =
            "SELECT id_producto, codigo_producto, nombre_producto, precio, "
            + "restricciones FROM vw_inventario_disponible";

    private static final String VALIDAR_INVENTARIO_FUNCION =
            "{? = CALL fnc_validar_diferencia_stock(?, ?)}";

    public ProductoInventarioDAO() {
        this.databaseConnection = new DatabaseConnection();
    }

    @Override
    public boolean registrarValidacion(ProductoInventarioDTO productoInventario) throws ExcepcionSistemaBaseDatos {
        ProductoInventarioValidator.validarProductoInventario(productoInventario);
        boolean fueRegistrada = false;

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(REGISTRAR_VALIDACION_CONSULTA)) {

            llenarSentenciaRegistro(sentenciaPreparada, productoInventario);
            fueRegistrada = sentenciaPreparada.executeUpdate() > 0;

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible registrar la validación de producto.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible registrar la validación de producto.",
                    excepcionSql
            );
        }

        return fueRegistrada;
    }

    @Override
    public ProductoInventarioDTO obtenerValidacionPorId(int idValidacionInventario) throws ExcepcionSistemaBaseDatos {
        ProductoInventarioValidator.validarIdValidacionInventario(idValidacionInventario);
        ProductoInventarioDTO productoInventario = null;

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(
                                OBTENER_VALIDACION_POR_ID_CONSULTA
                        )) {

            sentenciaPreparada.setInt(1, idValidacionInventario);

            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                if (resultado.next()) {
                    productoInventario = mapearProductoInventario(resultado);
                }
            }

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible consultar la validación de inventario.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible consultar la validación de inventario.",
                    excepcionSql
            );
        }

        return productoInventario;
    }

    @Override
    public List<ProductoInventarioDTO> obtenerProductosDisponibles()
            throws ExcepcionSistemaBaseDatos {
        List<ProductoInventarioDTO> productosInventario = new ArrayList<>();

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(
                                OBTENER_PRODUCTOS_DISPONIBLES_CONSULTA
                        );
                ResultSet resultado = sentenciaPreparada.executeQuery()) {

            while (resultado.next()) {
                productosInventario.add(mapearProductoDisponible(resultado));
            }

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible consultar el inventario disponible.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible consultar el inventario disponible.",
                    excepcionSql
            );
        }

        return productosInventario;
    }

    @Override
    public String validarDiferenciaInventario(
            int idProducto,
            int cantidadFisica
    ) throws ExcepcionSistemaBaseDatos {
        ProductoInventarioValidator.validarIdProducto(idProducto);
        ProductoInventarioValidator.validarCantidadFisica(cantidadFisica);
        String resultadoValidacion = "";

        try (Connection conexion = databaseConnection.getConnection();
                CallableStatement sentenciaCallable = conexion.prepareCall(
                        VALIDAR_INVENTARIO_FUNCION)) {

            sentenciaCallable.registerOutParameter(1, java.sql.Types.VARCHAR);
            sentenciaCallable.setInt(2, idProducto);
            sentenciaCallable.setInt(3, cantidadFisica);
            sentenciaCallable.execute();

            resultadoValidacion = sentenciaCallable.getString(1);

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible validar la diferencia de inventario.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible validar la diferencia de inventario.",
                    excepcionSql
            );
        }

        return resultadoValidacion;
    }

    private void llenarSentenciaRegistro(
            PreparedStatement sentenciaPreparada,
            ProductoInventarioDTO productoInventario
    ) throws SQLException {
        sentenciaPreparada.setInt(
                1,
                productoInventario.getIdValidacionInventario()
        );
        sentenciaPreparada.setInt(2, productoInventario.getIdProducto());
        sentenciaPreparada.setInt(3, productoInventario.getCantidadSistema());
        sentenciaPreparada.setInt(4, productoInventario.getCantidadFisica());
        sentenciaPreparada.setInt(5, productoInventario.getDiferencia());
    }

    private ProductoInventarioDTO mapearProductoInventario(
            ResultSet resultado
    ) throws SQLException {
        ProductoInventarioDTO productoInventario =
                new ProductoInventarioDTO();

        productoInventario.setIdValidacionInventario(
                resultado.getInt("idValidacionInventario")
        );
        productoInventario.setIdProducto(resultado.getInt("idProducto"));
        productoInventario.setCodigoProducto(
                resultado.getString("codigoProducto")
        );
        productoInventario.setNombreProducto(
                resultado.getString("nombreProducto")
        );
        productoInventario.setPrecio(resultado.getFloat("precioUnitorio"));
        productoInventario.setRestricciones(resultado.getString("restriccion"));
        productoInventario.setCantidadSistema(
                resultado.getInt("cantidadSistema")
        );
        productoInventario.setCantidadFisica(
                resultado.getInt("cantidadFisica")
        );
        productoInventario.setDiferencia(resultado.getInt("diferencia"));

        return productoInventario;
    }

    private ProductoInventarioDTO mapearProductoDisponible(ResultSet resultado) throws SQLException {
        ProductoInventarioDTO productoInventario =
                new ProductoInventarioDTO();

        productoInventario.setIdProducto(resultado.getInt("id_producto"));
        productoInventario.setCodigoProducto(
                resultado.getString("codigo_producto")
        );
        productoInventario.setNombreProducto(
                resultado.getString("nombre_producto")
        );
        productoInventario.setPrecio(resultado.getFloat("precio"));
        productoInventario.setRestricciones(
                resultado.getString("restricciones")
        );

        return productoInventario;
    }
}