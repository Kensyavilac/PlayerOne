
package ac.cr.fidelitas.playerone_maven.servicios;

import ac.cr.fidelitas.playerone_maven.dao.CategoriaDAO;
import ac.cr.fidelitas.playerone_maven.dominio.Categoria;
import ac.cr.fidelitas.playerone_maven.excepciones.NombreDuplicadoException;
import java.sql.SQLException;
import java.util.List;

public class CategoriaServicio {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    public List<Categoria> listarOBuscar(String filtro)
            throws SQLException {
        return categoriaDAO.listarOBuscar(filtro);
    }

    public void insertar(Categoria categoria)
            throws SQLException, NombreDuplicadoException {

        validar(categoria);
        categoria.setNombre(categoria.getNombre().trim());
        categoriaDAO.insertar(categoria);
    }

    public void actualizar(Categoria categoria)
            throws SQLException, NombreDuplicadoException {

        if (categoria == null || categoria.getIdCategoria() <= 0) {
            throw new IllegalArgumentException(
                "La categoría seleccionada no es válida."
            );
        }

        validar(categoria);
        categoria.setNombre(categoria.getNombre().trim());
        categoriaDAO.actualizar(categoria);
    }

    public void eliminar(int idCategoria) throws SQLException {
        if (idCategoria <= 0) {
            throw new IllegalArgumentException(
                "El identificador de la categoría no es válido."
            );
        }

        categoriaDAO.eliminar(idCategoria);
    }

    private void validar(Categoria categoria) {
        if (categoria == null) {
            throw new IllegalArgumentException(
                "No se recibió información de la categoría."
            );
        }

        if (categoria.getNombre() == null
                || categoria.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException(
                "El nombre de la categoría es obligatorio."
            );
        }

        if (categoria.getNombre().trim().length() > 80) {
            throw new IllegalArgumentException(
                "El nombre no puede superar los 80 caracteres."
            );
        }

        if (categoria.getDescripcion() != null
                && categoria.getDescripcion().length() > 200) {
            throw new IllegalArgumentException(
                "La descripción no puede superar los 200 caracteres."
            );
        }
    }
}
