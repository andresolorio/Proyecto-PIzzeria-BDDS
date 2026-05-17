/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.datatransferobject;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author andre
 */
public class PedidoDTO {
    private int idPedido;
    private LocalDateTime fechaPedido;
    private double totalPagar;
    private String estatusPedido;
    private ClienteDTO cliente; 
    private List<DetallePedidoDTO> detalles;
    
    public PedidoDTO() {
        this.detalles = new ArrayList<>();
    }

    public PedidoDTO(int idPedido, LocalDateTime fechaPedido, double totalPagar, String estatusPedido, ClienteDTO cliente, List<DetallePedidoDTO> detalles) {
        this.idPedido = idPedido;
        this.fechaPedido = fechaPedido;
        this.totalPagar = totalPagar;
        this.estatusPedido = estatusPedido;
        this.cliente = cliente;
        this.detalles = detalles;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public LocalDateTime getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDateTime fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public double getTotalPagar() {
        return totalPagar;
    }

    public void setTotalPagar(double totalPagar) {
        this.totalPagar = totalPagar;
    }

    public String getEstatusPedido() {
        return estatusPedido;
    }

    public void setEstatusPedido(String estatusPedido) {
        this.estatusPedido = estatusPedido;
    }

    public ClienteDTO getCliente() {
        return cliente;
    }

    public void setCliente(ClienteDTO cliente) {
        this.cliente = cliente;
    }

    public List<DetallePedidoDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetallePedidoDTO> detalles) {
        this.detalles = detalles;
    }
    
    public void agregarDetalle(DetallePedidoDTO detalle) {
        if (detalle != null) {
            this.detalles.add(detalle);
        }
    }

    @Override
    public String toString() {
        return "PedidoDTO{" +
                "idPedido=" + idPedido +
                ", fechaPedido=" + fechaPedido +
                ", totalPagar=" + totalPagar +
                ", estatusPedido='" + estatusPedido + '\'' +
                ", cliente=" + (cliente != null ? cliente.getNombre() : "N/A") +
                ", cantidadItems=" + detalles.size() +
                '}';
    }
}
