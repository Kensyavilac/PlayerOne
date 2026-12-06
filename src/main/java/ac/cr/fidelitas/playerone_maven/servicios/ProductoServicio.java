/*
- Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
- Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package ac.cr.fidelitas.playerone_maven.servicios;

import ac.cr.fidelitas.playerone_maven.dao.ProductoDAO;
import ac.cr.fidelitas.playerone_maven.dominio.Producto;
import ac.cr.fidelitas.playerone_maven.excepciones.CodigoDuplicadoException;
import java.sql.SQLException;
import java.util.List;

public class ProductoServicio {

    private final ProductoDAO productoDAO = new ProductoDAO();

    public List<Producto> listarOBuscar(String filtro)
            throws SQLException {
        return productoDAO.listarOBuscar(filtro);
    }

    public void insertar(Producto producto) throws SQLException, CodigoDuplicadoException {
        validar(producto);

        producto.setCodigo(producto.getCodigo().trim());
        producto.setNombre(producto.getNombre().trim());

        productoDAO.insertar(producto);
    }

    public void actualizar(Producto producto) throws SQLException, CodigoDuplicadoException {

        if (producto == null || producto.getIdProducto() <= 0) {
            throw new IllegalArgumentException(
                    "El producto seleccionado no es válido.");
        }

        validar(producto);

        producto.setCodigo(producto.getCodigo().trim());
        producto.setNombre(producto.getNombre().trim());

        productoDAO.actualizar(producto);
    }

    public void eliminar(int idProducto) throws SQLException {

        if (idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto no es válido.");
        }

        productoDAO.eliminar(idProducto);
    }

    private void validar(Producto producto) {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "No se recibió información del producto.");
        }

        if (producto.getCodigo() == null
                || producto.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El código del producto es obligatorio.");
        }

        if (producto.getCodigo().trim().length() > 30) {
            throw new IllegalArgumentException(
                    "El código no puede superar los 30 caracteres.");
        }

        if (producto.getNombre() == null
                || producto.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del producto es obligatorio.");
        }

        if (producto.getNombre().trim().length() > 120) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 120 caracteres.");
        }

        if (producto.getPrecio() <= 0) {
            throw new IllegalArgumentException(
                    "El precio debe ser mayor que cero.");
        }

        if (producto.getStock() < 0) {
            throw new IllegalArgumentException(
                    "El stock no puede ser negativo.");
        }

        if (producto.getIdCategoria() <= 0) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una categoría válida.");
        }
    }
}