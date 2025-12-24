package vista;

import modelo.ModeloCalendario;
import modelo.entidades.Actividad;
import com.toedter.calendar.JDateChooser;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.*;

public class AsignarEnCalendario extends JFrame {

    // --- Colores del Tema ---
    private final Color COLOR_FONDO = new Color(61, 56, 33);
    private final Color COLOR_PANELES = new Color(84, 63, 63);
    private final Color COLOR_TEXTO = new Color(245, 245, 245);
    private final Color COLOR_BTN_GUARDAR = new Color(46, 139, 87);
    private final Color COLOR_BTN_ELIMINAR = new Color(178, 34, 34);
    private final Color COLOR_BTN_NORMAL = new Color(70, 130, 180);

    private JDateChooser fechaLimiteChooser;
    private JDateChooser filtroFecha;
    private JTextField campoActividad;
    private JTable tabla;
    private DefaultTableModel modelo;
    private ModeloCalendario modeloCalendario;
    
    // Botones públicos para el controlador
    private JButton guardar;
    private JButton eliminar;
    private JButton filtrar;
    private JButton quitarFiltro;

    public AsignarEnCalendario() {
        this.modeloCalendario = new ModeloCalendario();
        cargarInterfaz();
        Configurador.configurar(this);
    }

    // --- Renderer para texto multilinea ---
    private class WordWrapCellRenderer extends JTextArea implements TableCellRenderer {
        public WordWrapCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setMargin(new Insets(5, 5, 5, 5));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText((value == null) ? "" : value.toString());
            setFont(new Font("Segoe UI", Font.PLAIN, 13));

            if (isSelected) {
                setBackground(new Color(180, 200, 220));
                setForeground(Color.BLACK);
            } else {
                setBackground(Color.WHITE);
                setForeground(Color.BLACK);
            }

            int columnWidth = table.getColumnModel().getColumn(column).getWidth();
            setSize(columnWidth, Short.MAX_VALUE);
            int preferredHeight = getPreferredSize().height;
            if (table.getRowHeight(row) != preferredHeight) {
                table.setRowHeight(row, Math.max(preferredHeight, 30));
            }
            return this;
        }
    }

    private void cargarInterfaz() {
        setTitle("Gestión de Actividades del Calendario");
        setSize(900, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);

        // 1. PANEL SUPERIOR (Formulario)
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(COLOR_FONDO);
        panelFormulario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(15, 15, 5, 15),
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(COLOR_TEXTO),
                        " Nueva Actividad ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 14), COLOR_TEXTO
                )
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Etiquetas
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.7;
        JLabel lblActividad = new JLabel("Descripción:");
        estilarLabel(lblActividad);
        panelFormulario.add(lblActividad, gbc);

        gbc.gridx = 1; gbc.weightx = 0.3;
        JLabel lblFecha = new JLabel("Fecha Límite:");
        estilarLabel(lblFecha);
        panelFormulario.add(lblFecha, gbc);

        // Campos
        gbc.gridx = 0; gbc.gridy = 1;
        campoActividad = new JTextField();
        campoActividad.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campoActividad.setPreferredSize(new Dimension(200, 30));
        panelFormulario.add(campoActividad, gbc);

        gbc.gridx = 1;
        fechaLimiteChooser = new JDateChooser();
        fechaLimiteChooser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        fechaLimiteChooser.setPreferredSize(new Dimension(150, 30));
        
        // --- APLICAR RESTRICCIONES DE FECHA ---
        Date hoy = new Date();
        fechaLimiteChooser.setMinSelectableDate(hoy); // No fechas pasadas
        Calendar c = Calendar.getInstance();
        c.setTime(hoy);
        c.add(Calendar.YEAR, 1); // Máximo 1 año a futuro
        fechaLimiteChooser.setMaxSelectableDate(c.getTime());
        // -------------------------------------
        
        panelFormulario.add(fechaLimiteChooser, gbc);

        // Botón Guardar
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; 
        gbc.fill = GridBagConstraints.NONE; 
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(15, 0, 10, 0);
        
        guardar = crearBoton("Guardar Actividad", COLOR_BTN_GUARDAR);
        guardar.setPreferredSize(new Dimension(200, 40));
        panelFormulario.add(guardar, gbc);

        add(panelFormulario, BorderLayout.NORTH);

        // 2. PANEL CENTRAL (Tabla)
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(COLOR_FONDO);
        panelTabla.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        modelo = new DefaultTableModel(new Object[]{"Fecha Creación", "Actividad", "Fecha Límite"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        
        tabla = new JTable(modelo);
        tabla.setRowHeight(30);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabla.getTableHeader().setBackground(COLOR_PANELES);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        tabla.getColumnModel().getColumn(1).setCellRenderer(new WordWrapCellRenderer());
        
        tabla.getColumnModel().getColumn(0).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(400);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_PANELES, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        
        panelTabla.add(scroll, BorderLayout.CENTER);
        add(panelTabla, BorderLayout.CENTER);

        // 3. PANEL INFERIOR (Filtros y Acciones)
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panelAcciones.setBackground(COLOR_FONDO);
        panelAcciones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(100,100,100)));

        JLabel lblFiltrar = new JLabel("Filtrar por fecha:");
        estilarLabel(lblFiltrar);
        
        filtroFecha = new JDateChooser();
        filtroFecha.setPreferredSize(new Dimension(130, 30));
        
        filtrar = crearBoton("Filtrar", COLOR_BTN_NORMAL);
        quitarFiltro = crearBoton("Mostrar Todo", COLOR_BTN_NORMAL);
        eliminar = crearBoton("Eliminar Seleccionado", COLOR_BTN_ELIMINAR);

        panelAcciones.add(lblFiltrar);
        panelAcciones.add(filtroFecha);
        panelAcciones.add(filtrar);
        panelAcciones.add(quitarFiltro);
        panelAcciones.add(Box.createHorizontalStrut(30));
        panelAcciones.add(eliminar);

        add(panelAcciones, BorderLayout.SOUTH);
    }

    private void estilarLabel(JLabel lbl) {
        lbl.setForeground(COLOR_TEXTO);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    private JButton crearBoton(String texto, Color colorFondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(colorFondo);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // Getters para el controlador
    public JDateChooser getFechaLimiteChooser() { return fechaLimiteChooser; }
    public JDateChooser getFiltroFecha() { return filtroFecha; }
    public JTextField getCampoActividad() { return campoActividad; }
    public JTable getTabla() { return tabla; }
    public DefaultTableModel getModeloTabla() { return modelo; }
    public JButton getBotonGuardar() { return guardar; }
    public JButton getBotonEliminar() { return eliminar; }
    public JButton getBotonFiltrar() { return filtrar; }
    public JButton getBotonQuitarFiltro() { return quitarFiltro; }

    public void mostrarMensaje(String mensaje, String titulo, int tipoMensaje) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipoMensaje);
    }

    public void limpiarCampos() {
        campoActividad.setText("");
        fechaLimiteChooser.setDate(null);
    }
}