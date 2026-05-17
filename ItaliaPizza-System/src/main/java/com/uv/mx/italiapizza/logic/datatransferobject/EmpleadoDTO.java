/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.datatransferobject;

/**
 *
 * @author andre
 */
public class EmpleadoDTO extends UsuarioDTO {
    private String emailEmpleado;
    private String nombreUsuario;
    private String contrasena;
    private boolean esAdministrador;
    
    public EmpleadoDTO() {
        super();
    }
    
    public EmpleadoDTO(int idUsuario, String nombre, String apellidoPaterno, String apellidoMaterno, 
                       String telefono, String email, String calleNumero, String codigoPostal, 
                       String ciudad, String tipoUsuario, boolean estatus, String nombreUsuario, 
                       String contrasena, boolean esAdministrador) {
        super(idUsuario, nombre, apellidoPaterno, apellidoMaterno, telefono, email, 
              calleNumero, codigoPostal, ciudad, tipoUsuario, estatus);
        this.emailEmpleado = email;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.esAdministrador = esAdministrador;
    }

    public String getEmailEmpleado() {
        return emailEmpleado;
    }

    public void setEmailEmpleado(String emailEmpleado) {
        this.emailEmpleado = emailEmpleado;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public boolean isEsAdministrador() {
        return esAdministrador;
    }

    public void setEsAdministrador(boolean esAdministrador) {
        this.esAdministrador = esAdministrador;
    }
    
    @Override
    public String toString() {
        return "EmpleadoDTO{" +
                "datosUsuario=" + super.toString() +
                ", emailEmpleado='" + emailEmpleado + '\'' +
                ", nombreUsuario='" + nombreUsuario + '\'' +
                ", esAdministrador=" + esAdministrador +
                '}';
    }
}
