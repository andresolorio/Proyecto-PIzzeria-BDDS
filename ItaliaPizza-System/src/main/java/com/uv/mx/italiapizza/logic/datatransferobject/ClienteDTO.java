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
public class ClienteDTO extends UsuarioDTO {
    private String emailCliente; 
    private LocalDate fechaRegistro;
    
    public ClienteDTO() {
        super();
    }
    
    public ClienteDTO(int idUsuario, String nombre, String apellidoPaterno, String apellidoMaterno, 
                      String telefono, String email, String calleNumero, String codigoPostal, 
                      String city, String tipoUsuario, boolean estatus, LocalDate fechaRegistro) {
        super(idUsuario, nombre, apellidoPaterno, apellidoMaterno, telefono, email, 
              calleNumero, codigoPostal, city, tipoUsuario, estatus);
        this.emailCliente = email;
        this.fechaRegistro = fechaRegistro;
    }

    public String getEmailCliente() {
        return emailCliente;
    }

    public void setEmailCliente(String emailCliente) {
        this.emailCliente = emailCliente;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }
    
    @Override
    public String toString() {
        return "ClienteDTO{" +
                "datosUsuario=" + super.toString() +
                ", emailCliente='" + emailCliente + '\'' +
                ", fechaRegistro=" + fechaRegistro +
                '}';
    }
}
