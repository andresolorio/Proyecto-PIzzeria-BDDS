/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.uv.mx.italiapizza.logic.controllers;

import com.uv.mx.italiapizza.logic.dataaccessobject.ProductoDAO;
import com.uv.mx.italiapizza.logic.datatransferobject.ProductoDTO;
import com.uv.mx.italiapizza.logic.excepcionespersonalizadas.ExcepcionSistemaBaseDatos;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
 
/**
 * Controlador de lógica para la gestión de Productos.
 * Coordina las operaciones entre la capa de presentación y el DAO,
 * aplicando validaciones de negocio antes de delegar al acceso a datos.
 *
 * Cubre los requerimientos:
 *   1. Registro de producto
 *   2. Edición de producto (sin modificar el código)
 *   3. Eliminación lógica (validando que no tenga pedidos)
 *   4. Búsqueda por nombre o por código
 *   5. Reporte de inventario exportado a CSV
 *
 * @author italiapizza-team
 */
public class ProductoServicio {
 
    private static final Logger LOGGER = Logger.getLogger(ProductoServicio.class.getName());
 
    private final ProductoDAO productoDAO;
 
    /** Encabezado fijo del CSV de inventario. */
    private static final String ENCABEZADO_CSV =
            "ID,Código,Nombre,Precio,Restricciones,Categoría,Caducidad,Estatus";
 
    /** Formato de fecha y hora usado en el nombre del archivo CSV generado. */
    private static final DateTimeFormatter FORMATO_NOMBRE_ARCHIVO =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
 
    public ProductoServicio() {
        this.productoDAO = new ProductoDAO();
    }
 
    // ── 1. Registro ─────────────────────────────────────────────────────────
 
    /**
     * Registra un nuevo producto en el sistema.
     * Valida que el código no esté ya en uso antes de persistir.
     *
     * @param producto DTO con todos los campos del producto a registrar.
     * @return {@code true} si el registro fue exitoso.
     * @throws ExcepcionSistemaBaseDatos si el código ya existe o hay un error de BD.
     * @throws IllegalArgumentException  si los datos obligatorios están vacíos o son inválidos.
     */
    public boolean registrarProducto(ProductoDTO producto) throws ExcepcionSistemaBaseDatos {
        validarDatosObligatorios(producto);
 
        LOGGER.log(Level.INFO,
                "Intentando registrar el producto con código: {0}",
                producto.getCodigoProducto());
 
        // Verificar que el código de producto no esté duplicado
        ProductoDTO productoExistente = productoDAO.obtenerPorCodigo(
                producto.getCodigoProducto().trim());
 
        if (productoExistente != null) {
            throw new ExcepcionSistemaBaseDatos(
                    "Ya existe un producto con el código '"
                    + producto.getCodigoProducto()
                    + "'. El código de producto debe ser único.");
        }
 
        boolean resultado = productoDAO.registrar(producto);
 
        if (resultado) {
            LOGGER.log(Level.INFO,
                    "Producto registrado exitosamente. Código: {0}",
                    producto.getCodigoProducto());
        }
 
        return resultado;
    }
 
    // ── 2. Edición ──────────────────────────────────────────────────────────
 
    /**
     * Edita la información de un producto existente.
     * El código de producto NO puede modificarse (requerimiento de negocio).
     * El método verifica que el ID del producto exista antes de actualizar.
     *
     * @param productoActualizado DTO con los datos nuevos. El campo
     *                            {@code codigoProducto} se ignora.
     * @return {@code true} si la actualización fue exitosa.
     * @throws ExcepcionSistemaBaseDatos si el producto no existe o hay un error de BD.
     * @throws IllegalArgumentException  si los datos obligatorios son inválidos.
     */
    public boolean editarProducto(ProductoDTO productoActualizado) throws ExcepcionSistemaBaseDatos {
        if (productoActualizado.getIdProducto() <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto debe ser un número positivo.");
        }
        validarDatosObligatorios(productoActualizado);
 
        LOGGER.log(Level.INFO,
                "Intentando editar el producto con ID: {0}",
                productoActualizado.getIdProducto());
 
        boolean resultado = productoDAO.actualizar(productoActualizado);
 
        if (resultado) {
            LOGGER.log(Level.INFO,
                    "Producto ID {0} actualizado exitosamente.",
                    productoActualizado.getIdProducto());
        } else {
            LOGGER.log(Level.WARNING,
                    "No se encontró el producto con ID {0} para actualizar.",
                    productoActualizado.getIdProducto());
        }
 
        return resultado;
    }
 
