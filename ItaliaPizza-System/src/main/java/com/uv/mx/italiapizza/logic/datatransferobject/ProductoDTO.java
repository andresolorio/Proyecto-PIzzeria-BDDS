/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.datatransferobject;

import java.time.LocalDate;

/**
 *
 * @author andre
 */
public class ProductoDTO {
    private int idProducto;
    private String nombreProducto;
    private String estatus;
    private String codigoProducto;
    private String restriccion;
    private byte[] foto;
    private double precioUnitorio;
    private LocalDate caducidad;
    
    private CategoriaDTO categoria;
    
    public ProductoDTO() {
    }
    
    public ProductoDTO(int idProducto, String nombreProducto, String estatus, String codigoProducto, 
                       String restriccion, byte[] foto, double precioUnitorio, LocalDate caducidad, 
                       CategoriaDTO categoria) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.estatus = estatus;
        this.codigoProducto = codigoProducto;
        this.restriccion = restriccion;
        this.foto = foto;
        this.precioUnitorio = precioUnitorio;
        this.caducidad = caducidad;
        this.categoria = categoria;
    }
    
    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getEstatus() {
        return estatus;
    }

    public void setEstatus(String estatus) {
        this.estatus = estatus;
    }

    public String getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(String codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    public String getRestriccion() {
        return restriccion;
    }

    public void setRestriccion(String restriction) {
        this.restriccion = restriction;
    }

    public byte[] getFoto() {
        return foto;
    }

    public void setFoto(byte[] foto) {
        this.foto = foto;
    }

    public double getPrecioUnitorio() {
        return precioUnitorio;
    }

    public void setPrecioUnitorio(double precioUnitorio) {
        this.precioUnitorio = precioUnitorio;
    }

    public LocalDate getCaducidad() {
        return caducidad;
    }

    public void setCaducidad(LocalDate caducidad) {
        this.caducidad = caducidad;
    }

    public CategoriaDTO getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaDTO categoria) {
        this.categoria = categoria;
    }

    @Override
    public String toString() {
        return "ProductoDTO{" +
                "idProducto=" + idProducto +
                ", nombreProducto='" + nombreProducto + '\'' +
                ", estatus='" + estatus + '\'' +
                ", codigoProducto='" + codigoProducto + '\'' +
                ", restriccion='" + restriccion + '\'' +
                ", tieneFoto=" + (foto != null ? "Sí (" + foto.length + " bytes)" : "No") +
                ", precioUnitorio=" + precioUnitorio +
                ", caducidad=" + caducidad +
                ", categoria=" + (categoria != null ? categoria.getNombre() : "N/A") +
                '}';
    }
}
