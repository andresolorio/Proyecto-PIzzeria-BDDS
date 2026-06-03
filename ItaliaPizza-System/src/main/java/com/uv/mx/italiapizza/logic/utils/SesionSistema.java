/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.utils;

import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 
 * @author andre
 */
public class SesionSistema {
    private static SesionSistema instancia;
    private EmpleadoDTO empleadoAutenticado;
    private LocalDateTime horaInicioSesion;

    private SesionSistema() {
    }

    public static synchronized SesionSistema getInstancia() {
        if (instancia == null) {
            instancia = new SesionSistema();
        }
        return instancia;
    }

    public void iniciarSesion(EmpleadoDTO empleado) {
        this.empleadoAutenticado = empleado;
        this.horaInicioSesion = LocalDateTime.now();
    }

    public void cerrarSesion() {
        this.empleadoAutenticado = null;
        this.horaInicioSesion = null;
    }

    public EmpleadoDTO getEmpleadoAutenticado() {
        return empleadoAutenticado;
    }

    public LocalDateTime getHoraInicioSesion() {
        return horaInicioSesion;
    }

    public String getHoraInicioSesionFormateada() {
        if (horaInicioSesion == null) return "";
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM/yyyy");
        return horaInicioSesion.format(formateador);
    }
}