/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package ac.cr.fidelitas.playerone_maven.dao;

import ac.cr.fidelitas.playerone_maven.conexion.Conexion;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class VentaDAO {

    public int registrarVenta(String clienteNombre,
            Map<Integer, Integer> productos) throws SQLException {

        String sqlConsulta = "SELECT precio, stock, activo "
                + "FROM productos WHERE id_producto = ? FOR UPDATE";

        String sqlVenta = "INSERT INTO ventas (cliente_nombre, total) "
                + "VALUES (?, ?)";

        String sqlDetalle = "INSERT INTO detalle_venta "
                + "(id_venta, id_producto, cantidad, "
                + "precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";

        String sqlStock = "UPDATE productos "
                + "SET stock = stock - ? "
                + "WHERE id_producto = ? AND stock >= ?";

        try (Connection conn = Conexion.getConexion()) {

            conn.setAutoCommit(false);

            try {
                BigDecimal total = BigDecimal.ZERO;

                Map<Integer, BigDecimal> precios = new LinkedHashMap<>();

                // 1. Verificar productos y bloquear sus filas
               for (Map.Entry<Integer, Integer> entrada
                    : new TreeMap<>(productos).entrySet()) {

                    int idProducto = entrada.getKey();
                    int cantidad = entrada.getValue();

                    try (PreparedStatement ps =
                            conn.prepareStatement(sqlConsulta)) {

                        ps.setInt(1, idProducto);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "El producto con ID " + idProducto
                                        + " no existe.");
                            }

                            if (!rs.getBoolean("activo")) {
                                throw new SQLException(
                                        "El producto con ID " + idProducto
                                        + " está inactivo.");
                            }

                            int stock = rs.getInt("stock");

                            if (stock < cantidad) {
                                throw new SQLException(
                                        "Stock insuficiente para el producto "
                                        + idProducto + ". Disponible: " + stock);
                            }

                            BigDecimal precio = rs.getBigDecimal("precio");

                            precios.put(idProducto, precio);

                            total = total.add(
                                    precio.multiply(
                                            BigDecimal.valueOf(cantidad)));
                        }
                    }
                }

                // 2. Registrar encabezado de venta
                int idVenta;

                try (PreparedStatement ps = conn.prepareStatement(
                        sqlVenta, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, clienteNombre.trim());
                    ps.setBigDecimal(2, total);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "No se pudo generar el ID de la venta.");
                        }

                        idVenta = rs.getInt(1);
                    }
                }

                // 3. Registrar detalles y actualizar inventario
                for (Map.Entry<Integer, Integer> entrada
                        : productos.entrySet()) {

                    int idProducto = entrada.getKey();
                    int cantidad = entrada.getValue();

                    BigDecimal precio = precios.get(idProducto);

                    BigDecimal subtotal = precio.multiply(
                            BigDecimal.valueOf(cantidad));

                    try (PreparedStatement ps =
                            conn.prepareStatement(sqlDetalle)) {

                        ps.setInt(1, idVenta);
                        ps.setInt(2, idProducto);
                        ps.setInt(3, cantidad);
                        ps.setBigDecimal(4, precio);
                        ps.setBigDecimal(5, subtotal);

                        ps.executeUpdate();
                    }

                    try (PreparedStatement ps =
                            conn.prepareStatement(sqlStock)) {

                        ps.setInt(1, cantidad);
                        ps.setInt(2, idProducto);
                        ps.setInt(3, cantidad);

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException(
                                    "No se pudo actualizar el inventario "
                                    + "del producto " + idProducto + ".");
                        }
                    }
                }

                // 4. Confirmar toda la compra
                conn.commit();

                return idVenta;

            } catch (SQLException | RuntimeException ex) {

                try {
                    conn.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }

                throw ex;

            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
