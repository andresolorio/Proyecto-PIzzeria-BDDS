/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.BitacoraEstatusDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.DetallePedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;
import com.uv.mx.italiapizza.logic.interfaces.IPedidoDAO;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 *
 * @author andre
 */


public class PedidoDAO implements IPedidoDAO {

    private static final Logger LOGGER = Logger.getLogger(PedidoDAO.class.getName());
    private final DatabaseConnection conexionBD;

    public PedidoDAO() {
        this.conexionBD = new DatabaseConnection();
    }

    @Override
    public boolean registrarPedido(PedidoDTO pedido) throws SQLException {
        String consultaProcedimiento = "{CALL spr_registrar_pedido_completo(?, ?, ?, ?, ?, ?)}";
        String consultaDetalleExtra = "INSERT INTO DetallePedido (idPedido, idProducto, "
                + "cantidadPedido, precioSubTotal) VALUES (?, ?, ?, ?)";
        boolean registroExitoso = false;

        try (Connection conexion = conexionBD.getConnection()) {
            conexion.setAutoCommit(false);

            if (!pedido.getDetalles().isEmpty()) {
                DetallePedidoDTO primerDetalle = pedido.getDetalles().get(0);
                
                try (CallableStatement sentenciaProcedimiento = conexion.prepareCall(consultaProcedimiento)) {
                    sentenciaProcedimiento.setInt(1, pedido.getIdPedido());
                    sentenciaProcedimiento.setInt(2, pedido.getCliente().getIdUsuario());
                    sentenciaProcedimiento.setInt(3, primerDetalle.getProducto().getIdProducto());
                    sentenciaProcedimiento.setInt(4, primerDetalle.getCantidadPedido());
                    sentenciaProcedimiento.setDouble(5, primerDetalle.getPrecioSubTotal());
                    sentenciaProcedimiento.setString(6, pedido.getEstatusPedido());
                    
                    sentenciaProcedimiento.execute();
                }

                if (pedido.getDetalles().size() > 1) {
                    try (PreparedStatement sentenciaDetalle = conexion.prepareStatement(consultaDetalleExtra)) {
                        for (int i = 1; i < pedido.getDetalles().size(); i++) {
                            DetallePedidoDTO detalle = pedido.getDetalles().get(i);
                            sentenciaDetalle.setInt(1, pedido.getIdPedido());
                            sentenciaDetalle.setInt(2, detalle.getProducto().getIdProducto());
                            sentenciaDetalle.setInt(3, detalle.getCantidadPedido());
                            sentenciaDetalle.setDouble(4, detalle.getPrecioSubTotal());
                            sentenciaDetalle.addBatch();
                        }
                        sentenciaDetalle.executeBatch();
                    }
                }
                
                conexion.commit();
                registroExitoso = true;
            }
        } catch (SQLException excepcion) {
            LOGGER.severe("Error transaccional al registrar el pedido completo: " + excepcion.getMessage());
            throw excepcion;
        }

        return registroExitoso;
    }

    @Override
    public boolean modificarEstatusPedido(int idPedido, String nuevoEstatus, int idEmpleado) throws SQLException {
        String consulta = "{CALL spr_actualizar_estatus_con_bitacora(?, ?, ?)}";
        boolean modificacionExitosa = false;

        try (Connection conexion = conexionBD.getConnection();
             CallableStatement sentencia = conexion.prepareCall(consulta)) {

            sentencia.setInt(1, idPedido);
            sentencia.setInt(2, idEmpleado);
            sentencia.setString(3, nuevoEstatus);

            sentencia.execute();
            modificacionExitosa = true; // Si no lanzó excepción capturada por el SIGNAL de la BD, fue exitoso
            
        } catch (SQLException excepcion) {
            LOGGER.severe("Error al modificar el estatus del pedido " + idPedido + ": " + excepcion.getMessage());
            throw excepcion;
        }

        return modificacionExitosa;
    }

    @Override
    public List<BitacoraEstatusDTO> obtenerBitacoraPedido(int idPedido) throws SQLException {
        String consulta = "SELECT id_bitacora, id_pedido, fecha_asignacion, estatus_asignado, id_empleado, nombre_usuario_empleado, nombre_empleado FROM vw_linea_tiempo_estatus_pedido WHERE id_pedido = ?";
        List<BitacoraEstatusDTO> listaBitacora = new ArrayList<>();

        try (Connection conexion = conexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setInt(1, idPedido);

            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    BitacoraEstatusDTO bitacora = new BitacoraEstatusDTO();
                    bitacora.setIdBitacoraEstatus(resultado.getInt("id_bitacora"));
                    bitacora.setIdPedido(resultado.getInt("id_pedido"));
                    bitacora.setFechaAsignacion(resultado.getTimestamp("fecha_asignacion").toLocalDateTime());
                    bitacora.setHistorialEstatus(resultado.getString("estatus_asignado"));
                    
                    EmpleadoDTO empleado = new EmpleadoDTO();
                    empleado.setIdUsuario(resultado.getInt("id_empleado"));
                    empleado.setNombreUsuario(resultado.getString("nombre_usuario_empleado"));
                    bitacora.setEmpleado(empleado);
                    
                    listaBitacora.add(bitacora);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.severe("Error al consultar la vista de bitácora para el pedido " + idPedido + ": " + excepcion.getMessage());
            throw excepcion;
        }

        return listaBitacora;
    }

    @Override
    public List<PedidoDTO> buscarPedidos(String criterioBusqueda, String filtro) throws SQLException {
        String consulta = "SELECT id_pedido, fecha_pedido, estatus_pedido, cantidad, subtotal, "
                + "id_producto, nombre_producto, precio_unitario, id_cliente, nombre_cliente, "
                + "telefono_cliente FROM vw_resumen_detalles_pedido "
                + "WHERE estatus_pedido LIKE ? AND (nombre_cliente LIKE ? OR id_pedido LIKE ?)";
        List<PedidoDTO> listaPedidos = new ArrayList<>();

        try (Connection conexion = conexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(consulta)) {

            sentencia.setString(1, "%" + filtro + "%");
            sentencia.setString(2, "%" + criterioBusqueda + "%");
            sentencia.setString(3, "%" + criterioBusqueda + "%");

            try (ResultSet resultado = sentencia.executeQuery()) {
                PedidoDTO pedidoActual = null;

                while (resultado.next()) {
                    int idPedidoFila = resultado.getInt("id_pedido");

                    if (pedidoActual == null || pedidoActual.getIdPedido() != idPedidoFila) {
                        pedidoActual = new PedidoDTO();
                        pedidoActual.setIdPedido(idPedidoFila);
                        pedidoActual.setFechaPedido(resultado.getTimestamp("fecha_pedido").toLocalDateTime());
                        pedidoActual.setEstatusPedido(resultado.getString("estatus_pedido"));
                        
                        ClienteDTO cliente = new ClienteDTO();
                        cliente.setIdUsuario(resultado.getInt("id_cliente"));
                        pedidoActual.setCliente(cliente);
                        
                        listaPedidos.add(pedidoActual);
                    }

                    DetallePedidoDTO detalle = new DetallePedidoDTO();
                    detalle.setCantidadPedido(resultado.getInt("cantidad"));
                    detalle.setPrecioSubTotal(resultado.getDouble("subtotal"));
                    
                    pedidoActual.agregarDetalle(detalle);
                }
            }
        } catch (SQLException excepcion) {
            LOGGER.severe("Error al realizar la búsqueda avanzada de pedidos: " + excepcion.getMessage());
            throw excepcion;
        }

        return listaPedidos;
    }
}
