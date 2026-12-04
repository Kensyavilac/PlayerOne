/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package ac.cr.fidelitas.playerone_maven;
import ac.cr.fidelitas.playerone_maven.formularios.FrmLogin;
import javax.swing.SwingUtilities;

public class PlayerOne_Maven {

    public static void main(String[] args) {
        
         SwingUtilities.invokeLater(() -> {
            new FrmLogin().setVisible(true);
        });

    }
}
