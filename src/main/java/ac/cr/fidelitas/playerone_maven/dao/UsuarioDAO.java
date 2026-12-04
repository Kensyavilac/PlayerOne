/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ac.cr.fidelitas.playerone_maven.dao;
import ac.cr.fidelitas.playerone_maven.conexion.Conexion;
import ac.cr.fidelitas.playerone_maven.clases.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import ac.cr.fidelitas.playerone_maven.dominio.Usuario;

public class UsuarioDAO {
    
    public boolean registrar(String nombre, String telefono,
            String adicional, String correo, String contrasena)
            throws SQLException {

        try (Connection cn = Conexion.getConexion()) {

            // Verificar si el correo ya existe
            String sqlBuscar =
                    "SELECT id FROM usuarios WHERE correo = ?";

            try (PreparedStatement ps = cn.prepareStatement(sqlBuscar)) {
                ps.setString(1, correo);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            // salt y hash de la contraseña
            String salt = PasswordUtil.generarSalt();
            String hash = PasswordUtil.generarHash(contrasena, salt);

            // Registrar usuario
            String sqlInsertar = "INSERT INTO usuarios "
                    + "(nombre, telefono, dato_adicional, correo, "
                    + "password_hash, salt) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

           try (PreparedStatement ps = cn.prepareStatement(sqlInsertar)) {
            ps.setString(1, nombre);
            ps.setString(2, telefono);
            ps.setString(3, adicional);
            ps.setString(4, correo);
            ps.setString(5, hash);
            ps.setString(6, salt);

            ps.executeUpdate();

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                throw new SQLException(
                        "El correo electrónico ya está registrado.", e);
            }

            throw e;
        }
            return true;
        }
    }
    
    
    
    public Usuario autenticar(String correo, String contrasena)
            throws SQLException {

        String sql = "SELECT id, nombre, telefono, dato_adicional, "
                + "correo, password_hash, salt, rol, activo "
                + "FROM usuarios WHERE correo = ?";

        Usuario usuario = null;
        String resultado = "FALLIDO";

        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, correo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String hash = rs.getString("password_hash");
                    String salt = rs.getString("salt");
                    boolean activo = rs.getBoolean("activo");

                    if (activo && PasswordUtil.verificarContrasena(
                            contrasena, salt, hash)) {

                        usuario = new Usuario();

                        usuario.setId(rs.getInt("id"));
                        usuario.setNombre(rs.getString("nombre"));
                        usuario.setTelefono(rs.getString("telefono"));
                        usuario.setDatoAdicional(
                                rs.getString("dato_adicional"));
                        usuario.setCorreo(rs.getString("correo"));
                        usuario.setRol(rs.getString("rol"));
                        usuario.setActivo(activo);

                        resultado = "EXITOSO";
                    }
                }
            }
        }

        // Registrar el intento de inicio de sesión
        BitacoraDAO bitacoraDAO = new BitacoraDAO();
        bitacoraDAO.registrarAcceso(correo, resultado);

        return usuario;
    }


  //RECUPACION DE LA CONTRASENA
    public String recuperarContrasena(String correo) throws SQLException {

        String caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ"
                + "abcdefghijkmnopqrstuvwxyz"
                + "23456789";

        java.security.SecureRandom random =
                new java.security.SecureRandom();

        StringBuilder temporal = new StringBuilder();

        for (int i = 0; i < 10; i++) {
            int posicion = random.nextInt(caracteres.length());
            temporal.append(caracteres.charAt(posicion));
        }

        String nuevaContrasena = temporal.toString();

        String sql = "UPDATE usuarios SET password_hash = ?, salt = ? "
                + "WHERE correo = ? AND activo = 1";

        String salt = PasswordUtil.generarSalt();
        String hash = PasswordUtil.generarHash(nuevaContrasena, salt);

        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, hash);
            ps.setString(2, salt);
            ps.setString(3, correo);

            int filas = ps.executeUpdate();

            if (filas > 0) {
                return nuevaContrasena;
            }
        }

        return null;
    }
    // LISTAR USUARIOS
    public List<Usuario> listarUsuarios() throws SQLException {

        List<Usuario> usuarios = new ArrayList<>();

        String sql = "SELECT id, nombre, telefono, dato_adicional, "
                   + "correo, rol, activo FROM usuarios "
                   + "ORDER BY id";

        try (Connection cn = Conexion.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Usuario usuario = new Usuario();

                usuario.setId(rs.getInt("id"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setTelefono(rs.getString("telefono"));
                usuario.setDatoAdicional(rs.getString("dato_adicional"));
                usuario.setCorreo(rs.getString("correo"));
                usuario.setRol(rs.getString("rol"));
                usuario.setActivo(rs.getBoolean("activo"));

                usuarios.add(usuario);
            }
        }

        return usuarios;
   } 
    
   // ACTIVAR O DESACTIVAR UN USUARIO
    public boolean cambiarEstado(int id, boolean activo)
        throws SQLException {


    String sql = "UPDATE usuarios SET activo = ? WHERE id = ?";

    try (Connection cn = Conexion.getConexion();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setBoolean(1, activo);
        ps.setInt(2, id);

        return ps.executeUpdate() > 0;
    }
   }
    // second listar usuarios
    public List<Usuario> listarUsuarios(String filtro) throws SQLException {

    List<Usuario> usuarios = new ArrayList<>();

    String sql = "SELECT id, nombre, telefono, dato_adicional, "
            + "correo, rol, activo FROM usuarios "
            + "WHERE nombre LIKE ? OR correo LIKE ? "
            + "ORDER BY id";

    String busqueda = "%" + filtro.trim() + "%";

    try (Connection cn = Conexion.getConexion();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setString(1, busqueda);
        ps.setString(2, busqueda);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario usuario = new Usuario();

                usuario.setId(rs.getInt("id"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setTelefono(rs.getString("telefono"));
                usuario.setDatoAdicional(rs.getString("dato_adicional"));
                usuario.setCorreo(rs.getString("correo"));
                usuario.setRol(rs.getString("rol"));
                usuario.setActivo(rs.getBoolean("activo"));

                usuarios.add(usuario);
            }
        }
    }

    return usuarios;
}
    
    // CAMBIAR ROL DE USUARIO
    public boolean cambiarRol(int id, String nuevoRol)
        throws SQLException {

    String sql = "UPDATE usuarios SET rol = ? WHERE id = ?";

    try (Connection cn = Conexion.getConexion();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setString(1, nuevoRol);
        ps.setInt(2, id);

        return ps.executeUpdate() > 0;
    }
  }
    
    // ACTUALIZAR INFORMACION DEL USUARIO
    public boolean actualizarUsuario(Usuario usuario)
        throws SQLException {

    String sql = "UPDATE usuarios SET nombre = ?, telefono = ?, "
               + "dato_adicional = ?, correo = ? "
               + "WHERE id = ?";

    try (Connection cn = Conexion.getConexion();
         PreparedStatement ps = cn.prepareStatement(sql)) {

        ps.setString(1, usuario.getNombre());
        ps.setString(2, usuario.getTelefono());
        ps.setString(3, usuario.getDatoAdicional());
        ps.setString(4, usuario.getCorreo());
        ps.setInt(5, usuario.getId());

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {

        if (e.getErrorCode() == 1062) {
            throw new SQLException(
                    "El correo electrónico ya pertenece a otro usuario.", e);
        }

        throw e;
    }
   }
}
