/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.controllers;

import com.uv.mx.italiapizza.logic.dataaccessobject.UsuarioDAO;
import com.uv.mx.italiapizza.logic.dataaccessobject.EmpleadoDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;
import com.uv.mx.italiapizza.logic.utils.SesionSistema;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 
 * @author andre
 */
public class AutenticacionControlador {
    private static final Logger LOGGER = Logger.getLogger(AutenticacionControlador.class.getName());
    private final UsuarioDAO usuarioDAO;
    public static String nombreUsuarioSesionActiva;
    public static String rolUsuarioSesionActiva;

    public AutenticacionControlador() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public String iniciarSesion(String nombreUsuario, String contrasenaCifrada) throws ExcepcionSistemaBaseDatos {
        LOGGER.log(Level.INFO, "Iniciando intento de autenticación para el usuario: {0}", nombreUsuario);        
        String rolObtenido = this.usuarioDAO.obtenerRolEmpleado(nombreUsuario, contrasenaCifrada);

        if (rolObtenido.equals(ConstantesSistema.ACCESO_DENEGADO)) {
            LOGGER.log(Level.WARNING, "Autenticación rechazada: Credenciales incorrectas para el usuario {0}", nombreUsuario);
        } else {
            nombreUsuarioSesionActiva = nombreUsuario;
            rolUsuarioSesionActiva = rolObtenido;
            
            LOGGER.log(Level.INFO, "Inicio de sesión exitoso. Usuario: {0} asignado con el rol: {1}",
                    new Object[]{nombreUsuario, rolObtenido});

            try {
                com.uv.mx.italiapizza.logic.dataaccessobject.EmpleadoDAO empleadoDAO = new com.uv.mx.italiapizza.logic.dataaccessobject.EmpleadoDAO();
                List<com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO> todosLosEmpleados = empleadoDAO.obtenerTodos();

                for (com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO emp : todosLosEmpleados) {

                    boolean coincideConAlias = (emp.getNombreUsuario() != null && emp.getNombreUsuario().equalsIgnoreCase(nombreUsuario));
                    boolean coincideConEmail = (emp.getEmail() != null && emp.getEmail().equalsIgnoreCase(nombreUsuario));

                    if (coincideConAlias || coincideConEmail) {
                        com.uv.mx.italiapizza.logic.utils.SesionSistema.getInstancia().iniciarSesion(emp);
                        LOGGER.log(Level.INFO, "Singleton de sesión poblado con éxito para el empleado: {0}", emp.getNombre());
                        break;
                    }
                }
            } catch (Exception ex) {
                LOGGER.log(Level.SEVERE, "Fallo técnico al intentar emparejar el DTO en el Singleton de sesión", ex);
            }
        }

        return rolObtenido;
    }
    
    public void cerrarSesion() {
        if (nombreUsuarioSesionActiva != null) {
            LOGGER.log(Level.INFO, "Cerrando sesión para el usuario: {0}", nombreUsuarioSesionActiva);
            SesionSistema.getInstancia().cerrarSesion(); // Limpieza del Singleton al salir
            nombreUsuarioSesionActiva = null;
            rolUsuarioSesionActiva = null;
        }
    }
}