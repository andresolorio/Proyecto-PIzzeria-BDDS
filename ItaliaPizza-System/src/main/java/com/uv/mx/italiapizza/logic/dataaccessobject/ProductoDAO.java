/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.CategoriaDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IProductoDAO;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;
import com.uv.mx.italiapizza.logic.utils.ProductoValidator;

/**
 *
 * @author m1ch3
 */

public class ProductoDAO implements IProductoDAO {

    private static final Logger LOGGER = Logger.getLogger(ProductoDAO.class.getName());

    private final DatabaseConnection databaseConnection;

    private static final String REGISTRAR_PRODUCTO_CONSULTA =
        "INSERT INTO Producto "
        + "(idProducto, nombreProducto, estatus, codigoProducto, "
        + "restriccion, foto, precioUnitorio, caducidad, idCategoria) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR_PRODUCTO_CONSULTA =
        "UPDATE Producto SET "
        + "nombreProducto = ?, estatus = ?, restriccion = ?, foto = ?, "
        + "precioUnitorio = ?, caducidad = ?, idCategoria = ? "
        + "WHERE idProducto = ?";

    private static final String ELIMINAR_PRODUCTO_CONSULTA =
        "UPDATE Producto SET estatus = ? WHERE idProducto = ?";

    private static final String OBTENER_PRODUCTO_POR_CODIGO_CONSULTA =
        "SELECT idProducto, nombreProducto, estatus, codigoProducto, "
        + "restriccion, foto, precioUnitorio, caducidad, idCategoria "
        + "FROM Producto WHERE codigoProducto = ?";

    private static final String OBTENER_PRODUCTOS_POR_NOMBRE_CONSULTA =
        "SELECT idProducto, nombreProducto, estatus, codigoProducto, "
        + "restriccion, foto, precioUnitorio, caducidad, idCategoria "
        + "FROM Producto "
        + "WHERE LOWER(nombreProducto) LIKE LOWER(?) AND estatus = ?";
    
    private static final String OBTENER_TODOS_LOS_PRODUCTOS_CONSULTA =
        "SELECT idProducto, nombreProducto, estatus, codigoProducto, "
        + "restriccion, foto, precioUnitorio, caducidad, idCategoria "
        + "FROM Producto "
        + "WHERE estatus = ?";

    private static final String PRODUCTO_EN_PEDIDO_FUNCION ="{? = CALL fnc_producto_en_pedido(?)}";

    private static final int VALOR_VERDADERO = 1;

    public ProductoDAO() {
        this.databaseConnection = new DatabaseConnection();
    }

