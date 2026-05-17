/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.datatransferobject;

/**
 *
 * @author andre
 */
public class UsuarioDTO {
    private int idUsuario;
    private String nombre;
    private String apellidoPaterno;
    private String apellidoMaterno;
    private String telefono;
    private String email;
    private String direccion;
    private String codigoPostal;
    private String ciudad;
    private String tipoUsuario;
    private boolean estatus;
    
    public UsuarioDTO(){
    }

    public UsuarioDTO(int idUsuario, String nombre, String apellidoPaterno, 
            String apellidoMaterno, String telefono, String email, String calleNumero, 
            String codigoPostal, String ciudad, String tipoUsuario, boolean estatus) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.telefono = telefono;
        this.email = email;
        this.direccion = calleNumero;
        this.codigoPostal = codigoPostal;
        this.ciudad = ciudad;
        this.tipoUsuario = tipoUsuario;
        this.estatus = estatus;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String calleNumero) {
        this.direccion = calleNumero;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public boolean isEstatus() {
        return estatus;
    }

    public void setEstatus(boolean estatus) {
        this.estatus = estatus;
    }

    @Override
    public String toString() {
        return "UsuarioDTO{" + "idUsuario=" + idUsuario + ", nombre=" + nombre +
                ", apellidoPaterno=" + apellidoPaterno + ", apellidoMaterno=" + 
                apellidoMaterno + ", telefono=" + telefono + ", email=" + email +
                ", direccion=" + direccion + ", codigoPostal=" + codigoPostal +
                ", ciudad=" + ciudad + ", tipoUsuario=" + tipoUsuario + ", estatus=" +
                estatus + '}';
    }
    
    
}
