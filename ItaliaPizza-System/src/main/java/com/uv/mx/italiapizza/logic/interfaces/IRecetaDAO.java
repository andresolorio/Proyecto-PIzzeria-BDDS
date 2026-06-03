/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import java.util.List;

import com.uv.mx.italiapizza.logic.datatransferobject.RecetaDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;

/**
 *
 * @author m1ch3
 */

public interface IRecetaDAO {

    boolean registrar(RecetaDTO receta) throws ExcepcionSistemaBaseDatos;
    boolean actualizar(RecetaDTO receta) throws ExcepcionSistemaBaseDatos;
    boolean eliminar(int idProductoPadre, int idProductoInsumo) throws ExcepcionSistemaBaseDatos;
    List<RecetaDTO> obtenerPorProductoPadre(int idProductoPadre) throws ExcepcionSistemaBaseDatos;
}