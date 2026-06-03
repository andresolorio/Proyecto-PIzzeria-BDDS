/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.util.List;

/**
 *
 * @author yeray
 */
public interface IInventarioDAO {
    List<ProductoDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos;
 
    boolean registrarProducto(ProductoDTO producto) throws ExcepcionSistemaBaseDatos;
}
