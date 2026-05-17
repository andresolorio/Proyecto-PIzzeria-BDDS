/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.datatransferobject;

/**
 *
 * @author andre
 */
public class DetallePedidoDTO {
    private int idDetalle;
    private int idPedido;
    private int cantidadPedido;
    private double precioSubTotal;
    private ProductoDTO producto;
    
    public DetallePedidoDTO(){
    }

    public DetallePedidoDTO(int idDetalle, int idPedido, int cantidadPedido, double precioSubTotal) {
        this.idDetalle = idDetalle;
        this.idPedido = idPedido;
        this.cantidadPedido = cantidadPedido;
        this.precioSubTotal = precioSubTotal;
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public int getCantidadPedido() {
        return cantidadPedido;
    }

    public void setCantidadPedido(int cantidadPedido) {
        this.cantidadPedido = cantidadPedido;
    }

    public double getPrecioSubTotal() {
        return precioSubTotal;
    }

    public void setPrecioSubTotal(double precioSubTotal) {
        this.precioSubTotal = precioSubTotal;
    }

    public ProductoDTO getProducto() {
        return producto;
    }

    public void setProducto(ProductoDTO producto) {
        this.producto = producto;
    }
    
    @Override
    public String toString() {
        return "DetallePedidoDTO{" +
                "idDetalle=" + idDetalle +
                ", idPedido=" + idPedido +
                ", cantidadPedido=" + cantidadPedido +
                ", precioSubTotal=" + precioSubTotal +
                ", producto=" + (producto != null ? producto.getNombreProducto() : "N/A") +
                '}';
    }
}
