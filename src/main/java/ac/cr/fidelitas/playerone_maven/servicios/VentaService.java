
package ac.cr.fidelitas.playerone_maven.servicios;
import ac.cr.fidelitas.playerone_maven.dao.VentaDAO;
import java.sql.SQLException;
import java.util.Map;

public class VentaService {

    private final VentaDAO ventaDAO = new VentaDAO();

    public int registrarVenta(String clienteNombre,
            Map<Integer, Integer> productos) throws SQLException {

        if (clienteNombre == null || clienteNombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe indicar el nombre del cliente.");
        }

        if (clienteNombre.trim().length() > 120) {
            throw new IllegalArgumentException(
                    "El nombre del cliente no puede superar los 120 caracteres.");
        }

        if (productos == null || productos.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe agregar al menos un producto a la venta.");
        }

        for (Map.Entry<Integer, Integer> entry : productos.entrySet()) {

            if (entry.getKey() == null || entry.getKey() <= 0) {
                throw new IllegalArgumentException(
                        "Seleccione un producto válido.");
            }

            if (entry.getValue() == null || entry.getValue() <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad de cada producto debe ser mayor que cero.");
            }
        }

        return ventaDAO.registrarVenta(
                clienteNombre.trim(), productos);
    }
}
