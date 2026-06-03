package vista;

import controlador.PersonaControlador;
import modelo.Persona;
import util.ExportadorReporte;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

/**
 * VISTA - VentanaPrincipal
 * Interfaz gráfica Swing con pestañas CRUD y Reportes.
 * Arquitectura MVC - Capa Vista
 *
 * Ejecutar esta clase como "Main Class" en NetBeans.
 */
public class VentanaPrincipal extends JFrame {

    // ── Controlador ────────────────────────────────────────
    private final PersonaControlador ctrl = new PersonaControlador();

    // ── Colores corporativos ───────────────────────────────
    private static final Color AZUL_OSC = new Color(26,  60, 110);
    private static final Color AZUL_MED = new Color(41,  98, 175);
    private static final Color VERDE    = new Color(39, 174,  96);
    private static final Color ROJO     = new Color(192,  57,  43);
    private static final Color GRIS_CLR = new Color(245, 246, 250);
    private static final Color BLANCO   = Color.WHITE;

    // ── Tabla principal ────────────────────────────────────
    private DefaultTableModel modeloTabla;
    private JTable tabla;
    private JTextField txtBuscar;

    // ── Campos del formulario ──────────────────────────────
    private JTextField txtNombre, txtApellido1, txtApellido2;
    private JTextField txtCedula, txtFechaNac, txtEmail;
    private JTextField txtTelefono, txtDireccion, txtCiudad, txtDepto;
    private JComboBox<String> cmbGenero;
    private JLabel lblEstadoConexion;
    private int idSeleccionado = -1;

    // ═══════════════════════════════════════════════════════
    public VentanaPrincipal() {
        initUI();
        verificarConexion();
        cargarTabla();
    }

