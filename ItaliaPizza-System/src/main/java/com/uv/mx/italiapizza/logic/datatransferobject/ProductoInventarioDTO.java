/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.datatransferobject;

/**
 *
 * @author m1ch3
 */
public class ProductoInventarioDTO {

    private int idValidacionInventario;
    private int idProducto;
    private String codigoProducto;
    private String nombreProducto;
    private float precio;
    private String restricciones;
    private int cantidadSistema;
    private int cantidadFisica;
    private int diferencia;
    private String resultadoValidacion;

    public ProductoInventarioDTO() {
    }

    public int getIdValidacionInventario() {
        return idValidacionInventario;
    }

    public void setIdValidacionInventario(int idValidacionInventario) {
        this.idValidacionInventario = idValidacionInventario;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public float getPrecio() {
        return precio;
    }

    public void setPrecio(float precio) {
        this.precio = precio;
    }

    public String getRestricciones() {
        return restricciones;
    }

    public void setRestricciones(String restricciones) {
        this.restricciones = restricciones;
    }

    public int getCantidadSistema() {
        return cantidadSistema;
    }

    public void setCantidadSistema(int cantidadSistema) {
        this.cantidadSistema = cantidadSistema;
    }

    public int getCantidadFisica() {
        return cantidadFisica;
    }

    public void setCantidadFisica(int cantidadFisica) {
        this.cantidadFisica = cantidadFisica;
    }

    public int getDiferencia() {
        return diferencia;
    }

    public void setDiferencia(int diferencia) {
        this.diferencia = diferencia;
    }

    public String getResultadoValidacion() {
        return resultadoValidacion;
    }

    public void setResultadoValidacion(String resultadoValidacion) {
        this.resultadoValidacion = resultadoValidacion;
    }

    public Object getClasificacion() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void setClasificacion(String RESULTADO_ERROR) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}