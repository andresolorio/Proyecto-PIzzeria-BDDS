/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;

/**
 *
 * @author andre
 */
public interface IEmpleadoDAO {
    boolean registrarEmpleado(EmpleadoDTO empleado) throws ExcepcionSistemaBaseDatos;

    boolean verificarNombreUsuarioDuplicado(String nombreUsuario) throws ExcepcionSistemaBaseDatos;
}
