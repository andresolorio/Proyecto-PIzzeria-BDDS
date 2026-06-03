/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.utils;

import com.uv.mx.italiapizza.logic.datatransferobject.ProductoInventarioDTO;
/**
 *
 * @author m1ch3
 */
public final class ProductoInventarioValidator {

    private ProductoInventarioValidator() {
    }

    public static void validarProductoInventario(ProductoInventarioDTO productoInventario) {
        if (productoInventario == null) {
            throw new IllegalArgumentException(
                    "El producto de inventario no puede ser nulo."
            );
        }

        validarIdValidacionInventario(
                productoInventario.getIdValidacionInventario()
        );
        validarIdProducto(productoInventario.getIdProducto());
        validarCantidadNoNegativa(
                productoInventario.getCantidadSistema(),
                "cantidadSistema"
        );
        validarCantidadNoNegativa(
                productoInventario.getCantidadFisica(),
                "cantidadFisica"
        );
    }

    public static void validarIdValidacionInventario(
            int idValidacionInventario
    ) {
        if (idValidacionInventario <= 0) {
            throw new IllegalArgumentException(
                    "El id de validación de inventario debe ser positivo."
            );
        }
    }

    public static void validarIdProducto(
            int idProducto
    ) {
        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El id del producto debe ser positivo."
            );
        }
    }

    public static void validarCantidadFisica(
            int cantidadFisica
    ) {
        validarCantidadNoNegativa(cantidadFisica, "cantidadFisica");
    }

    private static void validarCantidadNoNegativa(
            int cantidad,
            String nombreCampo
    ) {
        if (cantidad < 0) {
            throw new IllegalArgumentException(
                    nombreCampo + " no puede ser negativo."
            );
        }
    }
}