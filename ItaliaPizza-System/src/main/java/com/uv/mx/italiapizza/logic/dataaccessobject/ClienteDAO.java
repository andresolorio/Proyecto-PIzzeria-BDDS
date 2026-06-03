/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IClienteDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author andre
 */
public class ClienteDAO implements IClienteDAO {
    private static final Logger LOGGER = Logger.getLogger(ClienteDAO.class.getName());

    @Override
    public boolean registrarCliente(ClienteDTO cliente, Connection conexionTransaccional) throws ExcepcionSistemaBaseDatos {
        String insertarClienteSql = "INSERT INTO Cliente (idUsuario, fechaRegistro, email) VALUES (?, CURDATE(), ?)";
        boolean insercionExitosa = false;

        if (conexionTransaccional == null) {
            throw new ExcepcionSistemaBaseDatos("Error técnico: No existe un contexto transaccional válido para registrar al cliente.");
        }

        try (PreparedStatement sentenciaCliente = conexionTransaccional.prepareStatement(insertarClienteSql)) {

            sentenciaCliente.setInt(1, cliente.getIdUsuario());
            sentenciaCliente.setString(2, cliente.getEmailCliente());
            insercionExitosa = sentenciaCliente.executeUpdate() > 0;

        } catch (SQLException excepcionSql) {
            LOGGER.log(Level.SEVERE, "Fallo técnico al ejecutar inserción en la subtabla Cliente", excepcionSql);            
            throw new ExcepcionSistemaBaseDatos("No se pudo completar el registro del cliente. Verifique la conexión de red.", excepcionSql);
        }

        return insercionExitosa;
    }
}