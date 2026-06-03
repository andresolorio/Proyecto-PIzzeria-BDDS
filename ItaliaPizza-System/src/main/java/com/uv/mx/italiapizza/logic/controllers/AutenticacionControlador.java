/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.controllers;


import com.uv.mx.italiapizza.logic.dataaccessobject.UsuarioDAO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.utils.ConstantesSistema;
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
        }

        return rolObtenido;
    }

    public void cerrarSesion() {
        if (nombreUsuarioSesionActiva != null) {
            LOGGER.log(Level.INFO, "Cerrando sesión para el usuario: {0}", nombreUsuarioSesionActiva);
            nombreUsuarioSesionActiva = null;
            rolUsuarioSesionActiva = null;
        }
    }
}