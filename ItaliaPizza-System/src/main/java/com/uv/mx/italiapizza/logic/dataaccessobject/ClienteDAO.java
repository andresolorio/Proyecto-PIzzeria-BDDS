/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IClienteDAO;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;
import java.sql.CallableStatement;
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
 * @author yeray
 */
public class ClienteDAO implements IClienteDAO{
    
    private static final Logger LOGGER = Logger.getLogger(ClienteDAO.class.getName());
    private final DatabaseConnection databaseConnection;
 
    private static final String COLUMNAS_CLIENTE =
            "u.idUsuario, u.nombre, u.apellidoPaterno, u.apellidoMaterno, " +
            "u.telefono, u.email, u.direccion, u.codigoPostal, u.ciudad, " +
            "u.estatus, c.fechaRegistro ";
 
    private static final String FROM_CLIENTES =
            "FROM Usuario u " +
            "INNER JOIN Cliente c ON u.idUsuario = c.idUsuario ";
 
    private static final String FILTRO_ACTIVO =
            "WHERE u.estatus = '" + ConstantesSistema.ESTATUS_ACTIVO + "' ";
 
 
    public ClienteDAO() {
        this.databaseConnection = new DatabaseConnection();
    }

    @Override
    public List<ClienteDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_CLIENTE + FROM_CLIENTES + FILTRO_ACTIVO +
                     "ORDER BY u.nombre, u.apellidoPaterno";
 
        List<ClienteDTO> lista = new ArrayList<>();
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
 
            while (resultado.next()) {
                lista.add(mapearCliente(resultado));
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al obtener todos los clientes", excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo recuperar la lista de clientes. Intente más tarde.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public ClienteDTO buscarPorID(int idCliente) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_CLIENTE + FROM_CLIENTES +
                     "WHERE u.idUsuario = ? AND u.estatus = ?";
 
        ClienteDTO cliente = null;
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setInt(1, idCliente);
            sentencia.setString(2, ConstantesSistema.ESTATUS_ACTIVO);
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    cliente = mapearCliente(resultado);
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al buscar cliente por ID: " + idCliente, excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "Ocurrió un error al buscar el cliente con ID " + idCliente + ".", excepcionSql);
        }
 
