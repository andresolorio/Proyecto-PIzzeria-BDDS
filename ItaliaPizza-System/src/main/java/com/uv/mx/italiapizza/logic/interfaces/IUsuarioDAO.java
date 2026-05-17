/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;


import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.UsuarioDTO;
import java.sql.SQLException;
import java.util.List;

/**
 * 
 * @author andre
 */

public interface IUsuarioDAO {
    boolean registrarUsuario(UsuarioDTO usuario) throws SQLException;
    
    boolean modificarUsuario(UsuarioDTO usuario) throws SQLException;
    
    boolean eliminarUsuarioLogico(int idUsuario) throws SQLException;
  
    List<UsuarioDTO> buscarUsuarios(String criterio) throws SQLException;
    
    EmpleadoDTO autenticarEmpleado(String nombreUsuario, String contrasena) throws SQLException;
}