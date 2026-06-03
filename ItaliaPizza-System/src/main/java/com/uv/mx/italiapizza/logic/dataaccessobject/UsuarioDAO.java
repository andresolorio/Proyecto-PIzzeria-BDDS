/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.UsuarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IUsuarioDAO;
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
 * @author andre
 */
public class UsuarioDAO implements IUsuarioDAO {

    private static final Logger LOGGER = Logger.getLogger(UsuarioDAO.class.getName());
    private final DatabaseConnection databaseConnection;

    public UsuarioDAO() {
        this.databaseConnection = new DatabaseConnection(); 
    }

    @Override
    public int registrarUsuario(UsuarioDTO usuario, String nombreUsuario, String contrasena, Connection conexionTransaccional) throws ExcepcionSistemaBaseDatos {
        String insertarUsuarioSql = "INSERT INTO Usuario (nombre, apellidoPaterno, apellidoMaterno, "
                + "email, telefono, estatus, ciudad, direccion, codigoPostal) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        int idUsuarioGenerado = 0;

        if (conexionTransaccional == null) {
            throw new ExcepcionSistemaBaseDatos("Error técnico: No existe un contexto transaccional activo para la tabla Usuario.");
        }

        try (PreparedStatement sentenciaUsuario = conexionTransaccional.prepareStatement(insertarUsuarioSql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            sentenciaUsuario.setString(1, usuario.getNombre());
            sentenciaUsuario.setString(2, usuario.getApellidoPaterno());
            sentenciaUsuario.setString(3, usuario.getApellidoMaterno());
            sentenciaUsuario.setString(4, usuario.getEmail());
            sentenciaUsuario.setString(5, usuario.getTelefono());
            sentenciaUsuario.setString(6, ConstantesSistema.ESTATUS_ACTIVO);
            sentenciaUsuario.setString(7, usuario.getCiudad());
            sentenciaUsuario.setString(8, usuario.getDireccion());
            sentenciaUsuario.setString(9, usuario.getCodigoPostal());

            sentenciaUsuario.executeUpdate();

            try (ResultSet llavesGeneradas = sentenciaUsuario.getGeneratedKeys()) {
                if (llavesGeneradas.next()) {
                    idUsuarioGenerado = llavesGeneradas.getInt(1);
                }
            }

        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al registrar los datos generales del usuario en la tabla Usuario", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("No se pudo registrar la información del usuario. Verifique que el correo electrónico no esté duplicado.", excepcionSql);
        }

        return idUsuarioGenerado;
    }

    @Override
    public boolean editarUsuario(UsuarioDTO usuario) throws ExcepcionSistemaBaseDatos {
        String actualizarUsuarioSql = "UPDATE Usuario SET nombre = ?, apellidoPaterno = ?, apellidoMaterno = ?, telefono = ?, ciudad = ?, direccion = ?, codigoPostal = ? WHERE idUsuario = ?";
        boolean actualizacionExitosa = false;

        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(actualizarUsuarioSql)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getApellidoPaterno());
            sentencia.setString(3, usuario.getApellidoMaterno());
            sentencia.setString(4, usuario.getTelefono());
            sentencia.setString(5, usuario.getCiudad());
            sentencia.setString(6, usuario.getDireccion());
            sentencia.setString(7, usuario.getCodigoPostal());
            sentencia.setInt(8, usuario.getIdUsuario());

            actualizacionExitosa = sentencia.executeUpdate() > 0;
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al editar los datos del usuario", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("No se pudo actualizar la información del usuario en el sistema.", excepcionSql);
        }