    // ── Construcción UI ────────────────────────────────────
    private void initUI() {
        setTitle("Sistema de Gestión de Personas — MVC Java + Oracle");
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));

        // Intentar Look & Feel del sistema
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        JPanel raiz = new JPanel(new BorderLayout(0, 0));
        raiz.setBackground(GRIS_CLR);
        raiz.add(crearHeader(),        BorderLayout.NORTH);
        raiz.add(crearCuerpo(),        BorderLayout.CENTER);
        raiz.add(crearStatusBar(),     BorderLayout.SOUTH);
        add(raiz);
    }

    // ── Header ─────────────────────────────────────────────
    private JPanel crearHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(AZUL_OSC);
        p.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel titulo = new JLabel("👤  Gestión de Personas");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(BLANCO);
        p.add(titulo, BorderLayout.WEST);

        lblEstadoConexion = new JLabel("⬤  Sin conexión");
        lblEstadoConexion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEstadoConexion.setForeground(new Color(255,200,100));
        p.add(lblEstadoConexion, BorderLayout.EAST);
        return p;
    }

    // ── Cuerpo con pestañas ────────────────────────────────
    private JTabbedPane crearCuerpo() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("📋  Personas",  crearPanelPersonas());
        tabs.addTab("📊  Reporte",   crearPanelReporte());
        return tabs;
    }

    // ── Panel Personas (CRUD) ──────────────────────────────
    private JSplitPane crearPanelPersonas() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                          crearPanelTabla(), crearPanelFormulario());
        split.setDividerLocation(620);
        split.setResizeWeight(0.6);
        split.setBorder(null);
        return split;
    }

    // ── Panel Tabla + Búsqueda ─────────────────────────────
    private JPanel crearPanelTabla() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(GRIS_CLR);
        p.setBorder(new EmptyBorder(12, 12, 12, 6));

        // Barra de búsqueda
        JPanel barBuscar = new JPanel(new BorderLayout(6, 0));
        barBuscar.setBackground(GRIS_CLR);
        txtBuscar = nuevoCampo("Buscar por nombre, apellido o cédula...");
        JButton btnBuscar  = boton("Buscar",  AZUL_MED, BLANCO);
        JButton btnRefresh = boton("↻ Todo",  GRIS_CLR, AZUL_OSC);
        btnBuscar.addActionListener(e -> buscar());
        btnRefresh.addActionListener(e -> { txtBuscar.setText(""); cargarTabla(); });
        barBuscar.add(txtBuscar,  BorderLayout.CENTER);
        barBuscar.add(btnBuscar,  BorderLayout.EAST);
        barBuscar.add(btnRefresh, BorderLayout.WEST);
        p.add(barBuscar, BorderLayout.NORTH);

        // Tabla
        String[] cols = {"ID","Nombre Completo","Cédula","Edad","Género","Ciudad","Estado"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setRowHeight(28);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(AZUL_OSC);
        tabla.getTableHeader().setForeground(BLANCO);
        tabla.setSelectionBackground(new Color(200, 220, 255));
        tabla.setGridColor(new Color(220, 220, 230));
        tabla.setColumnSelectionAllowed(false);
        // Ocultar columna ID
        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setMaxWidth(0);
        tabla.getColumnModel().getColumn(0).setWidth(0);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarEnFormulario();
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200,200,210)));
        p.add(scroll, BorderLayout.CENTER);

        // Botones eliminar
        JButton btnElim = boton("🗑  Eliminar seleccionado", ROJO, BLANCO);
        btnElim.addActionListener(e -> eliminarSeleccionado());
        p.add(btnElim, BorderLayout.SOUTH);

        return p;
    }

    // ── Panel Formulario ───────────────────────────────────
    private JPanel crearPanelFormulario() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(BLANCO);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200,200,210)),
            new EmptyBorder(16, 16, 16, 16)));

        JLabel tit = new JLabel("Datos Personales");
        tit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tit.setForeground(AZUL_OSC);
        tit.setBorder(new EmptyBorder(0,0,10,0));
        p.add(tit, BorderLayout.NORTH);

        // Campos
        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 8));
        grid.setBackground(BLANCO);

        txtNombre    = nuevoCampo("Nombre");
        txtApellido1 = nuevoCampo("Primer apellido");
        txtApellido2 = nuevoCampo("Segundo apellido (opcional)");
        txtCedula    = nuevoCampo("Cédula (solo números)");
        txtFechaNac  = nuevoCampo("dd/MM/yyyy");
        cmbGenero    = new JComboBox<>(new String[]{"M","F","O"});
        txtEmail     = nuevoCampo("correo@ejemplo.com");
        txtTelefono  = nuevoCampo("Teléfono");
        txtDireccion = nuevoCampo("Dirección");
        txtCiudad    = nuevoCampo("Ciudad");
        txtDepto     = nuevoCampo("Departamento");

        grid.add(label("Nombre *"));        grid.add(txtNombre);
        grid.add(label("Primer apellido *")); grid.add(txtApellido1);
        grid.add(label("Segundo apellido")); grid.add(txtApellido2);
        grid.add(label("Cédula *"));        grid.add(txtCedula);
        grid.add(label("Fecha nacimiento *")); grid.add(txtFechaNac);
        grid.add(label("Género"));          grid.add(cmbGenero);
        grid.add(label("Email"));           grid.add(txtEmail);
        grid.add(label("Teléfono"));        grid.add(txtTelefono);
        grid.add(label("Dirección"));       grid.add(txtDireccion);
        grid.add(label("Ciudad"));          grid.add(txtCiudad);
        grid.add(label("Departamento"));    grid.add(txtDepto);
        p.add(grid, BorderLayout.CENTER);

        // Botones
        JPanel bots = new JPanel(new GridLayout(1, 3, 8, 0));
        bots.setBackground(BLANCO);
        JButton btnGuardar = boton("💾  Guardar",  VERDE,    BLANCO);
        JButton btnLimpiar = boton("🧹  Limpiar",  GRIS_CLR, AZUL_OSC);
        JButton btnNuevo   = boton("➕  Nuevo",    AZUL_MED, BLANCO);
        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnNuevo.addActionListener(e -> { limpiarFormulario(); idSeleccionado = -1; });
        bots.add(btnNuevo); bots.add(btnGuardar); bots.add(btnLimpiar);
        p.add(bots, BorderLayout.SOUTH);
        return p;
    }

    // ── Panel Reporte ──────────────────────────────────────
    private JPanel crearPanelReporte() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(GRIS_CLR);
        p.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel tit = new JLabel("📊  Reporte desde Vista SQL (vw_reporte_personas)");
        tit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        tit.setForeground(AZUL_OSC);
        p.add(tit, BorderLayout.NORTH);

        // Tabla reporte
        String[] cols = {"Nombre Completo","Cédula","F. Nac.","Edad",
                         "Género","Email","Teléfono","Ciudad","Departamento","Estado","F. Registro"};
        DefaultTableModel mRep = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tabRep = new JTable(mRep);
        tabRep.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabRep.setRowHeight(26);
        tabRep.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tabRep.getTableHeader().setBackground(AZUL_OSC);
        tabRep.getTableHeader().setForeground(BLANCO);
        tabRep.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane scroll = new JScrollPane(tabRep);
        p.add(scroll, BorderLayout.CENTER);

        // Botones exportar
        JPanel bots = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bots.setBackground(GRIS_CLR);
        JButton btnCargar   = boton("🔄  Cargar / Actualizar",  AZUL_MED, BLANCO);
        JButton btnExportCSV  = boton("⬇  Exportar CSV",  VERDE,    BLANCO);
        JButton btnExportHTML = boton("🌐  Exportar HTML", AZUL_OSC, BLANCO);

        btnCargar.addActionListener(e -> {
            mRep.setRowCount(0);
            List<Object[]> datos = ctrl.obtenerReporte();
            datos.forEach(mRep::addRow);
            JOptionPane.showMessageDialog(this, datos.size() + " registros cargados.", "Reporte",
                                          JOptionPane.INFORMATION_MESSAGE);
        });

        btnExportCSV.addActionListener(e -> {
            if (mRep.getRowCount() == 0) { btnCargar.doClick(); }
            String ruta = elegirRutaGuardar("reporte_personas.csv");
            if (ruta != null) {
                String msg = ExportadorReporte.exportarCSV(ctrl.obtenerReporte(), ruta);
                JOptionPane.showMessageDialog(this, msg);
            }
        });

        btnExportHTML.addActionListener(e -> {
            String ruta = elegirRutaGuardar("reporte_personas.html");
            if (ruta != null) {
                String msg = ExportadorReporte.exportarHTML(ctrl.obtenerReporte(), ruta);
                JOptionPane.showMessageDialog(this, msg);
                // Abrir en navegador
                try { Desktop.getDesktop().browse(new File(ruta).toURI()); } catch (Exception ex) {}
            }
        });

        bots.add(btnCargar); bots.add(btnExportCSV); bots.add(btnExportHTML);
        p.add(bots, BorderLayout.SOUTH);
        return p;
    }

    // ── Status Bar ─────────────────────────────────────────
    private JPanel crearStatusBar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        p.setBackground(new Color(230, 232, 240));
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200,200,210)));
        JLabel lbl = new JLabel("Sistema de Gestión de Personas  |  Arquitectura MVC  |  Java + Oracle");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(new Color(100, 100, 120));
        p.add(lbl);
        return p;
    }

    // ── Lógica de UI ───────────────────────────────────────

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Persona> lista = ctrl.listarTodos();
        for (Persona p : lista) {
            modeloTabla.addRow(new Object[]{
                p.getIdPersona(),
                p.getNombreCompleto(),
                p.getCedula(),
                p.getEdad(),
                p.getGeneroDescripcion(),
                p.getCiudad(),
                "Activo"
            });
        }
    }

    private void buscar() {
        String term = txtBuscar.getText().trim();
        modeloTabla.setRowCount(0);
        ctrl.buscar(term).forEach(p -> modeloTabla.addRow(new Object[]{
            p.getIdPersona(), p.getNombreCompleto(), p.getCedula(),
            p.getEdad(), p.getGeneroDescripcion(), p.getCiudad(), "Activo"
        }));
    }

    private void cargarEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        Persona p = ctrl.buscarPorId(idSeleccionado);
        if (p == null) return;
        txtNombre.setText(p.getNombre());
        txtApellido1.setText(p.getApellido1());
        txtApellido2.setText(p.getApellido2() == null ? "" : p.getApellido2());
        txtCedula.setText(p.getCedula());
        txtFechaNac.setText(p.getFechaNacFormateada());
        cmbGenero.setSelectedItem(p.getGenero());
        txtEmail.setText(p.getEmail() == null ? "" : p.getEmail());
        txtTelefono.setText(p.getTelefono() == null ? "" : p.getTelefono());
        txtDireccion.setText(p.getDireccion() == null ? "" : p.getDireccion());
        txtCiudad.setText(p.getCiudad() == null ? "" : p.getCiudad());
        txtDepto.setText(p.getDepartamento() == null ? "" : p.getDepartamento());
    }

    private void guardar() {
        String genero = (String) cmbGenero.getSelectedItem();
        String error;
        if (idSeleccionado < 0) {
            error = ctrl.registrar(txtNombre.getText(), txtApellido1.getText(),
                    txtApellido2.getText(), txtCedula.getText(),
                    txtFechaNac.getText(), genero, txtEmail.getText(),
                    txtTelefono.getText(), txtDireccion.getText(),
                    txtCiudad.getText(), txtDepto.getText());
        } else {
            error = ctrl.actualizar(idSeleccionado, txtNombre.getText(), txtApellido1.getText(),
                    txtApellido2.getText(), txtCedula.getText(),
                    txtFechaNac.getText(), genero, txtEmail.getText(),
                    txtTelefono.getText(), txtDireccion.getText(),
                    txtCiudad.getText(), txtDepto.getText());
        }
        if (error != null) {
            JOptionPane.showMessageDialog(this, error, "Validación", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "✔  Registro guardado exitosamente.", "Éxito",
                                          JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla();
        }
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona una persona."); return; }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        int ok = JOptionPane.showConfirmDialog(this,
                "¿Deseas eliminar este registro?", "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            String err = ctrl.eliminar(id);
            if (err == null) { limpiarFormulario(); cargarTabla(); }
            else JOptionPane.showMessageDialog(this, err, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        for (JTextField tf : new JTextField[]{txtNombre,txtApellido1,txtApellido2,
                txtCedula,txtFechaNac,txtEmail,txtTelefono,txtDireccion,txtCiudad,txtDepto})
            tf.setText("");
        cmbGenero.setSelectedIndex(0);
        tabla.clearSelection();
    }

    private String elegirRutaGuardar(String nombreSugerido) {
        JFileChooser fc = new JFileChooser(ExportadorReporte.rutaEscritorio());
        fc.setSelectedFile(new File(nombreSugerido));
        return fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION
               ? fc.getSelectedFile().getAbsolutePath() : null;
    }

    private void verificarConexion() {
        if (ctrl.verificarConexion()) {
            lblEstadoConexion.setText("⬤  Conectado a Oracle");
            lblEstadoConexion.setForeground(new Color(100, 255, 150));
        } else {
            lblEstadoConexion.setText("⬤  Sin conexión — revisar ConexionDB.java");
            lblEstadoConexion.setForeground(new Color(255, 120, 80));
        }
    }

    // ── Helpers UI ─────────────────────────────────────────
    private JLabel label(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }
    private JTextField nuevoCampo(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.putClientProperty("JTextField.placeholderText", placeholder);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 190, 210)),
            new EmptyBorder(4, 8, 4, 8)));
        return tf;
    }
    private JButton boton(String txt, Color bg, Color fg) {
        JButton b = new JButton(txt);
        b.setBackground(bg); b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        return b;
    }

    // ── Main ───────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
