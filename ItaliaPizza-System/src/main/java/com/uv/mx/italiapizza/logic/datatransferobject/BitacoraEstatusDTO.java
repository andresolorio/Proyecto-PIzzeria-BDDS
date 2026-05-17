/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.datatransferobject;

import java.time.LocalDateTime;

/**
 *
 * @author andre
 */
public class BitacoraEstatusDTO {
    private int idBitacoraEstatus;
    private int idPedido;
    private LocalDateTime fechaAsignacion;
    private String historialEstatus;
    private EmpleadoDTO empleado;
    
    public BitacoraEstatusDTO(){
    }

    public BitacoraEstatusDTO(int idBitacoraEstatus, int idPedido, LocalDateTime fechaAsignacion, String historialEstatus) {
        this.idBitacoraEstatus = idBitacoraEstatus;
        this.idPedido = idPedido;
        this.fechaAsignacion = fechaAsignacion;
        this.historialEstatus = historialEstatus;
    }

    public int getIdBitacoraEstatus() {
        return idBitacoraEstatus;
    }

    public void setIdBitacoraEstatus(int idBitacoraEstatus) {
        this.idBitacoraEstatus = idBitacoraEstatus;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public String getHistorialEstatus() {
        return historialEstatus;
    }

    public void setHistorialEstatus(String historialEstatus) {
        this.historialEstatus = historialEstatus;
    }

    public EmpleadoDTO getEmpleado() {
        return empleado;
    }

    public void setEmpleado(EmpleadoDTO empleado) {
        this.empleado = empleado;
    }
    
    @Override
    public String toString() {
        return "BitacoraEstatusDTO{" +
                "idBitacoraEstatus=" + idBitacoraEstatus +
                ", idPedido=" + idPedido +
                ", fechaAsignacion=" + fechaAsignacion +
                ", historialEstatus='" + historialEstatus + '\'' +
                ", empleado=" + (empleado != null ? empleado.getNombreUsuario() : "N/A") +
                '}';
    }
}
