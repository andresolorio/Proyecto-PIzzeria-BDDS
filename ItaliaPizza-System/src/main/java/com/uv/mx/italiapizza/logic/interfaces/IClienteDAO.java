package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.util.List;

/**
 *
 * @author yeray
 */
public interface IClienteDAO {
    
    boolean registarCliente(ClienteDTO cliente) throws ExcepcionSistemaBaseDatos;
    
    List<ClienteDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos;
    
    ClienteDTO buscarPorID (int idCliente) throws ExcepcionSistemaBaseDatos;
    
    List<ClienteDTO> buscarPorNombre(String nombre) throws ExcepcionSistemaBaseDatos;
    
    List<ClienteDTO> buscarPorTelefono(String telefono) throws ExcepcionSistemaBaseDatos;
    
    List<ClienteDTO> buscarPorDireccion(String direccion) throws ExcepcionSistemaBaseDatos;
    
    boolean editarCliente(ClienteDTO cliente) throws ExcepcionSistemaBaseDatos;
    
    boolean inactivarCliente(int idCliente) throws ExcepcionSistemaBaseDatos;
    
    
}
