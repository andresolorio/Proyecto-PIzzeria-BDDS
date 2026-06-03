package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.BitacoraEstatusDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.time.LocalDate;
import java.util.List;

public interface IPedidoDAO {

    boolean registrarPedido(PedidoDTO pedido) throws ExcepcionSistemaBaseDatos;

    boolean modificarEstatusPedido(
            int idPedido,
            String nuevoEstatus,
            int idEmpleado
    ) throws ExcepcionSistemaBaseDatos;

    boolean editarProductosPedido(PedidoDTO pedido) throws ExcepcionSistemaBaseDatos;

    List<BitacoraEstatusDTO> obtenerBitacoraPedido(int idPedido) throws ExcepcionSistemaBaseDatos;

    List<PedidoDTO> buscarPedidos(
            String criterioBusqueda,
            String estatus,
            LocalDate fecha,
            int idCliente
    ) throws ExcepcionSistemaBaseDatos;
}