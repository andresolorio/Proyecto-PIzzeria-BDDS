/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.UsuarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.sql.Connection;
import java.util.List;

/**
 * 
 * @author andre
 */
public interface IUsuarioDAO {
    int registrarUsuario(UsuarioDTO usuario, String nombreUsuario, String contrasena, Connection conexionTransaccional) throws ExcepcionSistemaBaseDatos;

    boolean editarUsuario(UsuarioDTO usuario) throws ExcepcionSistemaBaseDatos;

    boolean eliminarUsuario(int idUsuario) throws ExcepcionSistemaBaseDatos;

    List<UsuarioDTO> buscarUsuarios(String criterio) throws ExcepcionSistemaBaseDatos;

    String obtenerRolEmpleado(String nombreUsuario, String contrasena) throws ExcepcionSistemaBaseDatos;
}