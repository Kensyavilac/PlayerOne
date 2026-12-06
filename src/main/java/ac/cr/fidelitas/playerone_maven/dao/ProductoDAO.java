package ac.cr.fidelitas.playerone_maven.dao;

import ac.cr.fidelitas.playerone_maven.conexion.Conexion;
import ac.cr.fidelitas.playerone_maven.dominio.Producto;
import ac.cr.fidelitas.playerone_maven.excepciones.CodigoDuplicadoException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public List<Producto> listarOBuscar(String filtro) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.id_producto, p.codigo, p.nombre, p.precio, p.stock, "
                   + "p.id_categoria, c.nombre AS nombre_categoria, p.activo "
                   + "FROM productos p "
                   + "INNER JOIN categorias c ON p.id_categoria = c.id_categoria "
                   + "WHERE (? = '' OR p.codigo LIKE ? OR p.nombre LIKE ? OR c.nombre LIKE ?) "
                   + "ORDER BY p.id_producto DESC";

        String limpio = (filtro == null) ? "" : filtro.trim();
        String like = "%" + limpio + "%";

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, limpio);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = new Producto();
                    p.setIdProducto(rs.getInt("id_producto"));
                    p.setCodigo(rs.getString("codigo"));
                    p.setNombre(rs.getString("nombre"));
                    p.setPrecio(rs.getDouble("precio"));
                    p.setStock(rs.getInt("stock"));
                    p.setIdCategoria(rs.getInt("id_categoria"));
                    p.setNombreCategoria(rs.getString("nombre_categoria"));
                    p.setActivo(rs.getBoolean("activo"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    public void insertar(Producto p) throws SQLException, CodigoDuplicadoException {
        String sql = "INSERT INTO productos (codigo, nombre, precio, stock, id_categoria, activo) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo().trim());
            ps.setString(2, p.getNombre().trim());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getIdCategoria());
            ps.setBoolean(6, p.isActivo());
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new CodigoDuplicadoException("Ya existe un producto con ese código");
            }
            throw ex;
        }
    }

    public void actualizar(Producto p) throws SQLException, CodigoDuplicadoException {
        String sql = "UPDATE productos SET codigo = ?, nombre = ?, precio = ?, stock = ?, id_categoria = ?, activo = ? "
                   + "WHERE id_producto = ?";

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getCodigo().trim());
            ps.setString(2, p.getNombre().trim());
            ps.setDouble(3, p.getPrecio());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getIdCategoria());
            ps.setBoolean(6, p.isActivo());
            ps.setInt(7, p.getIdProducto());
            ps.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new CodigoDuplicadoException("Ya existe un producto con ese código");
            }
            throw ex;
        }
    }

    public void eliminar(int idProducto) throws SQLException {
        String sql = "DELETE FROM productos WHERE id_producto = ?";

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new SQLException("No se puede eliminar el producto porque ya esta registrado en una venta.");
        }
    }
}