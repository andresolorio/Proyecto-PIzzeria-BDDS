/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.controllers;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.UsuarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.dataaccessobject.UsuarioDAO;
import com.uv.mx.italiapizza.logic.dataaccessobject.EmpleadoDAO;
import com.uv.mx.italiapizza.logic.dataaccessobject.ClienteDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 
 * @author andre
 */
public class UserController {
    private static final Logger LOGGER = Logger.getLogger(UserController.class.getName());
    private final DatabaseConnection databaseConnection;

    public UserController() {
        this.databaseConnection = new DatabaseConnection();
    }

    public boolean registrarNuevoEmpleado(EmpleadoDTO empleado) throws ExcepcionSistemaBaseDatos {
        Connection conexion = null;
        boolean registroExitoso = false;

        try {
            conexion = databaseConnection.getConnection();
            conexion.setAutoCommit(false);

            UsuarioDAO usuarioDAO = new UsuarioDAO();
            int idUsuarioGenerado = usuarioDAO.registrarUsuario((UsuarioDTO) empleado, empleado.getNombreUsuario(), empleado.getContrasena(), conexion);

            if (idUsuarioGenerado > 0) {
                empleado.setIdUsuario(idUsuarioGenerado);
                
                EmpleadoDAO empleadoDAO = new EmpleadoDAO();
                registroExitoso = empleadoDAO.registrarEmpleado(empleado, conexion);
            }

            if (registroExitoso) {
                conexion.commit();
                LOGGER.log(Level.INFO, "Transacción exitosa: Empleado registrado con ID {0}", idUsuarioGenerado);
            } else {
                conexion.rollback();
            }

        } catch (SQLException excepcionSql) {
            if (conexion != null) {
                try { 
                    conexion.rollback(); 
                } catch (SQLException ex) { 
                    LOGGER.log(Level.SEVERE, "Fallo crítico al ejecutar rollback de empleado", ex); 
                }
            }
            LOGGER.log(Level.SEVERE, "Fallo técnico en transacción de inserción de Empleado", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("Error de infraestructura al guardar el empleado corporativo.", excepcionSql);
        } finally {
            cerrarConexionFina(conexion);
        }
        return registroExitoso;
    }

    public boolean registrarNuevoCliente(EmpleadoDTO empleadoComoCliente) throws ExcepcionSistemaBaseDatos {
        Connection conexion = null;
        boolean registroExitoso = false;

        try {
            conexion = databaseConnection.getConnection();
            conexion.setAutoCommit(false);

            UsuarioDAO usuarioDAO = new UsuarioDAO();
            int idUsuarioGenerado = usuarioDAO.registrarUsuario((UsuarioDTO) empleadoComoCliente, null, null, conexion);
            
            if (idUsuarioGenerado > 0) {
                ClienteDTO nuevoCliente = new ClienteDTO();
                nuevoCliente.setIdUsuario(idUsuarioGenerado);
                nuevoCliente.setNombre(empleadoComoCliente.getNombre());
                nuevoCliente.setApellidoPaterno(empleadoComoCliente.getApellidoPaterno());
                nuevoCliente.setApellidoMaterno(empleadoComoCliente.getApellidoMaterno());
                nuevoCliente.setTelefono(empleadoComoCliente.getTelefono());
                nuevoCliente.setEmail(empleadoComoCliente.getEmail());
                nuevoCliente.setEmailCliente(empleadoComoCliente.getEmailEmpleado());
                nuevoCliente.setDireccion(empleadoComoCliente.getDireccion());
                nuevoCliente.setCodigoPostal(empleadoComoCliente.getCodigoPostal());
                nuevoCliente.setCiudad(empleadoComoCliente.getCiudad());

                ClienteDAO clienteDAO = new ClienteDAO();
                registroExitoso = clienteDAO.registrarCliente(nuevoCliente, conexion);
            }

            if (registroExitoso) {
                conexion.commit();
                LOGGER.log(Level.INFO, "Transacción exitosa: Cliente registrado con ID {0}", idUsuarioGenerado);
            } else {
                conexion.rollback();
            }

        } catch (SQLException excepcionSql) {
            if (conexion != null) {
                try { 
                    conexion.rollback(); 
                } catch (SQLException ex) { 
                    LOGGER.log(Level.SEVERE, "Fallo crítico al ejecutar rollback de cliente", ex); 
                }
            }
            LOGGER.log(Level.SEVERE, "Fallo técnico en transacción de inserción de Cliente", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("Error de infraestructura al guardar el cliente.", excepcionSql);
        } finally {
            cerrarConexionFina(conexion);
        }
        return registroExitoso;
    }

    private void cerrarConexionFina(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.setAutoCommit(true);
                conexion.close();
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "No se pudo cerrar la conexión de forma limpia", ex);
            }
        }
    }
}