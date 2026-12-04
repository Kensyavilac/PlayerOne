/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ac.cr.fidelitas.playerone_maven.dao;
import ac.cr.fidelitas.playerone_maven.conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Kensy Avila
 */
public class BitacoraDAO {
     public void registrarAcceso(String correo, String resultado)
            throws SQLException {

        String sql = "INSERT INTO bitacora_acceso (correo, resultado) "
                   + "VALUES (?, ?)";

        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, correo);
            ps.setString(2, resultado);

            ps.executeUpdate();
        }
    }
    public List<Object[]> listarAccesos() throws SQLException {

    List<Object[]> registros = new ArrayList<>();

    String sql = "SELECT id, correo, resultado, fecha_hora "
               + "FROM bitacora_acceso "
               + "ORDER BY fecha_hora DESC";

    try (Connection cn = Conexion.getConexion();
         PreparedStatement ps = cn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            Object[] fila = {
                rs.getInt("id"),
                rs.getString("correo"),
                rs.getString("resultado"),
                rs.getTimestamp("fecha_hora")
            };

            registros.add(fila);
        }
    }

    return registros;
   }
}
