/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.utils;

import java.util.List;

import com.uv.mx.italiapizza.logic.datatransferobject.DetallePedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;

/**
 *
 * @author m1ch3
 */

public final class PedidoValidator {

    private PedidoValidator() {
    }

    public static void validarPedido(
            PedidoDTO pedido
    ) {
        validarPedidoNoNulo(pedido);
        validarIdPedido(pedido.getIdPedido());
        validarCliente(pedido);
        validarEstatusPedido(pedido.getEstatusPedido());
        validarDetallesPedido(pedido.getDetalles());
    }

    public static void validarPedidoParaRegistro(
            PedidoDTO pedido
    ) {
        validarPedidoNoNulo(pedido);
        validarCliente(pedido);
        validarEstatusPedido(pedido.getEstatusPedido());
        validarDetallesPedido(pedido.getDetalles());
    }

    public static void validarPedidoParaEdicion(
            PedidoDTO pedido
    ) {
        validarPedidoNoNulo(pedido);
        validarIdPedido(pedido.getIdPedido());
        validarCliente(pedido);
        validarDetallesPedido(pedido.getDetalles());
    }

    public static void validarIdPedido(
            int idPedido
    ) {
        if (idPedido <= 0) {
            throw new IllegalArgumentException(
                    "El id del pedido debe ser positivo."
            );
        }
    }

    public static void validarIdEmpleado(
            int idEmpleado
    ) {
        if (idEmpleado <= 0) {
            throw new IllegalArgumentException(
                    "El id del empleado debe ser positivo."
            );
        }
    }

    public static void validarEstatusPedido(
            String estatusPedido
    ) {
        validarTextoObligatorio(
                estatusPedido,
                "El estatus del pedido es obligatorio."
        );

        if (!ConstantesSistema.PEDIDO_EN_PROCESO.equalsIgnoreCase(estatusPedido)
                && !ConstantesSistema.PEDIDO_ENTREGADO.equalsIgnoreCase(estatusPedido)
                && !ConstantesSistema.PEDIDO_CANCELADO.equalsIgnoreCase(estatusPedido)) {
            throw new IllegalArgumentException(
                    "El estatus del pedido debe ser en proceso, entregado o cancelado."
            );
        }
    }

    public static void validarCambioEstatus(
            int idPedido,
            String nuevoEstatus,
            int idEmpleado
    ) {
        validarIdPedido(idPedido);
        validarEstatusPedido(nuevoEstatus);
        validarIdEmpleado(idEmpleado);
    }

    public static void validarBusquedaPedidos(
            String criterioBusqueda,
            String estatusPedido,
            int idCliente
    ) {
        validarLongitudBusqueda(criterioBusqueda);

        if (estatusPedido != null && !estatusPedido.trim().isEmpty()) {
            validarEstatusPedido(estatusPedido);
        }

        if (idCliente < 0) {
            throw new IllegalArgumentException(
                    "El id del cliente no puede ser negativo."
            );
        }
    }

    private static void validarPedidoNoNulo(
            PedidoDTO pedido
    ) {
        if (pedido == null) {
            throw new IllegalArgumentException(
                    "El pedido no puede ser nulo."
            );
        }
    }

    private static void validarCliente(
            PedidoDTO pedido
    ) {
        if (pedido.getCliente() == null
                || pedido.getCliente().getIdUsuario() <= 0) {
            throw new IllegalArgumentException(
                    "El cliente del pedido es obligatorio."
            );
        }
    }

    private static void validarDetallesPedido(
            List<DetallePedidoDTO> detalles
    ) {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe tener al menos un producto."
            );
        }

        for (DetallePedidoDTO detalle : detalles) {
            validarDetallePedido(detalle);
        }
    }

    private static void validarDetallePedido(
            DetallePedidoDTO detalle
    ) {
        if (detalle == null) {
            throw new IllegalArgumentException(
                    "El detalle del pedido no puede ser nulo."
            );
        }

        if (detalle.getProducto() == null
                || detalle.getProducto().getIdProducto() <= 0) {
            throw new IllegalArgumentException(
                    "El producto del detalle es obligatorio."
            );
        }

        if (detalle.getCantidadPedido() <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad del producto debe ser mayor a cero."
            );
        }

        if (detalle.getPrecioSubTotal() <= 0) {
            throw new IllegalArgumentException(
                    "El subtotal del producto debe ser mayor a cero."
            );
        }
    }

    private static void validarLongitudBusqueda(
            String criterioBusqueda
    ) {
        if (criterioBusqueda != null && criterioBusqueda.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "El criterio de búsqueda no puede exceder 100 caracteres."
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
}