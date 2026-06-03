/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.controllers;

/**
 *
 * @author akyer
 */
import com.uv.mx.italiapizza.logic.dataaccessobject.ProductoInventarioDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoInventarioDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class InventarioServicio {

    private static final Logger LOGGER =
            Logger.getLogger(InventarioServicio.class.getName());

    public static final String RESULTADO_CORRECTO = "CORRECTO";
    public static final String RESULTADO_FALTANTE = "FALTANTE";
    public static final String RESULTADO_SOBRANTE = "SOBRANTE";
    public static final String RESULTADO_ERROR = "ERROR";

    private final ProductoInventarioDAO productoInventarioDAO;

    public InventarioServicio() {
        this.productoInventarioDAO = new ProductoInventarioDAO();
    }

    public List<ProductoInventarioDTO> obtenerProductosParaValidar()
            throws ExcepcionSistemaBaseDatos {

        LOGGER.info("Cargando productos disponibles para validación de inventario.");

        List<ProductoInventarioDTO> productos =
                productoInventarioDAO.obtenerProductosDisponibles();

        if (productos == null) {
            return new ArrayList<>();
        }

        return productos;
    }

    public String validarProducto(int idProducto, int cantidadFisica)
            throws ExcepcionSistemaBaseDatos {

        validarIdProducto(idProducto);
        validarCantidadFisica(cantidadFisica);

        return productoInventarioDAO.validarDiferenciaInventario(
                idProducto,
                cantidadFisica
        );
    }

    public List<ProductoInventarioDTO> procesarValidacionCompleta(
            List<ProductoInventarioDTO> capturas)
            throws ExcepcionSistemaBaseDatos {

        if (capturas == null || capturas.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe capturar al menos un producto para validar."
            );
        }

        List<ProductoInventarioDTO> resultados = new ArrayList<>();

        for (ProductoInventarioDTO captura : capturas) {
            validarCaptura(captura);

            try {
                ProductoInventarioDTO resultado = procesarCaptura(captura);
                resultados.add(resultado);

            } catch (ExcepcionSistemaBaseDatos excepcion) {
                LOGGER.log(Level.WARNING,
                        "No se pudo validar el producto ID "
                        + captura.getIdProducto(),
                        excepcion);

                captura.setDiferencia(Integer.MIN_VALUE);
                captura.setClasificacion(RESULTADO_ERROR);
                resultados.add(captura);
            }
        }

        registrarResumen(resultados);
        return resultados;
    }

    public ProductoInventarioDTO obtenerValidacionPorId(int idValidacionInventario)
            throws ExcepcionSistemaBaseDatos {

        if (idValidacionInventario <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la validación debe ser positivo."
            );
        }

        return productoInventarioDAO.obtenerValidacionPorId(idValidacionInventario);
    }

    private ProductoInventarioDTO procesarCaptura(ProductoInventarioDTO captura)
            throws ExcepcionSistemaBaseDatos {

        String clasificacion =
                productoInventarioDAO.validarDiferenciaInventario(
                        captura.getIdProducto(),
                        captura.getCantidadFisica()
                );

        int diferencia =
                captura.getCantidadFisica() - captura.getCantidadSistema();

        captura.setDiferencia(diferencia);
        captura.setClasificacion(clasificacion);

        productoInventarioDAO.registrarValidacion(captura);

        return captura;
    }

    private void validarCaptura(ProductoInventarioDTO captura) {
        if (captura == null) {
            throw new IllegalArgumentException("La captura no puede ser nula.");
        }

        validarIdProducto(captura.getIdProducto());
        validarCantidadFisica(captura.getCantidadFisica());

        if (captura.getCantidadSistema() < 0) {
            throw new IllegalArgumentException(
                    "La cantidad registrada en sistema no puede ser negativa."
            );
        }
    }

    private void validarIdProducto(int idProducto) {
        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto debe ser positivo."
            );
        }
    }

    private void validarCantidadFisica(int cantidadFisica) {
        if (cantidadFisica < 0) {
            throw new IllegalArgumentException(
                    "La cantidad física no puede ser negativa."
            );
        }
    }

    private void registrarResumen(List<ProductoInventarioDTO> resultados) {
        long correctos = resultados.stream()
                .filter(r -> RESULTADO_CORRECTO.equals(r.getClasificacion()))
                .count();

        long faltantes = resultados.stream()
                .filter(r -> RESULTADO_FALTANTE.equals(r.getClasificacion()))
                .count();

        long sobrantes = resultados.stream()
                .filter(r -> RESULTADO_SOBRANTE.equals(r.getClasificacion()))
                .count();

        long errores = resultados.stream()
                .filter(r -> RESULTADO_ERROR.equals(r.getClasificacion()))
                .count();

        LOGGER.log(Level.INFO,
                "Validación completada. Correctos: {0}, Faltantes: {1}, Sobrantes: {2}, Errores: {3}",
                new Object[]{correctos, faltantes, sobrantes, errores});
    }
}