        return actualizacionExitosa;
    }

    @Override
    public boolean eliminarUsuario(int idUsuario) throws ExcepcionSistemaBaseDatos {
        String llamarProcedimientoEliminar = "{CALL spr_eliminar_usuario(?)}";
        boolean eliminacionExitosa = false;

        try (Connection conexion = databaseConnection.getConnection();
             CallableStatement sentenciaProcedimiento = conexion.prepareCall(llamarProcedimientoEliminar)) {

            sentenciaProcedimiento.setInt(1, idUsuario);
            sentenciaProcedimiento.execute();
            eliminacionExitosa = true;
            
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico en la ejecución del procedimiento spr_eliminar_usuario", excepcionSql);           
            if ("45000".equals(excepcionSql.getSQLState())) {
                throw new ExcepcionSistemaBaseDatos(excepcionSql.getMessage(), excepcionSql);
            }      
            throw new ExcepcionSistemaBaseDatos("Ocurrió un error al intentar dar de baja al usuario en la base de datos.", excepcionSql);
        }

        return eliminacionExitosa;
    }

    @Override
    public List<UsuarioDTO> buscarUsuarios(String criterio) throws ExcepcionSistemaBaseDatos {
        String buscarUsuariosSql = "SELECT u.*, e.esAdministrador, " +
                "CASE WHEN c.idUsuario IS NOT NULL THEN 'Cliente' " +
                "     WHEN e.idUsuario IS NOT NULL THEN 'Empleado' END AS tipoUsuario " +
                "FROM Usuario u " +
                "LEFT JOIN Cliente c ON u.idUsuario = c.idUsuario " +
                "LEFT JOIN Empleado e ON u.idUsuario = e.idUsuario " +
                "WHERE (u.nombre LIKE ? OR u.direccion LIKE ? OR u.telefono LIKE ?) AND u.estatus = ?";
                
        List<UsuarioDTO> listaUsuariosEncontrados = new ArrayList<>();
        String criterioConComodines = "%" + criterio + "%";

        try (Connection conexion = databaseConnection.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(buscarUsuariosSql)) {

            sentencia.setString(1, criterioConComodines);
            sentencia.setString(2, criterioConComodines);
            sentencia.setString(3, criterioConComodines);
            sentencia.setString(4, ConstantesSistema.ESTATUS_ACTIVO);

            try (ResultSet resultadoConsulta = sentencia.executeQuery()) {
                while (resultadoConsulta.next()) {
                    UsuarioDTO usuario = new UsuarioDTO();
                    usuario.setIdUsuario(resultadoConsulta.getInt("idUsuario"));
                    usuario.setNombre(resultadoConsulta.getString("nombre"));
                    usuario.setApellidoPaterno(resultadoConsulta.getString("apellidoPaterno"));
                    usuario.setApellidoMaterno(resultadoConsulta.getString("apellidoMaterno"));
                    usuario.setEmail(resultadoConsulta.getString("email"));
                    usuario.setTelefono(resultadoConsulta.getString("telefono"));
                    usuario.setCiudad(resultadoConsulta.getString("ciudad"));
                    usuario.setDireccion(resultadoConsulta.getString("direccion"));
                    usuario.setCodigoPostal(resultadoConsulta.getString("codigoPostal"));
                    
                    String tipo = resultadoConsulta.getString("tipoUsuario");
                    if ("Empleado".equals(tipo)) {
                        boolean esAdmin = resultadoConsulta.getBoolean("esAdministrador");
                        usuario.setTipoUsuario(esAdmin ? ConstantesSistema.ROL_ADMINISTRADOR : ConstantesSistema.ROL_CAJERO);
                    } else {
                        usuario.setTipoUsuario("Cliente");
                    }
                    
                    usuario.setEstatus(resultadoConsulta.getString("estatus").equalsIgnoreCase(ConstantesSistema.ESTATUS_ACTIVO));

                    listaUsuariosEncontrados.add(usuario);
                }
            }
        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al realizar la búsqueda de usuarios", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("No se pudo completar la búsqueda de usuarios en este momento.", excepcionSql);
        }

        return listaUsuariosEncontrados;
    }

    public String obtenerRolEmpleado(String email, String contrasenaCifrada) throws ExcepcionSistemaBaseDatos {
        String consultaAutenticarSql = "SELECT fnc_obtener_rol_empleado(?, ?) AS rol_obtenido";
        String rolResultado = ConstantesSistema.ACCESO_DENEGADO;

        try (Connection conexion = databaseConnection.getConnection(); PreparedStatement sentenciaPreparada = conexion.prepareStatement(consultaAutenticarSql)) {

            sentenciaPreparada.setString(1, email); 
            sentenciaPreparada.setString(2, contrasenaCifrada); 

            try (ResultSet resultadoConsulta = sentenciaPreparada.executeQuery()) {
                if (resultadoConsulta.next()) {
                    rolResultado = resultadoConsulta.getString("rol_obtenido");
                }
            }

        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico en la capa DAO al invocar fnc_obtener_rol_empleado usando el email", excepcionSql);
            throw new ExcepcionSistemaBaseDatos("Error de comunicación con el servicio de autenticación corporativo.", excepcionSql);
        }

        return rolResultado;
    }
}