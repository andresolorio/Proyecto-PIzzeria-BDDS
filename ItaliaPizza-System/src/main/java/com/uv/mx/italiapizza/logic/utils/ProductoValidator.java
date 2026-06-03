/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.utils;

import com.uv.mx.italiapizza.logic.datatransferobject.CategoriaDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;

/**
 *
 * @author m1ch3
 */

public final class ProductoValidator {

    private static final int LONGITUD_MAXIMA_NOMBRE_PRODUCTO = 50;
    private static final int LONGITUD_MAXIMA_CODIGO_PRODUCTO = 45;
    private static final int LONGITUD_MAXIMA_RESTRICCION = 200;

    private ProductoValidator() {
    }

    public static void validarProducto(
            ProductoDTO producto
    ) {
        validarProductoNoNulo(producto);
        validarIdProducto(producto.getIdProducto());
        validarNombreProducto(producto.getNombreProducto());
        validarCodigoProducto(producto.getCodigoProducto());
        validarEstatus(producto.getEstatus());
        validarRestriccion(producto.getRestriccion());
        validarFoto(producto.getFoto());
        validarPrecio(producto.getPrecioUnitorio());
        validarCaducidad(producto);
        validarCategoria(producto.getCategoria());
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

    public static void validarCodigoProducto(
            String codigoProducto
    ) {
        validarTextoObligatorio(
                codigoProducto,
                "El código del producto es obligatorio."
        );
        validarLongitudMaxima(
                codigoProducto,
                LONGITUD_MAXIMA_CODIGO_PRODUCTO,
                "El código del producto no puede exceder 45 caracteres."
        );
    }

    public static void validarNombreProducto(
            String nombreProducto
    ) {
        validarTextoObligatorio(
                nombreProducto,
                "El nombre del producto es obligatorio."
        );
        validarLongitudMaxima(
                nombreProducto,
                LONGITUD_MAXIMA_NOMBRE_PRODUCTO,
                "El nombre del producto no puede exceder 50 caracteres."
        );
    }

    private static void validarProductoNoNulo(
            ProductoDTO producto
    ) {
        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo."
            );
        }
    }

    private static void validarTextoObligatorio(
            String texto,
            String mensaje
    ) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private static void validarLongitudMaxima(
            String texto,
            int longitudMaxima,
            String mensaje
    ) {
        if (texto != null && texto.trim().length() > longitudMaxima) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private static void validarEstatus(
            String estatus
    ) {
        validarTextoObligatorio(
                estatus,
                "El estatus del producto es obligatorio."
        );

        if (!ConstantesSistema.ESTATUS_ACTIVO.equals(estatus)
                && !ConstantesSistema.ESTATUS_INACTIVE.equals(estatus)) {
            throw new IllegalArgumentException(
                    "El estatus del producto debe ser Activo o Inactivo."
            );
        }
    }

    private static void validarRestriccion(
            String restriccion
    ) {
        validarLongitudMaxima(
                restriccion,
                LONGITUD_MAXIMA_RESTRICCION,
                "La restricción no puede exceder 200 caracteres."
        );
    }

    private static void validarFoto(
            byte[] foto
    ) {
        if (foto == null || foto.length == 0) {
            throw new IllegalArgumentException(
                    "La foto del producto es obligatoria."
            );
        }
    }

    private static void validarPrecio(
            double precioUnitorio
    ) {
        if (precioUnitorio <= 0) {
            throw new IllegalArgumentException(
                    "El precio del producto debe ser mayor a cero."
            );
        }
    }

    private static void validarCaducidad(
            ProductoDTO producto
    ) {
        if (producto.getCaducidad() == null) {
            throw new IllegalArgumentException(
                    "La fecha de caducidad es obligatoria."
            );
        }
    }

    private static void validarCategoria(
            CategoriaDTO categoria
    ) {
        if (categoria == null || categoria.getIdCategoria() <= 0) {
            throw new IllegalArgumentException(
                    "La categoría del producto es obligatoria."
            );
        }
    }
}