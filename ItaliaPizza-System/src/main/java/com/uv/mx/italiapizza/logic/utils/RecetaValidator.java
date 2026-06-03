/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.utils;

import com.uv.mx.italiapizza.logic.datatransferobject.RecetaDTO;
/**
 *
 * @author m1ch3
 */
public final class RecetaValidator {

    private RecetaValidator() {
    }

    public static void validarReceta(RecetaDTO receta) {
        if (receta == null) {
            throw new IllegalArgumentException(
                    "La receta no puede ser nula."
            );
        }

        validarIdsReceta(
                receta.getIdProductoPadre(),
                receta.getIdProductoInsumo()
        );
        validarCantidad(receta.getCantidad());
    }

    public static void validarIdsReceta(
            int idProductoPadre,
            int idProductoInsumo
    ) {
        validarIdProducto(idProductoPadre, "idProductoPadre");
        validarIdProducto(idProductoInsumo, "idProductoInsumo");

        if (idProductoPadre == idProductoInsumo) {
            throw new IllegalArgumentException(
                    "El producto padre y el insumo deben ser diferentes."
            );
        }
    }

    public static void validarIdProducto(
            int idProducto,
            String nombreCampo
    ) {
        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    nombreCampo + " debe ser positivo."
            );
        }
    }

    public static void validarCantidad(float cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser positiva."
            );
        }
    }
}