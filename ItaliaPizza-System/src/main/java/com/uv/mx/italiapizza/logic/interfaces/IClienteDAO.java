/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.sql.Connection;

/**
 *
 * @author andre
 */
public interface IClienteDAO {
    boolean registrarCliente(ClienteDTO cliente, Connection conexionTransaccional) throws ExcepcionSistemaBaseDatos;
}
