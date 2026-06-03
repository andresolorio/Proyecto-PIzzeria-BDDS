/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.sql.Connection;
import java.util.List;

/**
 *
 * @author Yeray
 */
public interface IEmpleadoDAO {
    boolean registrarEmpleado(EmpleadoDTO empleado, Connection conexionTransaccional) throws ExcepcionSistemaBaseDatos;
    
    boolean verificarNombreUsuarioDuplicado(String nombreUsuario) throws ExcepcionSistemaBaseDatos;
 
    List<EmpleadoDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos;
 
    List<EmpleadoDTO> buscarPorNombre(String nombre) throws ExcepcionSistemaBaseDatos;
 
    List<EmpleadoDTO> buscarPorTelefono(String telefono) throws ExcepcionSistemaBaseDatos;
 
    List<EmpleadoDTO> buscarPorDireccion(String direccion) throws ExcepcionSistemaBaseDatos;
 
    EmpleadoDTO buscarPorId(int idEmpleado) throws ExcepcionSistemaBaseDatos;
 
    boolean editarEmpleado(EmpleadoDTO empleado) throws ExcepcionSistemaBaseDatos;
 
    boolean inactivarEmpleado(int idEmpleado) throws ExcepcionSistemaBaseDatos;
}
