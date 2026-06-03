/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IEmpleadoDAO;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;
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
 * @author yeray
 */
public class EmpleadoDAO implements IEmpleadoDAO {

      private static final Logger LOGGER = Logger.getLogger(EmpleadoDAO.class.getName());
    private final DatabaseConnection databaseConnection;
 
 
    private static final String COLUMNAS_EMPLEADO =
            "u.idUsuario, u.nombre, u.apellidoPaterno, u.apellidoMaterno, " +
            "u.telefono, u.email, u.direccion, u.codigoPostal, u.ciudad, " +
            "u.estatus, e.nombreUsuario, e.contraseña AS contrasena, e.esAdministrador ";
 
    private static final String FROM_EMPLEADOS =
            "FROM Usuario u " +
            "INNER JOIN Empleado e ON u.idUsuario = e.idUsuario ";
 
    private static final String FILTRO_ACTIVO =
            "WHERE u.estatus = '" + ConstantesSistema.ESTATUS_ACTIVO + "' ";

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
            throw new ExcepcionSistemaBaseDatos(
                    "Ocurrió un problema al validar la disponibilidad del nombre de usuario. Intente más tarde.",
                    excepcionSql);
        }
        return insercionExitosa;
    }
    
    @Override
    public boolean verificarNombreUsuarioDuplicado(String nombreUsuario) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT COUNT(*) AS total_coincidencias FROM Empleado WHERE nombreUsuario = ?";
        boolean duplicado = false;
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, nombreUsuario);
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    duplicado = resultado.getInt("total_coincidencias") > 0;
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al verificar la unicidad del nombre de usuario", excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "Ocurrió un problema al validar la disponibilidad del nombre de usuario. Intente más tarde.",
                    excepcionSql);
        }
 
        return duplicado;
    }

    @Override
    public List<EmpleadoDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_EMPLEADO + FROM_EMPLEADOS + FILTRO_ACTIVO +
                     "ORDER BY u.nombre, u.apellidoPaterno";
 
        List<EmpleadoDTO> lista = new ArrayList<>();
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
 
            while (resultado.next()) {
                lista.add(mapearEmpleado(resultado));
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al obtener todos los empleados", excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo recuperar la lista de empleados. Intente más tarde.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public EmpleadoDTO buscarPorId(int idEmpleado) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_EMPLEADO + FROM_EMPLEADOS +
                     "WHERE u.idUsuario = ? AND u.estatus = ?";
 
        EmpleadoDTO empleado = null;
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setInt(1, idEmpleado);
            sentencia.setString(2, ConstantesSistema.ESTATUS_ACTIVO);
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    empleado = mapearEmpleado(resultado);
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al verificar la unicidad del nombre de usuario", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("Ocurrió un problema al validar la disponibilidad del nombre de usuario. Inténtelo más tarde.", excepcionSql);
        }
 
        return empleado;
    }

    @Override
    public List<EmpleadoDTO> buscarPorNombre(String nombre) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_EMPLEADO + FROM_EMPLEADOS + FILTRO_ACTIVO +
                     "AND (u.nombre LIKE ? OR u.apellidoPaterno LIKE ? OR u.apellidoMaterno LIKE ?) " +
                     "ORDER BY u.nombre, u.apellidoPaterno";
 
        List<EmpleadoDTO> lista = new ArrayList<>();
        String criterio = "%" + nombre + "%";
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, criterio);
            sentencia.setString(2, criterio);
            sentencia.setString(3, criterio);
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapearEmpleado(resultado));
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al buscar empleados por nombre: " + nombre, excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo completar la búsqueda de empleados por nombre.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public List<EmpleadoDTO> buscarPorTelefono(String telefono) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_EMPLEADO + FROM_EMPLEADOS + FILTRO_ACTIVO +
                     "AND u.telefono LIKE ? " +
                     "ORDER BY u.nombre, u.apellidoPaterno";
 
        List<EmpleadoDTO> lista = new ArrayList<>();
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, "%" + telefono + "%");
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapearEmpleado(resultado));
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al buscar empleados por teléfono", excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo completar la búsqueda de empleados por teléfono.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public List<EmpleadoDTO> buscarPorDireccion(String direccion) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_EMPLEADO + FROM_EMPLEADOS + FILTRO_ACTIVO +
                     "AND (u.direccion LIKE ? OR u.ciudad LIKE ? OR u.codigoPostal LIKE ?) " +
                     "ORDER BY u.nombre, u.apellidoPaterno";
 
        List<EmpleadoDTO> lista = new ArrayList<>();
        String criterio = "%" + direccion + "%";
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, criterio);
            sentencia.setString(2, criterio);
            sentencia.setString(3, criterio);
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapearEmpleado(resultado));
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al buscar empleados por dirección", excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo completar la búsqueda de empleados por dirección.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public boolean editarEmpleado(EmpleadoDTO empleado) throws ExcepcionSistemaBaseDatos {
        String sqlUsuario = "UPDATE Usuario " +
                            "SET nombre = ?, apellidoPaterno = ?, apellidoMaterno = ?, " +
                            "    telefono = ?, ciudad = ?, direccion = ?, codigoPostal = ? " +
                            "WHERE idUsuario = ? AND estatus = ?";
 
        String sqlEmpleado = "UPDATE Empleado " +
                             "SET nombreUsuario = ?, esAdministrador = ? " +
                             "WHERE idUsuario = ?";
 
        boolean exito = false;
 
        try (Connection conexion = databaseConnection.getConnection()) {
            conexion.setAutoCommit(false);
 
            try (PreparedStatement sentenciaUsuario = conexion.prepareStatement(sqlUsuario);
                 PreparedStatement sentenciaEmpleado = conexion.prepareStatement(sqlEmpleado)) {
 
                sentenciaUsuario.setString(1, empleado.getNombre());
                sentenciaUsuario.setString(2, empleado.getApellidoPaterno());
                sentenciaUsuario.setString(3, empleado.getApellidoMaterno());
                sentenciaUsuario.setString(4, empleado.getTelefono());
                sentenciaUsuario.setString(5, empleado.getCiudad());
                sentenciaUsuario.setString(6, empleado.getDireccion());
                sentenciaUsuario.setString(7, empleado.getCodigoPostal());
                sentenciaUsuario.setInt(8, empleado.getIdUsuario());
                sentenciaUsuario.setString(9, ConstantesSistema.ESTATUS_ACTIVO);
                sentenciaUsuario.executeUpdate();
 
                sentenciaEmpleado.setString(1, empleado.getNombreUsuario());
                sentenciaEmpleado.setBoolean(2, empleado.isEsAdministrador());
                sentenciaEmpleado.setInt(3, empleado.getIdUsuario());
                sentenciaEmpleado.executeUpdate();
 
                conexion.commit();
                exito = true;
 
            } catch (SQLException excepcionSql) {
                conexion.rollback();
                throw excepcionSql;
            } finally {
                conexion.setAutoCommit(true);
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al editar el empleado ID: " + empleado.getIdUsuario(), excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo actualizar la información del empleado en el sistema.", excepcionSql);
        }
 
        return exito;
    }

    @Override
    public boolean inactivarEmpleado(int idEmpleado) throws ExcepcionSistemaBaseDatos {
        String sql = "UPDATE Usuario SET estatus = ? WHERE idUsuario = ? AND estatus = ?";
        boolean exito = false;
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, ConstantesSistema.ESTATUS_INACTIVE);
            sentencia.setInt(2, idEmpleado);
            sentencia.setString(3, ConstantesSistema.ESTATUS_ACTIVO);
 
            exito = sentencia.executeUpdate() > 0;
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al inactivar el empleado ID: " + idEmpleado, excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "Ocurrió un error al intentar dar de baja al empleado en la base de datos.", excepcionSql);
        }
 
        return exito;
    }
    
    private EmpleadoDTO mapearEmpleado(ResultSet resultado) throws SQLException {
        EmpleadoDTO empleado = new EmpleadoDTO();
 
        empleado.setIdUsuario(resultado.getInt("idUsuario"));
        empleado.setNombre(resultado.getString("nombre"));
        empleado.setApellidoPaterno(resultado.getString("apellidoPaterno"));
        empleado.setApellidoMaterno(resultado.getString("apellidoMaterno"));
        empleado.setTelefono(resultado.getString("telefono"));
        empleado.setEmail(resultado.getString("email"));
        empleado.setDireccion(resultado.getString("direccion"));
        empleado.setCodigoPostal(resultado.getString("codigoPostal"));
        empleado.setCiudad(resultado.getString("ciudad"));
        empleado.setNombreUsuario(resultado.getString("nombreUsuario"));
        empleado.setContrasena(resultado.getString("contrasena"));
        empleado.setEsAdministrador(resultado.getBoolean("esAdministrador"));
        empleado.setEstatus(ConstantesSistema.ESTATUS_ACTIVO.equalsIgnoreCase(resultado.getString("estatus")));
 
        String rol = empleado.isEsAdministrador()
                ? ConstantesSistema.ROL_ADMINISTRADOR
                : ConstantesSistema.ROL_CAJERO;
        empleado.setTipoUsuario(rol);
 
        return empleado;
    }
}