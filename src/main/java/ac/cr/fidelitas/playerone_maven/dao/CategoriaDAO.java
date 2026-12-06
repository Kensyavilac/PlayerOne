
package ac.cr.fidelitas.playerone_maven.dao;

import ac.cr.fidelitas.playerone_maven.conexion.Conexion;
import ac.cr.fidelitas.playerone_maven.dominio.Categoria;
import ac.cr.fidelitas.playerone_maven.excepciones.NombreDuplicadoException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public List<Categoria> listarOBuscar(String filtro) throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT id_categoria, nombre, descripcion, activo FROM categorias "
                   + "WHERE (? = '' OR nombre LIKE ? OR descripcion LIKE ?) "
                   + "ORDER BY id_categoria DESC";

        String limpio = (filtro == null) ? "" : filtro.trim();
        String like = "%" + limpio + "%";

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, limpio);
            ps.setString(2, like);
            ps.setString(3, like);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Categoria c = new Categoria();
                    c.setIdCategoria(rs.getInt("id_categoria"));
                    c.setNombre(rs.getString("nombre"));
                    c.setDescripcion(rs.getString("descripcion"));
                    c.setActivo(rs.getBoolean("activo"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    public void insertar(Categoria c)
            throws SQLException, NombreDuplicadoException {

        String sql = "INSERT INTO categorias (nombre, descripcion, activo) VALUES (?, ?, ?)";

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getNombre().trim());
            ps.setString(2, c.getDescripcion());
            ps.setBoolean(3, c.isActivo());
            ps.executeUpdate();

        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new NombreDuplicadoException(
                    "Ya existe una categoría con ese nombre"
                );
            }
            throw ex;
        }
    }

    public void actualizar(Categoria c)
            throws SQLException, NombreDuplicadoException {

        String sql = "UPDATE categorias SET nombre = ?, descripcion = ?, activo = ? WHERE id_categoria = ?";

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getNombre().trim());
            ps.setString(2, c.getDescripcion());
            ps.setBoolean(3, c.isActivo());
            ps.setInt(4, c.getIdCategoria());
            ps.executeUpdate();

        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                throw new NombreDuplicadoException(
                    "Ya existe una categoría con ese nombre"
                );
            }
            throw ex;
        }
    }

    public void eliminar(int idCategoria) throws SQLException {
        String sql = "DELETE FROM categorias WHERE id_categoria = ?";

        if (idCategoria <= 0) {
            throw new IllegalArgumentException(
                "El identificador de la categoría no es válido."
            );
        }

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCategoria);
            ps.executeUpdate();

        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                throw new SQLException(
                    "No se puede eliminar la categoría porque tiene productos asociados.",
                    ex
                );
            }
            throw ex;
        }
    }
}