    @Override
    public boolean registrar(ProductoDTO producto) throws ExcepcionSistemaBaseDatos {
        ProductoValidator.validarProducto(producto);
        boolean fueRegistrado = false;

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                    conexion.prepareStatement(REGISTRAR_PRODUCTO_CONSULTA)) {

            llenarSentenciaRegistro(sentenciaPreparada, producto);
            fueRegistrado = sentenciaPreparada.executeUpdate() > 0;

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
                    "No fue posible registrar el producto.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible registrar el producto.",
                    excepcionSql
            );
        }

        return fueRegistrado;
    }

    @Override
    public boolean actualizar(ProductoDTO producto) throws ExcepcionSistemaBaseDatos {
        ProductoValidator.validarProducto(producto);
        boolean fueActualizado = false;

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                    conexion.prepareStatement(ACTUALIZAR_PRODUCTO_CONSULTA)) {

            llenarSentenciaActualizacion(sentenciaPreparada, producto);
            fueActualizado = sentenciaPreparada.executeUpdate() > 0;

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
                    "No fue posible actualizar el producto.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible actualizar el producto.",
                    excepcionSql
            );
        }

        return fueActualizado;
    }

    @Override
    public boolean eliminarPorId(int idProducto) throws ExcepcionSistemaBaseDatos {
        ProductoValidator.validarIdProducto(idProducto);
        boolean fueEliminado = false;

        if (estaProductoEnPedido(idProducto)) {
            throw new ExcepcionSistemaBaseDatos(
                    "No se puede eliminar el producto porque ya tiene pedidos."
            );
        }

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(ELIMINAR_PRODUCTO_CONSULTA)) {

            sentenciaPreparada.setString(1,ConstantesSistema.ESTATUS_INACTIVE);
            sentenciaPreparada.setInt(2, idProducto);

            fueEliminado = sentenciaPreparada.executeUpdate() > 0;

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
                    "No fue posible dar de baja el producto.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible dar de baja el producto.",
                    excepcionSql
            );
        }

        return fueEliminado;
    }

    @Override
    public ProductoDTO obtenerPorCodigo(String codigoProducto) throws ExcepcionSistemaBaseDatos {
        ProductoValidator.validarCodigoProducto(codigoProducto);
        ProductoDTO producto = null;

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada = conexion.prepareStatement(
                        OBTENER_PRODUCTO_POR_CODIGO_CONSULTA)) {

            sentenciaPreparada.setString(1, codigoProducto.trim());

            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                if (resultado.next()) {
                    producto = mapearProducto(resultado);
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
                    "No fue posible buscar el producto por código.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible buscar el producto por código.",
                    excepcionSql
            );
        }

        return producto;
    }

    @Override
    public List<ProductoDTO> obtenerPorNombre(String nombreProducto) throws ExcepcionSistemaBaseDatos {
        ProductoValidator.validarNombreProducto(nombreProducto);
        List<ProductoDTO> productos = new ArrayList<>();

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada = conexion.prepareStatement(
                        OBTENER_PRODUCTOS_POR_NOMBRE_CONSULTA)) {

            sentenciaPreparada.setString(1, "%" + nombreProducto.trim() + "%");
            sentenciaPreparada.setString(2, ConstantesSistema.ESTATUS_ACTIVO);

            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                while (resultado.next()) {
                    productos.add(mapearProducto(resultado));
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
                    "No fue posible buscar productos por nombre.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible buscar productos por nombre.",
                    excepcionSql
            );
        }

        return productos;
    }
    
    @Override
    public List<ProductoDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos {

        List<ProductoDTO> productos = new ArrayList<>();

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(
                                OBTENER_TODOS_LOS_PRODUCTOS_CONSULTA
                        )) {

            sentenciaPreparada.setString(1,ConstantesSistema.ESTATUS_ACTIVO);
            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                while (resultado.next()) {
                    productos.add(mapearProducto(resultado));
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
                    "No fue posible obtener los productos.",
                    excepcionSql
            );

            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible obtener los productos.",
                    excepcionSql
            );
        }
        return productos;
    }

    private boolean estaProductoEnPedido(
            int idProducto
    ) throws ExcepcionSistemaBaseDatos {
        boolean estaEnPedido = false;

        try (Connection conexion = databaseConnection.getConnection();
                CallableStatement sentenciaCallable = conexion.prepareCall(
                        PRODUCTO_EN_PEDIDO_FUNCION)) {

            sentenciaCallable.registerOutParameter(1, java.sql.Types.INTEGER);
            sentenciaCallable.setInt(2, idProducto);
            sentenciaCallable.execute();

            estaEnPedido = sentenciaCallable.getInt(1) == VALOR_VERDADERO;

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
                    "No fue posible validar el uso del producto.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible validar el uso del producto.",
                    excepcionSql
            );
        }

        return estaEnPedido;
    }

    private void llenarSentenciaRegistro(
            PreparedStatement sentenciaPreparada,
            ProductoDTO producto
    ) throws SQLException {
        sentenciaPreparada.setInt(1, producto.getIdProducto());
        sentenciaPreparada.setString(2, producto.getNombreProducto().trim());
        sentenciaPreparada.setString(3, producto.getEstatus().trim());
        sentenciaPreparada.setString(4, producto.getCodigoProducto().trim());
        sentenciaPreparada.setString(5, producto.getRestriccion());
        sentenciaPreparada.setBytes(6, producto.getFoto());
        sentenciaPreparada.setDouble(7, producto.getPrecioUnitorio());
        sentenciaPreparada.setDate(8, Date.valueOf(producto.getCaducidad()));
        sentenciaPreparada.setInt(
                9,
                producto.getCategoria().getIdCategoria()
        );
    }

    private void llenarSentenciaActualizacion(
            PreparedStatement sentenciaPreparada,
            ProductoDTO producto
    ) throws SQLException {
        sentenciaPreparada.setString(1, producto.getNombreProducto().trim());
        sentenciaPreparada.setString(2, producto.getEstatus().trim());
        sentenciaPreparada.setString(3, producto.getRestriccion());
        sentenciaPreparada.setBytes(4, producto.getFoto());
        sentenciaPreparada.setDouble(5, producto.getPrecioUnitorio());
        sentenciaPreparada.setDate(6, Date.valueOf(producto.getCaducidad()));
        sentenciaPreparada.setInt(
                7,
                producto.getCategoria().getIdCategoria()
        );
        sentenciaPreparada.setInt(8, producto.getIdProducto());
    }

    private ProductoDTO mapearProducto(ResultSet resultado) throws SQLException {
        ProductoDTO producto = new ProductoDTO();
        CategoriaDTO categoria = new CategoriaDTO();

        categoria.setIdCategoria(resultado.getInt("idCategoria"));
        producto.setIdProducto(resultado.getInt("idProducto"));
        producto.setNombreProducto(resultado.getString("nombreProducto"));
        producto.setEstatus(resultado.getString("estatus"));
        producto.setCodigoProducto(resultado.getString("codigoProducto"));
        producto.setRestriccion(resultado.getString("restriccion"));
        producto.setFoto(resultado.getBytes("foto"));
        producto.setPrecioUnitorio(resultado.getDouble("precioUnitorio"));
        producto.setCaducidad(resultado.getDate("caducidad").toLocalDate());
        producto.setCategoria(categoria);

        return producto;
    }
}