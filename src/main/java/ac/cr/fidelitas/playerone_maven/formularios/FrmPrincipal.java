
package ac.cr.fidelitas.playerone_maven.formularios;

import ac.cr.fidelitas.playerone_maven.dominio.Usuario;
import javax.swing.*;
import java.awt.*;

public class FrmPrincipal extends JFrame {

    private Usuario usuario;

    public FrmPrincipal(Usuario usuario) {

        this.usuario = usuario;

        setTitle("PlayerOne - Sistema");
        setSize(600, 580);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JLabel lblTitulo = new JLabel("Bienvenido a PlayerOne");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel lblNombre = new JLabel(
                "Usuario: " + usuario.getNombre());

        JLabel lblRol = new JLabel(
                "Rol: " + usuario.getRol());
        
        boolean esAdmin = "ADMIN".equalsIgnoreCase(usuario.getRol());

        JButton btnVentas = new JButton(
            esAdmin ? "Registrar venta" : "Realizar compra");
        JButton btnCerrarSesion = new JButton("Cerrar sesión");
        JButton btnBitacora = new JButton("Bitácora de accesos");
        JButton btnUsuarios = new JButton("Administración de usuarios");
        JButton btnCategorias = new JButton("Administración de categorías");
        JButton btnProductos = new JButton("Administración de productos");


        btnBitacora.setVisible(esAdmin);
        btnUsuarios.setVisible(esAdmin);
        btnCategorias.setVisible(esAdmin);
        btnProductos.setVisible(esAdmin);

        btnVentas.addActionListener(e ->
                new FrmVentas(usuario).setVisible(true));

        btnCerrarSesion.addActionListener(e -> {
            new FrmLogin().setVisible(true);
            dispose();
        });

        btnBitacora.addActionListener(e ->
                new FrmBitacora().setVisible(true));

        btnUsuarios.addActionListener(e ->
                new FrmUsuarios(usuario).setVisible(true));

        btnCategorias.addActionListener(e ->
                new FrmCategorias().setVisible(true));

        btnProductos.addActionListener(e ->
                new FrmProductos().setVisible(true));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(
                BorderFactory.createEmptyBorder(40, 50, 40, 50));

        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblRol.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnVentas.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBitacora.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnUsuarios.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCategorias.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnProductos.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCerrarSesion.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblTitulo);
        panel.add(Box.createVerticalStrut(25));
        panel.add(lblNombre);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblRol);
        panel.add(Box.createVerticalStrut(30));

        panel.add(btnVentas);
        panel.add(Box.createVerticalStrut(12));
        panel.add(btnBitacora);
        panel.add(Box.createVerticalStrut(12));
        panel.add(btnUsuarios);
        panel.add(Box.createVerticalStrut(12));
        panel.add(btnCategorias);
        panel.add(Box.createVerticalStrut(12));
        panel.add(btnProductos);
        panel.add(Box.createVerticalStrut(25));
        panel.add(btnCerrarSesion);

        add(panel);
    }
}
