
package ac.cr.fidelitas.playerone_maven.formularios;

import ac.cr.fidelitas.playerone_maven.dominio.Categoria;
import ac.cr.fidelitas.playerone_maven.servicios.CategoriaServicio;
import java.util.List;
import java.util.concurrent.ExecutionException;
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

    private JButton btnBuscar;
    private JButton btnRegistrar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private int idSeleccionado = 0;
    private boolean trabajando = false;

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

        btnBuscar = new JButton("Buscar");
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

        btnRegistrar = new JButton("Registrar");
        btnActualizar = new JButton("Modificar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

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

    private void cambiarEstadoBotones(boolean habilitados) {
        btnBuscar.setEnabled(habilitados);
        btnRegistrar.setEnabled(habilitados);
        btnActualizar.setEnabled(habilitados);
        btnEliminar.setEnabled(habilitados);
        btnLimpiar.setEnabled(habilitados);
    }

    private void cargarCategorias() {

        if (trabajando) {
            return;
        }

        trabajando = true;
        cambiarEstadoBotones(false);

        SwingWorker<List<Categoria>, Void> trabajador =
                new SwingWorker<List<Categoria>, Void>() {

            @Override
            protected List<Categoria> doInBackground() throws Exception {
                return servicio.listarOBuscar(txtBuscar.getText());
            }

            @Override
            protected void done() {
                try {
                    List<Categoria> categorias = get();

                    modelo.setRowCount(0);

                    for (Categoria c : categorias) {
                        modelo.addRow(new Object[]{
                            c.getIdCategoria(),
                            c.getNombre(),
                            c.getDescripcion(),
                            c.isActivo() ? "Sí" : "No"
                        });
                    }

                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    ex.printStackTrace();

                    JOptionPane.showMessageDialog(
                            FrmCategorias.this,
                            "No fue posible cargar las categorías"
                    );

                } catch (ExecutionException ex) {
                    ex.getCause().printStackTrace();

                    JOptionPane.showMessageDialog(
                            FrmCategorias.this,
                            "No fue posible cargar las categorías"
                    );

                } finally {
                    trabajando = false;
                    cambiarEstadoBotones(true);
                }
            }
        };

        trabajador.execute();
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

    private void mostrarError(Exception ex) {
        Throwable causa = ex;

        if (ex instanceof ExecutionException && ex.getCause() != null) {
            causa = ex.getCause();
        }

        String mensaje = causa.getMessage();

        if (mensaje == null || mensaje.trim().isEmpty()) {
            mensaje = "No fue posible realizar la operación.";
        }

        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void ejecutarOperacion(
            String mensajeExito,
            RunnableOperacion operacion,
            boolean limpiarDespues) {

        if (trabajando) {
            return;
        }

        trabajando = true;
        cambiarEstadoBotones(false);

        SwingWorker<Void, Void> trabajador =
                new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {
                operacion.ejecutar();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();

                    JOptionPane.showMessageDialog(
                            FrmCategorias.this,
                            mensajeExito
                    );

                    if (limpiarDespues) {
                        limpiar();
                    }

                    cargarCategorias();

                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    mostrarError(ex);

                } catch (ExecutionException ex) {
                    mostrarError(ex);

                } finally {
                    trabajando = false;
                    cambiarEstadoBotones(true);
                }
            }
        };

        trabajador.execute();
    }

    private void registrar() {
        ejecutarOperacion(
                "Categoría registrada correctamente.",
                () -> servicio.insertar(obtenerDatos()),
                true
        );
    }

    private void actualizar() {
        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una categoría de la tabla."
            );
            return;
        }

        ejecutarOperacion(
                "Categoría actualizada correctamente.",
                () -> {
                    Categoria c = obtenerDatos();
                    c.setIdCategoria(idSeleccionado);
                    servicio.actualizar(c);
                },
                true
        );
    }

    private void eliminar() {
        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Seleccione una categoría de la tabla."
            );
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar esta categoría?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion == JOptionPane.YES_OPTION) {
            int id = idSeleccionado;

            ejecutarOperacion(
                    "Categoría eliminada correctamente.",
                    () -> servicio.eliminar(id),
                    true
            );
        }
    }

    private void limpiar() {
        idSeleccionado = 0;
        tabla.clearSelection();
        txtNombre.setText("");
        txtDescripcion.setText("");
        chkActivo.setSelected(true);
    }

    @FunctionalInterface
    private interface RunnableOperacion {
        void ejecutar() throws Exception;
    }
}