        return cliente;
    }

    @Override
    public List<ClienteDTO> buscarPorNombre(String nombre) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_CLIENTE + FROM_CLIENTES + FILTRO_ACTIVO +
                     "AND (u.nombre LIKE ? OR u.apellidoPaterno LIKE ? OR u.apellidoMaterno LIKE ?) " +
                     "ORDER BY u.nombre, u.apellidoPaterno";
 
        List<ClienteDTO> lista = new ArrayList<>();
        String criterio = "%" + nombre + "%";
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, criterio);
            sentencia.setString(2, criterio);
            sentencia.setString(3, criterio);
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapearCliente(resultado));
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al buscar clientes por nombre: " + nombre, excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo completar la búsqueda de clientes por nombre.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public List<ClienteDTO> buscarPorTelefono(String telefono) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_CLIENTE + FROM_CLIENTES + FILTRO_ACTIVO +
                     "AND u.telefono LIKE ? " +
                     "ORDER BY u.nombre, u.apellidoPaterno";
 
        List<ClienteDTO> lista = new ArrayList<>();
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, "%" + telefono + "%");
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapearCliente(resultado));
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al buscar clientes por teléfono", excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo completar la búsqueda de clientes por teléfono.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public List<ClienteDTO> buscarPorDireccion(String direccion) throws ExcepcionSistemaBaseDatos {
        String sql = "SELECT " + COLUMNAS_CLIENTE + FROM_CLIENTES + FILTRO_ACTIVO +
                     "AND (u.direccion LIKE ? OR u.ciudad LIKE ? OR u.codigoPostal LIKE ?) " +
                     "ORDER BY u.nombre, u.apellidoPaterno";
 
        List<ClienteDTO> lista = new ArrayList<>();
        String criterio = "%" + direccion + "%";
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, criterio);
            sentencia.setString(2, criterio);
            sentencia.setString(3, criterio);
 
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapearCliente(resultado));
                }
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al buscar clientes por dirección", excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo completar la búsqueda de clientes por dirección.", excepcionSql);
        }
 
        return lista;
    }

    @Override
    public boolean editarCliente(ClienteDTO cliente) throws ExcepcionSistemaBaseDatos {
        String sql = "UPDATE Usuario " +
                     "SET nombre = ?, apellidoPaterno = ?, apellidoMaterno = ?, " +
                     "    telefono = ?, ciudad = ?, direccion = ?, codigoPostal = ? " +
                     "WHERE idUsuario = ? AND estatus = ?";
 
        boolean exito = false;
 
        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
 
            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getApellidoPaterno());
            sentencia.setString(3, cliente.getApellidoMaterno());
            sentencia.setString(4, cliente.getTelefono());
            sentencia.setString(5, cliente.getCiudad());
            sentencia.setString(6, cliente.getDireccion());
            sentencia.setString(7, cliente.getCodigoPostal());
            sentencia.setInt(8, cliente.getIdUsuario());
            sentencia.setString(9, ConstantesSistema.ESTATUS_ACTIVO);
 
            exito = sentencia.executeUpdate() > 0;
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al editar el cliente ID: " + cliente.getIdUsuario(), excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo actualizar la información del cliente en el sistema.", excepcionSql);
        }
 
        return exito;
    }

    @Override
    public boolean inactivarCliente(int idCliente) throws ExcepcionSistemaBaseDatos {
        String sql = "{CALL spr_eliminar_usuario(?)}";
        boolean exito = false;
 
        try (Connection conexion = databaseConnection.getConnection();
             CallableStatement sentencia = conexion.prepareCall(sql)) {
 
            sentencia.setInt(1, idCliente);
            sentencia.execute();
            exito = true;
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al inactivar el cliente ID: " + idCliente, excepcionSql);
            if ("45000".equals(excepcionSql.getSQLState())) {
                throw new ExcepcionSistemaBaseDatos(excepcionSql.getMessage(), excepcionSql);
            }
            throw new ExcepcionSistemaBaseDatos(
                    "Ocurrió un error al intentar dar de baja al cliente en la base de datos.", excepcionSql);
        }
 
        return exito;
    }
 
    private ClienteDTO mapearCliente(ResultSet resultado) throws SQLException {
        ClienteDTO cliente = new ClienteDTO();
 
        cliente.setIdUsuario(resultado.getInt("idUsuario"));
        cliente.setNombre(resultado.getString("nombre"));
        cliente.setApellidoPaterno(resultado.getString("apellidoPaterno"));
        cliente.setApellidoMaterno(resultado.getString("apellidoMaterno"));
        cliente.setTelefono(resultado.getString("telefono"));
        cliente.setEmail(resultado.getString("email"));
        cliente.setDireccion(resultado.getString("direccion"));
        cliente.setCodigoPostal(resultado.getString("codigoPostal"));
        cliente.setCiudad(resultado.getString("ciudad"));
        cliente.setTipoUsuario("Cliente");
        cliente.setEstatus(ConstantesSistema.ESTATUS_ACTIVO.equalsIgnoreCase(resultado.getString("estatus")));
 
        java.sql.Date fechaSql = resultado.getDate("fechaRegistro");
        if (fechaSql != null) {
            cliente.setFechaRegistro(fechaSql.toLocalDate());
        }
 
        return cliente;
    }

    @Override
    public boolean registarCliente(ClienteDTO cliente) throws ExcepcionSistemaBaseDatos {
        String sqlUsuario = "INSERT INTO Usuario (nombre, apellidoPaterno, apellidoMaterno, " +
                            "email, telefono, estatus, ciudad, direccion, codigoPostal) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
 
        String sqlCliente = "INSERT INTO Cliente (idUsuario, fechaRegistro) VALUES (?, CURDATE())";
 
        boolean exito = false;
 
        try (Connection conexion = databaseConnection.getConnection()) {
            conexion.setAutoCommit(false);
 
            try (PreparedStatement sentenciaUsuario = conexion.prepareStatement(
                         sqlUsuario, java.sql.Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement sentenciaCliente = conexion.prepareStatement(sqlCliente)) {
 
                sentenciaUsuario.setString(1, cliente.getNombre());
                sentenciaUsuario.setString(2, cliente.getApellidoPaterno());
                sentenciaUsuario.setString(3, cliente.getApellidoMaterno());
                sentenciaUsuario.setString(4, cliente.getEmail());
                sentenciaUsuario.setString(5, cliente.getTelefono());
                sentenciaUsuario.setString(6, ConstantesSistema.ESTATUS_ACTIVO);
                sentenciaUsuario.setString(7, cliente.getCiudad());
                sentenciaUsuario.setString(8, cliente.getDireccion());
                sentenciaUsuario.setString(9, cliente.getCodigoPostal());
                sentenciaUsuario.executeUpdate();
 
                try (ResultSet llavesGeneradas = sentenciaUsuario.getGeneratedKeys()) {
                    if (llavesGeneradas.next()) {
                        int idGenerado = llavesGeneradas.getInt(1);
                        cliente.setIdUsuario(idGenerado);
 
                        sentenciaCliente.setInt(1, idGenerado);
                        sentenciaCliente.executeUpdate();
                    }
                }
 
                conexion.commit();
                exito = true;
 
            } catch (SQLException excepcionSql) {
                conexion.rollback();
                throw excepcionSql;
            } finally {
                conexion.setAutoCommit(true);
            }
 
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al registrar el cliente: " + cliente.getEmail(), excepcionSql);
            throw new ExcepcionSistemaBaseDatos(
                    "No se pudo registrar el cliente. Verifique que el correo electrónico no esté duplicado.",
                    excepcionSql);
        }
 
        return exito;
    }

}
