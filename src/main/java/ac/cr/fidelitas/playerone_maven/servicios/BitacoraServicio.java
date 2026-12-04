/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ac.cr.fidelitas.playerone_maven.servicios;
import ac.cr.fidelitas.playerone_maven.dao.BitacoraDAO;
import java.sql.SQLException;
import java.util.List;

public class BitacoraServicio {
    private final BitacoraDAO bitacoraDAO = new BitacoraDAO();

    public List<Object[]> listarAccesos() throws SQLException {
        return bitacoraDAO.listarAccesos();
    }
}
