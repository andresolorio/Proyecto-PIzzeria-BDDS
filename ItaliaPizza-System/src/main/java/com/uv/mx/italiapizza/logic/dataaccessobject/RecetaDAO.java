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

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.RecetaDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IRecetaDAO;
import com.uv.mx.italiapizza.logic.utils.RecetaValidator;

/**
 *
 * @author m1ch3
 */

public class RecetaDAO implements IRecetaDAO {

    private static final Logger LOGGER = Logger.getLogger(RecetaDAO.class.getName());

    private final DatabaseConnection databaseConnection;

    private static final String REGISTRAR_RECETA_CONSULTA =
            "INSERT INTO Receta "
            + "(idProductoPadre, idProductoInsumo, cantidad) "
            + "VALUES (?, ?, ?)";

    private static final String ACTUALIZAR_RECETA_CONSULTA =
            "UPDATE Receta SET cantidad = ? "
            + "WHERE idProductoPadre = ? AND idProductoInsumo = ?";

    private static final String ELIMINAR_RECETA_CONSULTA =
            "DELETE FROM Receta "
            + "WHERE idProductoPadre = ? AND idProductoInsumo = ?";

    private static final String OBTENER_RECETA_POR_PADRE_CONSULTA =
            "SELECT idProductoPadre, idProductoInsumo, cantidad "
            + "FROM Receta "
            + "WHERE idProductoPadre = ?";

    public RecetaDAO() {
        this.databaseConnection = new DatabaseConnection();
    }

    @Override
    public boolean registrar(RecetaDTO receta) throws ExcepcionSistemaBaseDatos {
        RecetaValidator.validarReceta(receta);
        boolean fueRegistrada = false;

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(REGISTRAR_RECETA_CONSULTA)) {

            llenarSentenciaRegistro(sentenciaPreparada, receta);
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
                    "No fue posible registrar la receta.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible registrar la receta.",
                    excepcionSql
            );
        }

        return fueRegistrada;
    }

    @Override
    public boolean actualizar(RecetaDTO receta) throws ExcepcionSistemaBaseDatos {
        RecetaValidator.validarReceta(receta);
        boolean fueActualizada = false;

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(ACTUALIZAR_RECETA_CONSULTA)) {

            llenarSentenciaActualizacion(sentenciaPreparada, receta);
            fueActualizada = sentenciaPreparada.executeUpdate() > 0;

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
                    "No fue posible actualizar la receta.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible actualizar la receta.",
                    excepcionSql
            );
        }

        return fueActualizada;
    }

    @Override
    public boolean eliminar(
            int idProductoPadre,
            int idProductoInsumo
    ) throws ExcepcionSistemaBaseDatos {
        RecetaValidator.validarIdsReceta(idProductoPadre, idProductoInsumo);
        boolean fueEliminada = false;

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(ELIMINAR_RECETA_CONSULTA)) {

            sentenciaPreparada.setInt(1, idProductoPadre);
            sentenciaPreparada.setInt(2, idProductoInsumo);
            fueEliminada = sentenciaPreparada.executeUpdate() > 0;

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
                    "No fue posible eliminar el ingrediente de la receta.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible eliminar el ingrediente de la receta.",
                    excepcionSql
            );
        }

        return fueEliminada;
    }

    @Override
    public List<RecetaDTO> obtenerPorProductoPadre(int idProductoPadre) throws ExcepcionSistemaBaseDatos {
        RecetaValidator.validarIdProducto(idProductoPadre, "idProductoPadre");
        List<RecetaDTO> recetas = new ArrayList<>();

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(
                                OBTENER_RECETA_POR_PADRE_CONSULTA
                        )) {

            sentenciaPreparada.setInt(1, idProductoPadre);

            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                while (resultado.next()) {
                    recetas.add(mapearReceta(resultado));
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
                    "No fue posible consultar la receta del producto.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible consultar la receta del producto.",
                    excepcionSql
            );
        }

        return recetas;
    }

    private void llenarSentenciaRegistro(
            PreparedStatement sentenciaPreparada,
            RecetaDTO receta
    ) throws SQLException {
        sentenciaPreparada.setInt(1, receta.getIdProductoPadre());
        sentenciaPreparada.setInt(2, receta.getIdProductoInsumo());
        sentenciaPreparada.setFloat(3, receta.getCantidad());
    }

    private void llenarSentenciaActualizacion(
            PreparedStatement sentenciaPreparada,
            RecetaDTO receta
    ) throws SQLException {
        sentenciaPreparada.setFloat(1, receta.getCantidad());
        sentenciaPreparada.setInt(2, receta.getIdProductoPadre());
        sentenciaPreparada.setInt(3, receta.getIdProductoInsumo());
    }

    private RecetaDTO mapearReceta(
            ResultSet resultado
    ) throws SQLException {
        RecetaDTO receta = new RecetaDTO();

        receta.setIdProductoPadre(resultado.getInt("idProductoPadre"));
        receta.setIdProductoInsumo(resultado.getInt("idProductoInsumo"));
        receta.setCantidad(resultado.getFloat("cantidad"));

        return receta;
    }
}