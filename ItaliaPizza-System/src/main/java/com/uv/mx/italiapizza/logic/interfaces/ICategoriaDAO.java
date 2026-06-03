/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.CategoriaDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.util.List;

/**
 *
 * @author andre
 */
public interface ICategoriaDAO {
    List<CategoriaDTO> obtenerTodas() throws ExcepcionSistemaBaseDatos;
}
