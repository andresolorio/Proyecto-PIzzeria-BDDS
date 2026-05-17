/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.UsuarioDTO;
import com.uv.mx.italiapizza.logic.interfaces.IUsuarioDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 *
 * @author andre
 */
public class UsuarioDAO implements IUsuarioDAO {

    private static final Logger LOGGER = Logger.getLogger(UsuarioDAO.class.getName());
    private final DatabaseConnection conexionBD;

    public UsuarioDAO() {
        this.conexionBD = new DatabaseConnection();
    }

    @Override
    public boolean registrarUsuario(UsuarioDTO usuario) throws SQLException {
        String consulta = "INSERT INTO Usuario (nombre, apellidoPaterno, apellidoMaterno, email, telefono, estatus, ciudad, direccion, codigoPostal) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        boolean registroExitoso = false;

        try (Connection conexion = conexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellidoPaterno());
            sentencia.setString(3, usuario.getApellidoMaterno());
            sentencia.setString(4, usuario.getEmail());
            sentencia.setString(5, usuario.getTelefono());
            String cadenaEstatus = usuario.isEstatus() ? "Activo" : "Inactivo";
            sentencia.setString(6, cadenaEstatus);
            sentencia.setString(7, usuario.getCiudad());
            sentencia.setString(8, usuario.getDireccion());
            sentencia.setString(9, usuario.getCodigoPostal());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > 0) {
                registroExitoso = true;
            }
        } catch (SQLException excepcion) {
            LOGGER.severe("Error al registrar usuario en la base de datos: " + excepcion.getMessage());
            throw excepcion;
        }

        return registroExitoso;
    }

    @Override
    public boolean modificarUsuario(UsuarioDTO usuario) throws SQLException {
        String consulta = "UPDATE Usuario SET nombre = ?, apellidoPaterno = ?, apellidoMaterno = ?, email = ?, telefono = ?, estatus = ?, ciudad = ?, direccion = ?, codigoPostal = ? WHERE idUsuario = ?";
        boolean modificacionExitosa = false;

        try (Connection conexion = conexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellidoPaterno());
            sentencia.setString(3, usuario.getApellidoMaterno());
            sentencia.setString(4, usuario.getEmail());
            sentencia.setString(5, usuario.getTelefono());
            String cadenaEstatus = usuario.isEstatus() ? "Activo" : "Inactivo";
            sentencia.setString(6, cadenaEstatus);
            sentencia.setString(7, usuario.getCiudad());
            sentencia.setString(8, usuario.getDireccion());
            sentencia.setString(9, usuario.getCodigoPostal());
            sentencia.setInt(10, usuario.getIdUsuario());

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > 0) {
                modificacionExitosa = true;
            }
        } catch (SQLException excepcion) {
            LOGGER.severe("Error al modificar usuario: " + excepcion.getMessage());
            throw excepcion;
        }

        return modificacionExitosa;
    }

    @Override
    public boolean eliminarUsuarioLogico(int idUsuario) throws SQLException {
        String consulta = "UPDATE Usuario SET estatus = 'Inactivo' WHERE idUsuario = ?";
        boolean eliminacionExitosa = false;

        try (Connection conexion = conexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setInt(1, idUsuario);

            int filasAfectadas = sentencia.executeUpdate();
            if (filasAfectadas > 0) {
                eliminacionExitosa = true;
            }
        } catch (SQLException excepcion) {
            LOGGER.severe("Error al realizar la baja lógica del usuario: " + excepcion.getMessage());
            throw excepcion;
        }

        return eliminacionExitosa;
    }

    @Override
    public List<UsuarioDTO> buscarUsuarios(String criterio) throws SQLException {
        String consulta = "SELECT idUsuario, nombre, apellidoPaterno, apellidoMaterno, email, telefono, estatus, ciudad, direccion, codigoPostal FROM Usuario WHERE nombre LIKE ? OR apellidoPaterno LIKE ? OR telefono LIKE ?";
        List<UsuarioDTO> listaUsuarios = new ArrayList<>();

        try (Connection conexion = conexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            String patronBusqueda = "%" + criterio + "%";
            sentencia.setString(1, patronBusqueda);
            sentencia.setString(2, patronBusqueda);
            sentencia.setString(3, patronBusqueda);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    UsuarioDTO usuario = new UsuarioDTO();
                    usuario.setIdUsuario(resultado.getInt("idUsuario"));
                    usuario.setNombre(resultado.getString("nombre"));
                    usuario.setApellidoPaterno(resultado.getString("apellidoPaterno"));
                    usuario.setApellidoMaterno(resultado.getString("apellidoMaterno"));
                    usuario.setEmail(resultado.getString("email"));
                    usuario.setTelefono(resultado.getString("telefono"));
                    String cadenaEstatus = usuario.isEstatus() ? "Activo" : "Inactivo";
                    sentencia.setString(6, cadenaEstatus);
                    usuario.setCiudad(resultado.getString("ciudad"));
                    usuario.setDireccion(resultado.getString("direccion"));
                    usuario.setCodigoPostal(resultado.getString("codigoPostal"));
                    
                    listaUsuarios.add(usuario);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.severe("Error al buscar usuarios con el criterio: " + criterio + ". " + excepcion.getMessage());
            throw excepcion;
        }

        return listaUsuarios;
    }

    @Override
    public EmpleadoDTO autenticarEmpleado(String nombreUsuario, String contrasena) throws SQLException {
        String consulta = "SELECT e.idUsuario, e.nombreUsuario, e.esAdministrador, e.email, u.nombre, u.apellidoPaterno FROM Empleado e INNER JOIN Usuario u ON e.idUsuario = u.idUsuario WHERE e.nombreUsuario = ? AND e.contraseña = ? AND u.estatus = 'Activo'";
        EmpleadoDTO empleadoAutenticado = null;

        try (Connection conexion = conexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, nombreUsuario);
            sentencia.setString(2, contrasena);

            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    empleadoAutenticado = new EmpleadoDTO();
                    empleadoAutenticado.setIdUsuario(resultado.getInt("idUsuario"));
                    empleadoAutenticado.setNombreUsuario(resultado.getString("nombreUsuario"));
                    empleadoAutenticado.setEsAdministrador(resultado.getBoolean("esAdministrador"));
                    empleadoAutenticado.setEmail(resultado.getString("email"));
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.severe("Error durante la autenticación del empleado: " + excepcion.getMessage());
            throw excepcion;
        }

        return empleadoAutenticado;
    }
}