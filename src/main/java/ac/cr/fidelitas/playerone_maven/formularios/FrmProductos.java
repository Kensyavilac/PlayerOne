/*
- Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
- Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package ac.cr.fidelitas.playerone_maven.formularios;

import ac.cr.fidelitas.playerone_maven.dominio.Producto;
import ac.cr.fidelitas.playerone_maven.dominio.Categoria;
import ac.cr.fidelitas.playerone_maven.excepciones.CodigoDuplicadoException;
import ac.cr.fidelitas.playerone_maven.servicios.ProductoServicio;
import ac.cr.fidelitas.playerone_maven.servicios.CategoriaServicio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class FrmProductos extends JFrame {

    private final ProductoServicio productoServicio =
            new ProductoServicio();

    private final CategoriaServicio categoriaServicio =
            new CategoriaServicio();

    private JTable tabla;
    private DefaultTableModel modelo;

    private JTextField txtBuscar;
    private JTextField txtCodigo;
    private JTextField txtNombre;
    private JTextField txtPrecio;
    private JTextField txtStock;

    private JComboBox<Categoria> cmbCategoria;
    private JCheckBox chkActivo;

    private JButton btnBuscar;
    private JButton btnRegistrar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    private int idSeleccionado = 0;

    public FrmProductos() {
        setTitle("Administración de productos - PlayerOne");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        construirInterfaz();
        cargarCategorias();
        cargarProductos();
    }

    private void construirInterfaz() {

        setLayout(new BorderLayout(10, 10));

        // Búsqueda
        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        panelBuscar.add(new JLabel("Buscar producto:"));

        txtBuscar = new JTextField(25);
        panelBuscar.add(txtBuscar);

        btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> cargarProductos());

        panelBuscar.add(btnBuscar);

        add(panelBuscar, BorderLayout.NORTH);

        // Tabla
        modelo = new DefaultTableModel(
                new String[]{
                    "ID", "Código", "Nombre", "Precio",
                    "Stock", "Categoría", "Activo"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarProducto();
            }
        });

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Formulario
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));

        campos.add(new JLabel("Código:"));
        txtCodigo = new JTextField();
        campos.add(txtCodigo);

        campos.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        campos.add(txtNombre);

        campos.add(new JLabel("Precio:"));
        txtPrecio = new JTextField();
        campos.add(txtPrecio);

        campos.add(new JLabel("Stock:"));
        txtStock = new JTextField();
        campos.add(txtStock);

        campos.add(new JLabel("Categoría:"));
        cmbCategoria = new JComboBox<>();
        campos.add(cmbCategoria);

        campos.add(new JLabel("Estado:"));
        chkActivo = new JCheckBox("Producto activo", true);
        campos.add(chkActivo);

        panelInferior.add(campos, BorderLayout.CENTER);

        // Botones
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

        panelInferior.add(botones, BorderLayout.SOUTH);

        add(panelInferior, BorderLayout.SOUTH);
    }

    private void cargarCategorias() {
        cmbCategoria.setEnabled(false);

        SwingWorker<List<Categoria>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Categoria> doInBackground() throws Exception {
                return categoriaServicio.listarOBuscar("");
            }

            @Override
            protected void done() {
                try {
                    List<Categoria> categorias = get();
                    cmbCategoria.removeAllItems();
                    for (Categoria categoria : categorias) {
                        if (categoria.isActivo()) {
                            cmbCategoria.addItem(categoria);
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                            FrmProductos.this,
                            "No fue posible cargar las categorías",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    cmbCategoria.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void cargarProductos() {
        final String filtro = txtBuscar.getText();
        btnBuscar.setEnabled(false);

        SwingWorker<List<Producto>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Producto> doInBackground() throws Exception {
                return productoServicio.listarOBuscar(filtro);
            }

            @Override
            protected void done() {
                try {
                    List<Producto> productos = get();
                    modelo.setRowCount(0);
                    for (Producto p : productos) {
                        modelo.addRow(new Object[]{
                            p.getIdProducto(),
                            p.getCodigo(),
                            p.getNombre(),
                            p.getPrecio(),
                            p.getStock(),
                            p.getNombreCategoria(),
                            p.isActivo() ? "Sí" : "No"
                        });
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                            FrmProductos.this,
                            "No fue posible cargar los productos",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    btnBuscar.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void seleccionarProducto() {

        int fila = tabla.getSelectedRow();

        if (fila >= 0) {

            idSeleccionado = (int) modelo.getValueAt(fila, 0);

            txtCodigo.setText(
                    String.valueOf(modelo.getValueAt(fila, 1)));

            txtNombre.setText(
                    String.valueOf(modelo.getValueAt(fila, 2)));

            txtPrecio.setText(
                    String.valueOf(modelo.getValueAt(fila, 3)));

            txtStock.setText(
                    String.valueOf(modelo.getValueAt(fila, 4)));

            String nombreCategoria =
                    String.valueOf(modelo.getValueAt(fila, 5));

            for (int i = 0; i < cmbCategoria.getItemCount(); i++) {

                Categoria categoria = cmbCategoria.getItemAt(i);

                if (categoria.getNombre().equals(nombreCategoria)) {
                    cmbCategoria.setSelectedIndex(i);
                    break;
                }
            }

            chkActivo.setSelected(
                    "Sí".equals(modelo.getValueAt(fila, 6)));
        }
    }

    private Producto obtenerDatos() {

        Producto p = new Producto();

        p.setCodigo(txtCodigo.getText());
        p.setNombre(txtNombre.getText());

        try {
            p.setPrecio(Double.parseDouble(
                    txtPrecio.getText().trim().replace(",", ".")));

            p.setStock(Integer.parseInt(
                    txtStock.getText().trim()));

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Ingrese un precio y un stock válidos.");
        }

        Categoria categoria =
                (Categoria) cmbCategoria.getSelectedItem();

        if (categoria == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una categoría.");
        }

        p.setIdCategoria(categoria.getIdCategoria());
        p.setActivo(chkActivo.isSelected());

        return p;
    }

    private void registrar() {
        final Producto nuevoProducto;
        try {
            nuevoProducto = obtenerDatos();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        btnRegistrar.setEnabled(false);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                productoServicio.insertar(nuevoProducto);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(
                            FrmProductos.this,
                            "Producto registrado correctamente.",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    limpiar();
                    cargarProductos();
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    if (causa instanceof CodigoDuplicadoException) {
                        JOptionPane.showMessageDialog(
                                FrmProductos.this,
                                causa.getMessage(),
                                "Código duplicado",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else if (causa != null) {
                        causa.printStackTrace();
                        JOptionPane.showMessageDialog(
                                FrmProductos.this,
                                causa.getMessage() != null ? causa.getMessage() : "No fue posible registrar el producto.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                            FrmProductos.this,
                            "No fue posible registrar el producto.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    btnRegistrar.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void actualizar() {

        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un producto de la tabla.");
            return;
        }

        final Producto productoEditado;
        try {
            productoEditado = obtenerDatos();
            productoEditado.setIdProducto(idSeleccionado);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validación",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        btnActualizar.setEnabled(false);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                productoServicio.actualizar(productoEditado);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(
                            FrmProductos.this,
                            "Producto actualizado correctamente.",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    limpiar();
                    cargarProductos();
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    if (causa instanceof CodigoDuplicadoException) {
                        JOptionPane.showMessageDialog(
                                FrmProductos.this,
                                causa.getMessage(),
                                "Código duplicado",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else if (causa != null) {
                        causa.printStackTrace();
                        JOptionPane.showMessageDialog(
                                FrmProductos.this,
                                causa.getMessage() != null ? causa.getMessage() : "No fue posible actualizar el producto.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(
                            FrmProductos.this,
                            "No fue posible actualizar el producto.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    btnActualizar.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void eliminar() {

        if (idSeleccionado <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un producto de la tabla.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar este producto?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            final int idAEliminar = idSeleccionado;
            btnEliminar.setEnabled(false);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    productoServicio.eliminar(idAEliminar);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        JOptionPane.showMessageDialog(
                                FrmProductos.this,
                                "Producto eliminado correctamente.",
                                "Éxito",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        limpiar();
                        cargarProductos();
                    } catch (ExecutionException ex) {
                        Throwable causa = ex.getCause();
                        if (causa != null) {
                            causa.printStackTrace();
                            JOptionPane.showMessageDialog(
                                    FrmProductos.this,
                                    causa.getMessage() != null ? causa.getMessage() : "No fue posible eliminar el producto.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(
                                FrmProductos.this,
                                "No fue posible eliminar el producto.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    } finally {
                        btnEliminar.setEnabled(true);
                    }
                }
            };

            worker.execute();
        }
    }

    private void limpiar() {

        idSeleccionado = 0;

        tabla.clearSelection();

        txtCodigo.setText("");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");

        if (cmbCategoria.getItemCount() > 0) {
            cmbCategoria.setSelectedIndex(0);
        }

        chkActivo.setSelected(true);
    }
}