    // ── 3. Eliminación lógica ───────────────────────────────────────────────
 
    /**
     * Realiza la baja lógica de un producto (estatus → Inactivo).
     * Delega en el DAO la verificación de si el producto ya está en algún pedido;
     * en ese caso el DAO lanza {@link ExcepcionSistemaBaseDatos} con el mensaje
     * apropiado, que este controlador propaga hacia la capa de presentación.
     *
     * @param idProducto Identificador del producto a inactivar.
     * @return {@code true} si la baja fue exitosa.
     * @throws ExcepcionSistemaBaseDatos si el producto tiene pedidos asociados o hay error de BD.
     * @throws IllegalArgumentException  si el ID no es positivo.
     */
    public boolean eliminarProducto(int idProducto) throws ExcepcionSistemaBaseDatos {
        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto debe ser un número positivo.");
        }
 
        LOGGER.log(Level.INFO,
                "Intentando dar de baja lógica al producto con ID: {0}",
                idProducto);
 
        boolean resultado = productoDAO.eliminarPorId(idProducto);
 
        if (resultado) {
            LOGGER.log(Level.INFO,
                    "Producto ID {0} dado de baja exitosamente.",
                    idProducto);
        }
 
        return resultado;
    }
 
    // ── 4a. Búsqueda por nombre ─────────────────────────────────────────────
 
    /**
     * Busca productos activos cuyo nombre contenga el criterio indicado,
     * sin distinguir mayúsculas de minúsculas (el DAO aplica LOWER en SQL).
     *
     * @param nombre Criterio de búsqueda (parcial o completo).
     * @return Lista de productos que coinciden; vacía si no hay resultados.
     * @throws ExcepcionSistemaBaseDatos si hay un error de acceso a datos.
     * @throws IllegalArgumentException  si el criterio está vacío.
     */
    public List<ProductoDTO> buscarPorNombre(String nombre) throws ExcepcionSistemaBaseDatos {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre de búsqueda no puede estar vacío.");
        }
 
        LOGGER.log(Level.INFO,
                "Buscando productos por nombre que contengan: \"{0}\"", nombre.trim());
 
        List<ProductoDTO> resultados = productoDAO.obtenerPorNombre(nombre.trim());
 
        LOGGER.log(Level.INFO,
                "Búsqueda por nombre completada. Resultados encontrados: {0}",
                resultados.size());
 
        return resultados;
    }
 
    // ── 4b. Búsqueda por código ─────────────────────────────────────────────
 
    /**
     * Busca un producto por su código exacto.
     *
     * @param codigoProducto Código único del producto.
     * @return El {@link ProductoDTO} encontrado, o {@code null} si no existe.
     * @throws ExcepcionSistemaBaseDatos si hay un error de acceso a datos.
     * @throws IllegalArgumentException  si el código está vacío.
     */
    public ProductoDTO buscarPorCodigo(String codigoProducto) throws ExcepcionSistemaBaseDatos {
        if (codigoProducto == null || codigoProducto.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El código de producto no puede estar vacío.");
        }
 
        LOGGER.log(Level.INFO,
                "Buscando producto por código: {0}", codigoProducto.trim());
 
        ProductoDTO producto = productoDAO.obtenerPorCodigo(codigoProducto.trim());
 
        if (producto == null) {
            LOGGER.log(Level.INFO,
                    "No se encontró ningún producto con el código: {0}",
                    codigoProducto.trim());
        }
 
        return producto;
    }
 
    // ── 5. Reporte de inventario CSV ─────────────────────────────────────────
 
    /**
     * Genera un reporte CSV con todos los productos activos del inventario.
     * El archivo se escribe en el directorio indicado con un nombre que incluye
     * la fecha y hora de generación, por ejemplo:
     * {@code reporte_inventario_20240612_143025.csv}.
     *
     * <p>Formato de cada fila:
     * {@code ID,Código,Nombre,Precio,Restricciones,Categoría,Caducidad,Estatus}
     *
     * @param directorioDestino Ruta de la carpeta donde se guardará el CSV.
     * @return Objeto {@link File} que apunta al CSV generado.
     * @throws ExcepcionSistemaBaseDatos si no se pueden obtener los productos de la BD.
     * @throws IOException               si ocurre un error al escribir el archivo.
     * @throws IllegalArgumentException  si el directorio no existe o no es un directorio.
     */
    public File generarReporteCSV(String directorioDestino)
            throws ExcepcionSistemaBaseDatos, IOException {
 
        File directorio = new File(directorioDestino);
        if (!directorio.exists() || !directorio.isDirectory()) {
            throw new IllegalArgumentException(
                    "El directorio de destino no existe: " + directorioDestino);
        }
 
        List<ProductoDTO> productos = productoDAO.obtenerTodos();
 
        String nombreArchivo = "reporte_inventario_"
                + LocalDateTime.now().format(FORMATO_NOMBRE_ARCHIVO)
                + ".csv";
        File archivoCSV = new File(directorio, nombreArchivo);
 
        LOGGER.log(Level.INFO,
                "Generando reporte de inventario CSV. Productos a exportar: {0}. Destino: {1}",
                new Object[]{productos.size(), archivoCSV.getAbsolutePath()});
 
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(archivoCSV))) {
            escritor.write(ENCABEZADO_CSV);
            escritor.newLine();
 
            for (ProductoDTO p : productos) {
                escritor.write(construirLineaCSV(p));
                escritor.newLine();
            }
        }
 
        LOGGER.log(Level.INFO,
                "Reporte CSV generado exitosamente: {0}", archivoCSV.getAbsolutePath());
 
        return archivoCSV;
    }
 
    // ── Validaciones privadas ────────────────────────────────────────────────
 
    /**
     * Valida que los campos mínimos obligatorios del producto estén presentes.
     * Los campos opcionales (restricción, foto, caducidad) no se validan aquí.
     */
    private void validarDatosObligatorios(ProductoDTO producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        if (producto.getNombreProducto() == null
                || producto.getNombreProducto().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del producto es obligatorio.");
        }
        if (producto.getCodigoProducto() == null
                || producto.getCodigoProducto().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El código del producto es obligatorio.");
        }
        if (producto.getPrecioUnitorio() <= 0) {
            throw new IllegalArgumentException(
                    "El precio del producto debe ser mayor a cero.");
        }
    }
 
    /**
     * Construye una línea CSV para un producto, escapando comas y comillas
     * dentro de los valores de texto.
     */
    private String construirLineaCSV(ProductoDTO p) {
        return String.join(",",
                escaparCSV(String.valueOf(p.getIdProducto())),
                escaparCSV(p.getCodigoProducto()),
                escaparCSV(p.getNombreProducto()),
                escaparCSV(String.format("%.2f", p.getPrecioUnitorio())),
                escaparCSV(p.getRestriccion() != null ? p.getRestriccion() : ""),
                escaparCSV(p.getCategoria() != null ? p.getCategoria().getNombre() : ""),
                escaparCSV(p.getCaducidad() != null ? p.getCaducidad().toString() : ""),
                escaparCSV(p.getEstatus())
        );
    }
 
    /**
     * Envuelve el valor entre comillas dobles si contiene coma, comillas o salto
     * de línea, para cumplir con el estándar RFC 4180 de CSV.
      */
    private String escaparCSV(String valor) {
        if (valor == null) return "";
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}   
