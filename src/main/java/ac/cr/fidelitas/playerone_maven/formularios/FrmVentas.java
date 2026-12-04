
package ac.cr.fidelitas.playerone_maven.formularios;

import ac.cr.fidelitas.playerone_maven.dominio.Producto;
import ac.cr.fidelitas.playerone_maven.dominio.Usuario;
import ac.cr.fidelitas.playerone_maven.servicios.ProductoServicio;
import ac.cr.fidelitas.playerone_maven.servicios.VentaService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FrmVentas extends JFrame {

    private final ProductoServicio productoServicio =
            new ProductoServicio();

    private final VentaService ventaService =
            new VentaService();

    private Usuario usuario;
    private boolean esAdmin;

    private JComboBox<Producto> cmbProductos;
    private JTextField txtCliente;
    private JSpinner spnCantidad;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel lblTotal;

    private JButton btnAgregar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnFinalizar;

    private final Map<Integer, Integer> carrito =
            new LinkedHashMap<>();

    private final Map<Integer, Producto> productosDisponibles =
            new LinkedHashMap<>();

    public FrmVentas(Usuario usuario) {

        this.usuario = usuario;

        this.esAdmin = usuario != null
                && "ADMIN".equalsIgnoreCase(usuario.getRol());

        setTitle(esAdmin
                ? "Registrar venta - PlayerOne"
                : "Mi tienda PlayerOne");

        setSize(900, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        inicializarComponentes();
        cargarProductos();
    }

    private void inicializarComponentes() {

        JPanel panelPrincipal =
                new JPanel(new BorderLayout(10, 10));

        panelPrincipal.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // PANEL SUPERIOR
        JPanel panelSuperior =
                new JPanel(new GridLayout(2, 2, 10, 10));

        JLabel lblCliente = new JLabel(
        esAdmin ? "Nombre del cliente:" : "Comprador:");

        txtCliente = new JTextField();

        if (esAdmin) {
            txtCliente.setEditable(true);
        } else {
            txtCliente.setText(
                    usuario != null ? usuario.getNombre() : "");
            txtCliente.setEditable(false);
        }

        panelSuperior.add(lblCliente);
        panelSuperior.add(txtCliente);

        panelSuperior.add(new JLabel("Producto:"));

        cmbProductos = new JComboBox<>();
        panelSuperior.add(cmbProductos);

        // PANEL PARA AGREGAR PRODUCTOS
        JPanel panelAgregar =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        panelAgregar.add(new JLabel("Cantidad:"));

        spnCantidad = new JSpinner(
                new SpinnerNumberModel(1, 1, 999, 1));

        panelAgregar.add(spnCantidad);

        btnAgregar = new JButton("Agregar al carrito");
        btnAgregar.addActionListener(
                e -> agregarProducto());

        panelAgregar.add(btnAgregar);

        // TABLA DEL CARRITO
        modelo = new DefaultTableModel(
                new Object[]{
                    "ID", "Producto", "Precio",
                    "Cantidad", "Subtotal"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.removeColumn(
                tabla.getColumnModel().getColumn(0));

        JScrollPane scroll = new JScrollPane(tabla);

        // PANEL INFERIOR
        JPanel panelInferior =
                new JPanel(new BorderLayout(10, 10));

        btnEliminar =
                new JButton("Eliminar seleccionado");

        btnEliminar.addActionListener(
                e -> eliminarProducto());

        btnLimpiar = new JButton("Limpiar carrito");

        btnLimpiar.addActionListener(
                e -> limpiarCarrito());

        JPanel panelBotones =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        lblTotal = new JLabel("Total: ₡0.00");

        lblTotal.setFont(
                new Font("Arial", Font.BOLD, 20));

        btnFinalizar = new JButton(
                esAdmin ? "Finalizar venta" : "Confirmar compra");

        btnFinalizar.addActionListener(
                e -> registrarVenta());

        JPanel panelFinal =
                new JPanel(new BorderLayout());

        panelFinal.add(lblTotal, BorderLayout.WEST);
        panelFinal.add(btnFinalizar, BorderLayout.EAST);

        panelInferior.add(panelBotones, BorderLayout.NORTH);
        panelInferior.add(panelFinal, BorderLayout.SOUTH);

        // ORGANIZAR VENTANA
        JPanel panelCentro =
                new JPanel(new BorderLayout(10, 10));

        panelCentro.add(panelAgregar, BorderLayout.NORTH);
        panelCentro.add(scroll, BorderLayout.CENTER);

        panelPrincipal.add(panelSuperior, BorderLayout.NORTH);
        panelPrincipal.add(panelCentro, BorderLayout.CENTER);
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);

        add(panelPrincipal);
    }

    private void cargarProductos() {
        SwingWorker<List<Producto>, Void> trabajador =
                new SwingWorker<List<Producto>, Void>() {
            @Override
            protected List<Producto> doInBackground() throws Exception {
                return productoServicio.listarOBuscar("");
            }

            @Override
            protected void done() {
                try {
                    List<Producto> lista = get();
                    cmbProductos.removeAllItems();
                    productosDisponibles.clear();

                    for (Producto producto : lista) {
                        if (producto.isActivo() && producto.getStock() > 0) {
                            cmbProductos.addItem(producto);
                            productosDisponibles.put(
                                    producto.getIdProducto(), producto);
                        }
                    }

                    if (cmbProductos.getItemCount() == 0) {
                        JOptionPane.showMessageDialog(FrmVentas.this,
                                "No hay productos activos con existencias disponibles.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(FrmVentas.this,
                            "No fue posible cargar los productos. Intente nuevamente.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        trabajador.execute();
    }

    private void agregarProducto() {

        Producto producto =
                (Producto) cmbProductos.getSelectedItem();

        if (producto == null) {

            JOptionPane.showMessageDialog(this,
                    "Seleccione un producto.");

            return;
        }

        int cantidad = (int) spnCantidad.getValue();

        int cantidadActual = carrito.getOrDefault(
                producto.getIdProducto(), 0);

        if (cantidadActual + cantidad > producto.getStock()) {

            JOptionPane.showMessageDialog(this,
                    "Stock insuficiente. Disponible: "
                    + (producto.getStock() - cantidadActual));

            return;
        }

        carrito.put(
                producto.getIdProducto(),
                cantidadActual + cantidad);

        actualizarTabla();

        spnCantidad.setValue(1);
    }

    private void eliminarProducto() {

        int fila = tabla.getSelectedRow();

        if (fila < 0) {

            JOptionPane.showMessageDialog(this,
                    "Seleccione un producto del carrito.");

            return;
        }

        int filaModelo =
                tabla.convertRowIndexToModel(fila);

        int idProducto =
                (int) modelo.getValueAt(filaModelo, 0);

        carrito.remove(idProducto);

        actualizarTabla();
    }

    private void limpiarCarrito() {

        if (carrito.isEmpty()) {
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar todos los productos del carrito?",
                "Limpiar carrito",
                JOptionPane.YES_NO_OPTION);

        if (respuesta == JOptionPane.YES_OPTION) {

            carrito.clear();
            actualizarTabla();
        }
    }

    private void actualizarTabla() {

        modelo.setRowCount(0);

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Integer, Integer> entrada
                : carrito.entrySet()) {

            Producto producto =
                    productosDisponibles.get(entrada.getKey());

            int cantidad = entrada.getValue();

            BigDecimal precio =
                    BigDecimal.valueOf(producto.getPrecio());

            BigDecimal subtotal = precio.multiply(
                    BigDecimal.valueOf(cantidad));

            total = total.add(subtotal);

            modelo.addRow(new Object[]{
                producto.getIdProducto(),
                producto.getNombre(),
                precio,
                cantidad,
                subtotal
            });
        }

        lblTotal.setText(
                "Total: ₡" + total.toPlainString());
    }

    private void registrarVenta() {

        String nombreCliente = txtCliente.getText().trim();

        if (nombreCliente.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Debe indicar el nombre del cliente.");

            return;
        }

        if (carrito.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Agregue al menos un producto al carrito.");

            return;
        }

        Map<Integer, Integer> productosVenta =
                new LinkedHashMap<>(carrito);

        String mensaje = esAdmin
                ? "¿Desea registrar esta venta?"
                : "¿Desea confirmar su compra?";

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                mensaje,
                "Confirmar operación",
                JOptionPane.YES_NO_OPTION);

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        bloquearControles(true);

        SwingWorker<Integer, Void> worker =
                new SwingWorker<Integer, Void>() {

            @Override
            protected Integer doInBackground()
                    throws Exception {

                return ventaService.registrarVenta(
                        nombreCliente,
                        productosVenta);
            }

            @Override
            protected void done() {

                try {

                    int idVenta = get();

                    JOptionPane.showMessageDialog(
                            FrmVentas.this,
                            (esAdmin
                                    ? "Venta registrada correctamente."
                                    : "¡Compra realizada correctamente!")
                            + "\nNúmero de operación: " + idVenta);

                    carrito.clear();

                    if (esAdmin) {
                        txtCliente.setText("");
                    }

                    actualizarTabla();
                    cargarProductos();

                } catch (Exception ex) {

                    Throwable causa = ex.getCause();

                    String mensajeError = causa != null
                            ? causa.getMessage()
                            : ex.getMessage();

                    JOptionPane.showMessageDialog(
                            FrmVentas.this,
                            mensajeError,
                            "Error en la operación",
                            JOptionPane.ERROR_MESSAGE);

                    cargarProductos();

                } finally {

                    bloquearControles(false);
                }
            }
        };

        worker.execute();
    }

    private void bloquearControles(boolean bloquear) {

        cmbProductos.setEnabled(!bloquear);
        spnCantidad.setEnabled(!bloquear);
        btnAgregar.setEnabled(!bloquear);
        btnEliminar.setEnabled(!bloquear);
        btnLimpiar.setEnabled(!bloquear);
        btnFinalizar.setEnabled(!bloquear);

        setCursor(bloquear
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor());
    }
}
