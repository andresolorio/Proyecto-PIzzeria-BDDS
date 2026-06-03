/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.uv.mx.italiapizza.logic.interfaces;

import java.util.List;

import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;

/**
 *
 * @author m1ch3
 */

public interface IProductoDAO {
    boolean registrar(ProductoDTO producto) throws ExcepcionSistemaBaseDatos;
    boolean actualizar(ProductoDTO producto) throws ExcepcionSistemaBaseDatos;
    boolean eliminarPorId(int idProducto) throws ExcepcionSistemaBaseDatos;
    ProductoDTO obtenerPorCodigo(String codigoProducto) throws ExcepcionSistemaBaseDatos;
    List<ProductoDTO> obtenerPorNombre(String nombreProducto) throws ExcepcionSistemaBaseDatos;
    List<ProductoDTO> obtenerTodos() throws ExcepcionSistemaBaseDatos;
}
