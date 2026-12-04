/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package ac.cr.fidelitas.playerone_maven.formularios;

import ac.cr.fidelitas.playerone_maven.dominio.Categoria;
import ac.cr.fidelitas.playerone_maven.servicios.CategoriaServicio;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FrmCategorias extends JFrame {

    private final CategoriaServicio servicio = new CategoriaServicio();

    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtBuscar;
    private JTextField txtNombre;
    private JTextArea txtDescripcion;
    private JCheckBox chkActivo;

    private int idSeleccionado = 0;

    public FrmCategorias() {
        setTitle("Administración de categorías - PlayerOne");
        setSize(750, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        construirInterfaz();
        cargarCategorias();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(10, 10));

        JPanel superior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        superior.add(new JLabel("Buscar:"));

        txtBuscar = new JTextField(20);
        superior.add(txtBuscar);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> cargarCategorias());
        superior.add(btnBuscar);

        add(superior, BorderLayout.NORTH);

        modelo = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Descripción", "Activo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarCategoria();
            }
        });

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel inferior = new JPanel(new BorderLayout(5, 5));

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));

        campos.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        campos.add(txtNombre);

        campos.add(new JLabel("Descripción:"));
        txtDescripcion = new JTextArea(3, 20);
        campos.add(new JScrollPane(txtDescripcion));

        campos.add(new JLabel("Estado:"));
        chkActivo = new JCheckBox("Categoría activa", true);
        campos.add(chkActivo);

        inferior.add(campos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout());

        JButton btnRegistrar = new JButton("Registrar");
        JButton btnActualizar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar");

        btnRegistrar.addActionListener(e -> registrar());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiar());

        botones.add(btnRegistrar);
        botones.add(btnActualizar);
        botones.add(btnEliminar);
        botones.add(btnLimpiar);

        inferior.add(botones, BorderLayout.SOUTH);

        add(inferior, BorderLayout.SOUTH);
    }

    private void cargarCategorias() {
        try {
            modelo.setRowCount(0);

            List<Categoria> categorias =
                    servicio.listarOBuscar(txtBuscar.getText());

            for (Categoria c : categorias) {
                modelo.addRow(new Object[]{
                    c.getIdCategoria(),
                    c.getNombre(),
                    c.getDescripcion(),
                    c.isActivo() ? "Sí" : "No"
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar categorías: " + e.getMessage());
        }
    }

    private void seleccionarCategoria() {
        int fila = tabla.getSelectedRow();

        if (fila >= 0) {
            idSeleccionado = (int) modelo.getValueAt(fila, 0);
            txtNombre.setText(
                    String.valueOf(modelo.getValueAt(fila, 1)));

            Object descripcion = modelo.getValueAt(fila, 2);
            txtDescripcion.setText(
                    descripcion == null ? "" : descripcion.toString());

            chkActivo.setSelected(
                    "Sí".equals(modelo.getValueAt(fila, 3)));
        }
    }

    private Categoria obtenerDatos() {
        Categoria c = new Categoria();
        c.setNombre(txtNombre.getText());
        c.setDescripcion(txtDescripcion.getText());
        c.setActivo(chkActivo.isSelected());
        return c;
    }

    private void registrar() {
        try {
            servicio.insertar(obtenerDatos());
            JOptionPane.showMessageDialog(this,
                    "Categoría registrada correctamente.");
            limpiar();
            cargarCategorias();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizar() {
        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una categoría de la tabla.");
            return;
        }

        try {
            Categoria c = obtenerDatos();
            c.setIdCategoria(idSeleccionado);

            servicio.actualizar(c);

            JOptionPane.showMessageDialog(this,
                    "Categoría actualizada correctamente.");

            limpiar();
            cargarCategorias();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminar() {
        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una categoría de la tabla.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar esta categoría?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                servicio.eliminar(idSeleccionado);

                JOptionPane.showMessageDialog(this,
                        "Categoría eliminada correctamente.");

                limpiar();
                cargarCategorias();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        e.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiar() {
        idSeleccionado = 0;
        tabla.clearSelection();
        txtNombre.setText("");
        txtDescripcion.setText("");
        chkActivo.setSelected(true);
    }
}
