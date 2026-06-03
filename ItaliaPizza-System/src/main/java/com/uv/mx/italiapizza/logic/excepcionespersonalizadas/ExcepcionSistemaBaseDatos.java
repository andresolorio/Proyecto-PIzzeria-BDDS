/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.excepcionespersonalizadas;

/**
 *
 * @author andre
 */
public class ExcepcionSistemaBaseDatos extends Exception {

    public ExcepcionSistemaBaseDatos(String mensaje) {
        super(mensaje);
    }

    public ExcepcionSistemaBaseDatos(String mensaje, Throwable causa) {
        super(mensaje, causa); 
    }
}