/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IEmpleadoDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 
 * @author andre
 */
public class EmpleadoDAO implements IEmpleadoDAO {

    private static final Logger LOGGER = Logger.getLogger(EmpleadoDAO.class.getName());
    private final DatabaseConnection databaseConnection;

    public EmpleadoDAO() {
        this.databaseConnection = new DatabaseConnection();
    }

    @Override
    public boolean registrarEmpleado(EmpleadoDTO empleado, Connection conexionTransaccional) throws ExcepcionSistemaBaseDatos {
        String insertarEmpleadoSql = "INSERT INTO Empleado (idUsuario, nombreUsuario, contraseña, "
                + "esAdministrador, email) VALUES (?, ?, ?, ?, ?)";
        boolean insercionExitosa = false;

        if (conexionTransaccional == null) {
            throw new ExcepcionSistemaBaseDatos("Error técnico: El contexto transaccional para la subtabla Empleado no es válido.");
        }

        try (PreparedStatement sentenciaEmpleado = conexionTransaccional.prepareStatement(insertarEmpleadoSql)) {

            sentenciaEmpleado.setInt(1, empleado.getIdUsuario());
            sentenciaEmpleado.setString(2, empleado.getNombreUsuario());
            sentenciaEmpleado.setString(3, empleado.getContrasena());
            sentenciaEmpleado.setBoolean(4, empleado.isEsAdministrador());
            sentenciaEmpleado.setString(5, empleado.getEmailEmpleado());

            insercionExitosa = sentenciaEmpleado.executeUpdate() > 0;

        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al insertar los datos específicos del empleado en la tabla Empleado", excepcionSql);            
            throw new ExcepcionSistemaBaseDatos("No se pudo completar el registro del empleado. Verifique que el nombre de usuario no se encuentre duplicado.", excepcionSql);
        }

        return insercionExitosa;
    }

    @Override
    public boolean verificarNombreUsuarioDuplicado(String nombreUsuario) throws ExcepcionSistemaBaseDatos {
        String consultarUsuarioSql = "SELECT COUNT(*) AS total_coincidencias FROM Empleado WHERE nombreUsuario = ?";
        boolean nombreUsuarioDuplicado = false;

        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentenciaConsulta = conexion.prepareStatement(consultarUsuarioSql)) {

            sentenciaConsulta.setString(1, nombreUsuario);

            try (ResultSet resultadoConsulta = sentenciaConsulta.executeQuery()) {
                if (resultadoConsulta.next()) {
                    int coincidenciasEncontradas = resultadoConsulta.getInt("total_coincidencias");
                    if (coincidenciasEncontradas > 0) {
                        nombreUsuarioDuplicado = true;
                    }
                }
            }

        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al verificar la unicidad del nombre de usuario", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("Ocurrió un problema al validar la disponibilidad del nombre de usuario. Inténtelo más tarde.", excepcionSql);
        }
        return nombreUsuarioDuplicado;
    }
}