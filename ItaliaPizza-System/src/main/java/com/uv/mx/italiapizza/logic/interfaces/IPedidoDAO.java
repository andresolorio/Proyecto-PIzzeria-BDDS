/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.interfaces;

import com.uv.mx.italiapizza.logic.datatransferobject.BitacoraEstatusDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author andre
 */
public interface IPedidoDAO {
    boolean registrarPedido(PedidoDTO pedido) throws SQLException;
    
    boolean modificarEstatusPedido(int idPedido, String nuevoEstatus, int idEmpleado) throws SQLException;
    
    List<BitacoraEstatusDTO> obtenerBitacoraPedido(int idPedido) throws SQLException;
    
    List<PedidoDTO> buscarPedidos(String criterioBusqueda, String filtro) throws SQLException;
}
