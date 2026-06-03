package com.uv.mx.italiapizza.logic.dataaccessobject;

import com.uv.mx.italiapizza.dataaccess.DatabaseConnection;
import com.uv.mx.italiapizza.logic.datatransferobject.BitacoraEstatusDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ClienteDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.DetallePedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.EmpleadoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.PedidoDTO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import com.uv.mx.italiapizza.logic.interfaces.IPedidoDAO;
import com.uv.mx.italiapizza.logic.utils.PedidoValidator;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PedidoDAO implements IPedidoDAO {

    private static final Logger LOGGER = Logger.getLogger(
            PedidoDAO.class.getName()
    );

    private final DatabaseConnection databaseConnection;

    private static final String REGISTRAR_PEDIDO_COMPLETO_PROCEDIMIENTO =
            "{CALL spr_registrar_pedido_completo(?, ?, ?, ?, ?, ?)}";

    private static final String INSERTAR_DETALLE_PEDIDO_CONSULTA =
            "INSERT INTO DetallePedido "
            + "(idPedido, idProducto, cantidadPedido, precioSubTotal) "
            + "VALUES (?, ?, ?, ?)";

    private static final String ELIMINAR_DETALLES_PEDIDO_CONSULTA =
            "DELETE FROM DetallePedido WHERE idPedido = ?";

    private static final String ACTUALIZAR_TOTAL_PEDIDO_CONSULTA =
            "UPDATE Pedido SET totalPagar = ? WHERE idPedido = ?";

    private static final String CAMBIAR_ESTATUS_PEDIDO_PROCEDIMIENTO =
            "{CALL spr_actualizar_estatus_con_bitacora(?, ?, ?)}";

    private static final String OBTENER_BITACORA_PEDIDO_CONSULTA =
            "SELECT id_bitacora, id_pedido, fecha_asignacion, "
            + "estatus_asignado, id_empleado, nombre_usuario_empleado, "
            + "nombre_empleado "
            + "FROM vw_linea_tiempo_estatus_pedido "
            + "WHERE id_pedido = ?";

    private static final String BUSCAR_PEDIDOS_CONSULTA =
            "SELECT id_pedido, fecha_pedido, estatus_pedido, cantidad, "
            + "subtotal, id_producto, nombre_producto, precio_unitario, "
            + "id_cliente, nombre_cliente, telefono_cliente "
            + "FROM vw_resumen_detalles_pedido "
            + "WHERE (? = '' OR nombre_cliente LIKE ? OR id_pedido LIKE ?) "
            + "AND (? = '' OR estatus_pedido = ?) "
            + "AND (? IS NULL OR DATE(fecha_pedido) = ?) "
            + "AND (? = 0 OR id_cliente = ?) "
            + "ORDER BY fecha_pedido DESC, id_pedido DESC";

    public PedidoDAO() {
        this.databaseConnection = new DatabaseConnection();
    }

    @Override
    public boolean registrarPedido(
            PedidoDTO pedido
    ) throws ExcepcionSistemaBaseDatos {
        PedidoValidator.validarPedidoParaRegistro(pedido);
        boolean fueRegistrado = false;

        try (Connection conexion = databaseConnection.getConnection()) {
            conexion.setAutoCommit(false);

            try {
                registrarPedidoConPrimerDetalle(conexion, pedido);
                registrarDetallesRestantes(conexion, pedido);
                actualizarTotalPedido(conexion, pedido);

                conexion.commit();
                fueRegistrado = true;
            } catch (SQLException excepcionSql) {
                conexion.rollback();
                throw excepcionSql;
            } finally {
                conexion.setAutoCommit(true);
            }

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible registrar el pedido.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible registrar el pedido.",
                    excepcionSql
            );
        }

        return fueRegistrado;
    }

    @Override
    public boolean modificarEstatusPedido(
            int idPedido,
            String nuevoEstatus,
            int idEmpleado
    ) throws ExcepcionSistemaBaseDatos {
        PedidoValidator.validarCambioEstatus(idPedido, nuevoEstatus, idEmpleado);

        boolean fueModificado = false;

        try (Connection conexion = databaseConnection.getConnection();
                CallableStatement sentenciaCallable = conexion.prepareCall(
                        CAMBIAR_ESTATUS_PEDIDO_PROCEDIMIENTO)) {

            sentenciaCallable.setInt(1, idPedido);
            sentenciaCallable.setInt(2, idEmpleado);
            sentenciaCallable.setString(3, nuevoEstatus);
            sentenciaCallable.execute();

            fueModificado = true;

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible modificar el estatus del pedido.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible modificar el estatus del pedido.",
                    excepcionSql
            );
        }

        return fueModificado;
    }

    @Override
    public boolean editarProductosPedido(
            PedidoDTO pedido
    ) throws ExcepcionSistemaBaseDatos {
        PedidoValidator.validarPedidoParaEdicion(pedido);

        boolean fueEditado = false;

        try (Connection conexion = databaseConnection.getConnection()) {
            conexion.setAutoCommit(false);

            try {
                eliminarDetallesPedido(conexion, pedido.getIdPedido());
                registrarTodosLosDetalles(conexion, pedido);
                actualizarTotalPedido(conexion, pedido);

                conexion.commit();
                fueEditado = true;
            } catch (SQLException excepcionSql) {
                conexion.rollback();
                throw excepcionSql;
            } finally {
                conexion.setAutoCommit(true);
            }

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible editar los productos del pedido.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible editar los productos del pedido.",
                    excepcionSql
            );
        }

        return fueEditado;
    }

    @Override
    public List<BitacoraEstatusDTO> obtenerBitacoraPedido(
            int idPedido
    ) throws ExcepcionSistemaBaseDatos {
        PedidoValidator.validarIdPedido(idPedido);
        List<BitacoraEstatusDTO> bitacoras = new ArrayList<>();

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(
                                OBTENER_BITACORA_PEDIDO_CONSULTA
                        )) {

            sentenciaPreparada.setInt(1, idPedido);

            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                while (resultado.next()) {
                    bitacoras.add(mapearBitacora(resultado));
                }
            }

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible consultar la bitácora del pedido.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible consultar la bitácora del pedido.",
                    excepcionSql
            );
        }

        return bitacoras;
    }

    @Override
    public List<PedidoDTO> buscarPedidos(
            String criterioBusqueda,
            String estatus,
            LocalDate fecha,
            int idCliente
    ) throws ExcepcionSistemaBaseDatos {
        PedidoValidator.validarBusquedaPedidos(criterioBusqueda,estatus,idCliente);

        List<PedidoDTO> pedidos = new ArrayList<>();
        String criterioNormalizado = normalizarTextoBusqueda(criterioBusqueda);
        String estatusNormalizado = normalizarTextoBusqueda(estatus);

        try (Connection conexion = databaseConnection.getConnection();
                PreparedStatement sentenciaPreparada =
                        conexion.prepareStatement(BUSCAR_PEDIDOS_CONSULTA)) {

            llenarSentenciaBusqueda(
                    sentenciaPreparada,
                    criterioNormalizado,
                    estatusNormalizado,
                    fecha,
                    idCliente
            );

            try (ResultSet resultado = sentenciaPreparada.executeQuery()) {
                pedidos = mapearPedidosConDetalles(resultado);
            }

        } catch (SQLTransientConnectionException excepcionConexion) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible conectar con la base de datos.",
                    excepcionConexion
            );
        } catch (SQLException excepcionSql) {
            LOGGER.log(
                    Level.SEVERE,
                    "No fue posible buscar pedidos.",
                    excepcionSql
            );
            throw new ExcepcionSistemaBaseDatos(
                    "No fue posible buscar pedidos.",
                    excepcionSql
            );
        }

        return pedidos;
    }

    private void registrarPedidoConPrimerDetalle(
            Connection conexion,
            PedidoDTO pedido
    ) throws SQLException {
        DetallePedidoDTO primerDetalle = pedido.getDetalles().get(0);

        try (CallableStatement sentenciaCallable = conexion.prepareCall(
                REGISTRAR_PEDIDO_COMPLETO_PROCEDIMIENTO)) {

            sentenciaCallable.setInt(1, pedido.getIdPedido());
            sentenciaCallable.setInt(2, pedido.getCliente().getIdUsuario());
            sentenciaCallable.setInt(
                    3,
                    primerDetalle.getProducto().getIdProducto()
            );
            sentenciaCallable.setInt(4, primerDetalle.getCantidadPedido());
            sentenciaCallable.setDouble(
                    5,
                    primerDetalle.getPrecioSubTotal()
            );
            sentenciaCallable.setString(6, pedido.getEstatusPedido());

            sentenciaCallable.execute();
        }
    }

    private void registrarDetallesRestantes(
            Connection conexion,
            PedidoDTO pedido
    ) throws SQLException {
        if (pedido.getDetalles().size() > 1) {
            try (PreparedStatement sentenciaPreparada =
                    conexion.prepareStatement(
                            INSERTAR_DETALLE_PEDIDO_CONSULTA
                    )) {

                for (int indice = 1; indice < pedido.getDetalles().size();
                        indice++) {
                    llenarSentenciaDetalle(
                            sentenciaPreparada,
                            pedido.getIdPedido(),
                            pedido.getDetalles().get(indice)
                    );
                    sentenciaPreparada.addBatch();
                }

                sentenciaPreparada.executeBatch();
            }
        }
    }

    private void registrarTodosLosDetalles(
            Connection conexion,
            PedidoDTO pedido
    ) throws SQLException {
        try (PreparedStatement sentenciaPreparada =
                conexion.prepareStatement(INSERTAR_DETALLE_PEDIDO_CONSULTA)) {

            for (DetallePedidoDTO detalle : pedido.getDetalles()) {
                llenarSentenciaDetalle(
                        sentenciaPreparada,
                        pedido.getIdPedido(),
                        detalle
                );
                sentenciaPreparada.addBatch();
            }

            sentenciaPreparada.executeBatch();
        }
    }

    private void eliminarDetallesPedido(
            Connection conexion,
            int idPedido
    ) throws SQLException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(
                ELIMINAR_DETALLES_PEDIDO_CONSULTA)) {

            sentenciaPreparada.setInt(1, idPedido);
            sentenciaPreparada.executeUpdate();
        }
    }

    private void actualizarTotalPedido(
            Connection conexion,
            PedidoDTO pedido
    ) throws SQLException {
        try (PreparedStatement sentenciaPreparada = conexion.prepareStatement(
                ACTUALIZAR_TOTAL_PEDIDO_CONSULTA)) {

            sentenciaPreparada.setDouble(1, calcularTotalPedido(pedido));
            sentenciaPreparada.setInt(2, pedido.getIdPedido());
            sentenciaPreparada.executeUpdate();
        }
    }

    private void llenarSentenciaDetalle(
            PreparedStatement sentenciaPreparada,
            int idPedido,
            DetallePedidoDTO detalle
    ) throws SQLException {
        sentenciaPreparada.setInt(1, idPedido);
        sentenciaPreparada.setInt(2, detalle.getProducto().getIdProducto());
        sentenciaPreparada.setInt(3, detalle.getCantidadPedido());
        sentenciaPreparada.setDouble(4, detalle.getPrecioSubTotal());
    }

    private void llenarSentenciaBusqueda(
            PreparedStatement sentenciaPreparada,
            String criterioBusqueda,
            String estatus,
            LocalDate fecha,
            int idCliente
    ) throws SQLException {
        Date fechaSql = null;

        if (fecha != null) {
            fechaSql = Date.valueOf(fecha);
        }

        sentenciaPreparada.setString(1, criterioBusqueda);
        sentenciaPreparada.setString(2, "%" + criterioBusqueda + "%");
        sentenciaPreparada.setString(3, "%" + criterioBusqueda + "%");
        sentenciaPreparada.setString(4, estatus);
        sentenciaPreparada.setString(5, estatus);
        sentenciaPreparada.setDate(6, fechaSql);
        sentenciaPreparada.setDate(7, fechaSql);
        sentenciaPreparada.setInt(8, idCliente);
        sentenciaPreparada.setInt(9, idCliente);
    }

    private List<PedidoDTO> mapearPedidosConDetalles(
            ResultSet resultado
    ) throws SQLException {
        List<PedidoDTO> pedidos = new ArrayList<>();
        PedidoDTO pedidoActual = null;
        int idPedidoActual = 0;

        while (resultado.next()) {
            int idPedidoFila = resultado.getInt("id_pedido");

            if (pedidoActual == null || idPedidoActual != idPedidoFila) {
                pedidoActual = mapearPedido(resultado);
                idPedidoActual = idPedidoFila;
                pedidos.add(pedidoActual);
            }

            pedidoActual.agregarDetalle(mapearDetallePedido(resultado));
        }

        return pedidos;
    }

    private PedidoDTO mapearPedido(
            ResultSet resultado
    ) throws SQLException {
        PedidoDTO pedido = new PedidoDTO();
        ClienteDTO cliente = new ClienteDTO();

        cliente.setIdUsuario(resultado.getInt("id_cliente"));
        cliente.setNombre(resultado.getString("nombre_cliente"));
        cliente.setTelefono(resultado.getString("telefono_cliente"));

        pedido.setIdPedido(resultado.getInt("id_pedido"));
        pedido.setFechaPedido(
                resultado.getTimestamp("fecha_pedido").toLocalDateTime()
        );
        pedido.setEstatusPedido(resultado.getString("estatus_pedido"));
        pedido.setCliente(cliente);

        return pedido;
    }

    private DetallePedidoDTO mapearDetallePedido(
            ResultSet resultado
    ) throws SQLException {
        DetallePedidoDTO detalle = new DetallePedidoDTO();
        ProductoDTO producto = new ProductoDTO();

        producto.setIdProducto(resultado.getInt("id_producto"));
        producto.setNombreProducto(resultado.getString("nombre_producto"));
        producto.setPrecioUnitorio(resultado.getDouble("precio_unitario"));

        detalle.setProducto(producto);
        detalle.setCantidadPedido(resultado.getInt("cantidad"));
        detalle.setPrecioSubTotal(resultado.getDouble("subtotal"));

        return detalle;
    }

    private BitacoraEstatusDTO mapearBitacora(
            ResultSet resultado
    ) throws SQLException {
        BitacoraEstatusDTO bitacora = new BitacoraEstatusDTO();
        EmpleadoDTO empleado = new EmpleadoDTO();

        empleado.setIdUsuario(resultado.getInt("id_empleado"));
        empleado.setNombreUsuario(
                resultado.getString("nombre_usuario_empleado")
        );
        empleado.setNombre(resultado.getString("nombre_empleado"));

        bitacora.setIdBitacoraEstatus(resultado.getInt("id_bitacora"));
        bitacora.setIdPedido(resultado.getInt("id_pedido"));
        bitacora.setFechaAsignacion(
                resultado.getTimestamp("fecha_asignacion").toLocalDateTime()
        );
        bitacora.setHistorialEstatus(
                resultado.getString("estatus_asignado")
        );
        bitacora.setEmpleado(empleado);

        return bitacora;
    }

    private double calcularTotalPedido(
            PedidoDTO pedido
    ) {
        double total = 0;

        for (DetallePedidoDTO detalle : pedido.getDetalles()) {
            total += detalle.getPrecioSubTotal();
        }

        return total;
    }

    private String normalizarTextoBusqueda(
            String texto
    ) {
        String textoNormalizado = "";

        if (texto != null) {
            textoNormalizado = texto.trim();
        }

        return textoNormalizado;
    }
}