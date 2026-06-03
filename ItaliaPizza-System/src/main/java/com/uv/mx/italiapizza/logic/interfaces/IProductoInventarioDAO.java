/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import java.util.List;

import com.uv.mx.italiapizza.logic.datatransferobject.ProductoInventarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
/**
 *
 * @author m1ch3
 */
public interface IProductoInventarioDAO {

    boolean registrarValidacion(ProductoInventarioDTO productoInventario) throws ExcepcionSistemaBaseDatos;
    ProductoInventarioDTO obtenerValidacionPorId(int idValidacionInventario) throws ExcepcionSistemaBaseDatos;
    List<ProductoInventarioDTO> obtenerProductosDisponibles() throws ExcepcionSistemaBaseDatos;
    String validarDiferenciaInventario(int idProducto, int cantidadFisica) throws ExcepcionSistemaBaseDatos;
}