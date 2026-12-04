/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ac.cr.fidelitas.playerone_maven.servicios;
import ac.cr.fidelitas.playerone_maven.dao.UsuarioDAO;
import ac.cr.fidelitas.playerone_maven.dominio.Usuario;
import java.sql.SQLException;
import java.util.List;

public class UsuarioServicio {
    
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public List<Usuario> listarUsuarios() throws SQLException {
        return usuarioDAO.listarUsuarios();
    }

    public List<Usuario> buscarUsuarios(String filtro) throws SQLException {

        if (filtro == null) {
            filtro = "";
        }

        return usuarioDAO.listarUsuarios(filtro.trim());
    }

    public boolean cambiarEstado(int id, boolean activo)
        throws SQLException {

    if (id <= 0) {
        throw new IllegalArgumentException(
                "El identificador del usuario no es válido.");
    }

    return usuarioDAO.cambiarEstado(id, activo);
}

    public boolean cambiarRol(int id, String nuevoRol)
            throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del usuario no es válido.");
        }

        if (nuevoRol == null
                || (!nuevoRol.equals("ADMIN") && !nuevoRol.equals("USUARIO"))) {
            throw new IllegalArgumentException(
                    "El rol seleccionado no es válido.");
        }

        return usuarioDAO.cambiarRol(id, nuevoRol);
    }
    
    public boolean actualizarUsuario(Usuario usuario) throws SQLException {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "No se recibió información del usuario.");
        }

        if (usuario.getId() <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del usuario no es válido.");
        }

        if (usuario.getNombre() == null
                || usuario.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio.");
        }

        if (usuario.getTelefono() == null
                || !usuario.getTelefono().matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe contener exactamente 8 dígitos.");
        }

        if (usuario.getCorreo() == null
                || !usuario.getCorreo().matches(
                        "^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Ingrese un correo electrónico válido.");
        }

        if (usuario.getRol() == null
                || (!usuario.getRol().equals("ADMIN")
                && !usuario.getRol().equals("USUARIO"))) {
            throw new IllegalArgumentException(
                    "El rol seleccionado no es válido.");
        }

        usuario.setNombre(usuario.getNombre().trim());
        usuario.setTelefono(usuario.getTelefono().trim());
        usuario.setCorreo(usuario.getCorreo().trim());

        return usuarioDAO.actualizarUsuario(usuario);
    }
    
    public Usuario autenticar(String correo, String contrasena)
        throws SQLException {

        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El correo electrónico es obligatorio.");
        }

        if (contrasena == null || contrasena.isEmpty()) {
            throw new IllegalArgumentException(
                    "La contraseña es obligatoria.");
        }

        return usuarioDAO.autenticar(correo.trim(), contrasena);
    }
    
    
   public String recuperarContrasena(String correo) throws SQLException {

        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el correo electrónico.");
        }

        if (!correo.trim().matches(
                "^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Ingrese un correo electrónico válido.");
        }

        return usuarioDAO.recuperarContrasena(correo.trim());
    }
    
    
    private void validarRegistro(String nombre, String telefono,
              String correo, String contrasena) {

          if (nombre == null || nombre.trim().isEmpty()) {
              throw new IllegalArgumentException("El nombre es obligatorio.");
          }

          if (telefono == null || !telefono.matches("\\d{8}")) {
              throw new IllegalArgumentException(
                      "El teléfono debe contener exactamente 8 dígitos.");
          }

          if (correo == null
                  || !correo.matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
              throw new IllegalArgumentException(
                      "Ingrese un correo electrónico válido.");
          }

          if (contrasena == null || contrasena.length() < 8) {
              throw new IllegalArgumentException(
                      "La contraseña debe tener al menos 8 caracteres.");
          }
      }
   
    public boolean registrar(String nombre, String telefono,
        String adicional, String correo, String contrasena)
        throws SQLException {

        validarRegistro(nombre, telefono, correo, contrasena);

        return usuarioDAO.registrar(
                nombre.trim(),
                telefono.trim(),
                adicional,
                correo.trim(),
                contrasena
        );
    }
        
}
