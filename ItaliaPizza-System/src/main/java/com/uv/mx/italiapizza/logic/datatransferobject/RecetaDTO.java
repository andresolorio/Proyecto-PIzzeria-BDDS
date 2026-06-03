/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.datatransferobject;

/**
 *
 * @author m1ch3
 */
public class RecetaDTO {

    private int idProductoPadre;
    private int idProductoInsumo;
    private float cantidad;

    public RecetaDTO() {
    }

    public RecetaDTO(
            int idProductoPadre,
            int idProductoInsumo,
            float cantidad) {
        this.idProductoPadre = idProductoPadre;
        this.idProductoInsumo = idProductoInsumo;
        this.cantidad = cantidad;
    }

    public int getIdProductoPadre() {
        return idProductoPadre;
    }

    public void setIdProductoPadre(int idProductoPadre) {
        this.idProductoPadre = idProductoPadre;
    }

    public int getIdProductoInsumo() {
        return idProductoInsumo;
    }

    public void setIdProductoInsumo(int idProductoInsumo) {
        this.idProductoInsumo = idProductoInsumo;
    }

    public float getCantidad() {
        return cantidad;
    }

    public void setCantidad(float cantidad) {
        this.cantidad = cantidad;
    }
}
