/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 
 * @author andre
 */
public final class EncriptarContraseña {

    private static final Logger LOGGER = Logger.getLogger(EncriptarContraseña.class.getName());

    private EncriptarContraseña() {
    }


    public static String hashearContraseña(String contrasenaTextoPlano) {
        String contrasenaHasheadaResultado = "";

        try {
            MessageDigest digestoMensaje = MessageDigest.getInstance("SHA-256");
            byte[] bytesDelHash = digestoMensaje.digest(contrasenaTextoPlano.getBytes(StandardCharsets.UTF_8));
            
            StringBuilder constructorHexadecimal = new StringBuilder();
            for (byte byteIndividual : bytesDelHash) {
                String hexadecimal = Integer.toHexString(0xff & byteIndividual);
                if (hexadecimal.length() == 1) {
                    constructorHexadecimal.append('0');
                }
                constructorHexadecimal.append(hexadecimal);
            }
            
            contrasenaHasheadaResultado = constructorHexadecimal.toString();

        } catch (NoSuchAlgorithmException excepcionAlgoritmo) {
            LOGGER.log(Level.SEVERE, "Error crítico: El algoritmo de cifrado SHA-256 no está disponible en el entorno", excepcionAlgoritmo);
        }
        return contrasenaHasheadaResultado;
    }
}
