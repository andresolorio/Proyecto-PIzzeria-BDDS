/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.sql.Connection;
import java.util.List;

/**
 *
 * @author andre
 */
public interface IClienteDAO {
    boolean registrarCliente(ClienteDTO cliente, Connection conexionTransaccional) throws ExcepcionSistemaBaseDatos;
    
    List<ClienteDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos;
    
    ClienteDTO buscarPorID (int idCliente) throws ExcepcionSistemaBaseDatos;
    
    List<ClienteDTO> buscarPorNombre(String nombre) throws ExcepcionSistemaBaseDatos;
    
    List<ClienteDTO> buscarPorTelefono(String telefono) throws ExcepcionSistemaBaseDatos;
    
    List<ClienteDTO> buscarPorDireccion(String direccion) throws ExcepcionSistemaBaseDatos;
    
    boolean editarCliente(ClienteDTO cliente) throws ExcepcionSistemaBaseDatos;
    
    boolean inactivarCliente(int idCliente) throws ExcepcionSistemaBaseDatos;  
}
