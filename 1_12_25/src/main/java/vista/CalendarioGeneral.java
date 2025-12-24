package vista;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import modelo.entidades.Usuario;
import modelo.entidades.Actividad;

public class CalendarioGeneral extends JFrame {

    private final Usuario usuario;
    private JTable tabla;
    private DefaultTableModel modelo;

    // COLORES 
    private final Color COLOR_FONDO = new Color(61, 56, 33);       // Marrón oscuro
    private final Color COLOR_HEADER_TABLA = new Color(84, 63, 63);// Marrón rojizo
    private final Color COLOR_TEXTO_BLANCO = new Color(245, 245, 245);
    private final Color COLOR_FONDO_TABLA = Color.WHITE;

    public CalendarioGeneral(Usuario usuario) {
        if (usuario == null) {
            JOptionPane.showMessageDialog(null, "Error: Usuario no válido.", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            this.usuario = null;
            return;
        }
        this.usuario = usuario;
        inicializarComponentes();
        Configurador.configurar(this); // Centra la ventana
    }

    private class WordWrapCellRenderer extends JTextArea implements TableCellRenderer {
        public WordWrapCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setMargin(new Insets(5, 5, 5, 5)); // Margen int.
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            setText((value == null) ? "" : value.toString());
            setFont(new Font("Segoe UI", Font.PLAIN, 13));

            if (isSelected) {
                setBackground(new Color(200, 220, 240)); // Color al seleccionar
                setForeground(Color.BLACK);
            } else {
                setBackground(COLOR_FONDO_TABLA);
                setForeground(Color.BLACK);
            }

            // Ajuste automático altura
            int columnWidth = table.getColumnModel().getColumn(column).getWidth();
            setSize(columnWidth, Short.MAX_VALUE);
            int preferredHeight = getPreferredSize().height;
            
            // Mínimo 30px de alto
            if (table.getRowHeight(row) != Math.max(preferredHeight, 30)) {
                table.setRowHeight(row, Math.max(preferredHeight, 30));
            }
            return this;
        }
    }

    private void inicializarComponentes() {
        setTitle("Calendario General de Actividades");
        setSize(900, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        // Panel Principal
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(COLOR_FONDO);
        setContentPane(panelPrincipal);

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 20));
        panelHeader.setBackground(COLOR_FONDO);
        
        JLabel lblTitulo = new JLabel("Calendario de Actividades");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(COLOR_TEXTO_BLANCO);
        panelHeader.add(lblTitulo);
        
        panelPrincipal.add(panelHeader, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new Object[]{"Fecha Vencimiento", "Descripción de la Actividad"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setShowGrid(true);
        tabla.setGridColor(new Color(230, 230, 230));

        // Estilo del Encabezado
        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(COLOR_HEADER_TABLA);
        header.setForeground(COLOR_TEXTO_BLANCO);
        header.setPreferredSize(new Dimension(0, 35)); // Alto del encabezado

        // Columnas
        TableColumnModel columnModel = tabla.getColumnModel();
        
        // Fecha (Ancho fijo)
        columnModel.getColumn(0).setMinWidth(150);
        columnModel.getColumn(0).setMaxWidth(150);
        columnModel.getColumn(0).setPreferredWidth(150);
        
        
        columnModel.getColumn(1).setCellRenderer(new WordWrapCellRenderer());

        // Scroll
        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20)); // Margen 
        scrollPane.getViewport().setBackground(COLOR_FONDO); // Fondo
        scrollPane.setBackground(COLOR_FONDO);

        panelPrincipal.add(scrollPane, BorderLayout.CENTER);
        
        //(Botón Volver)
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelFooter.setBackground(COLOR_FONDO);
        panelFooter.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 20));
        
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCerrar.setBackground(new Color(180, 60, 60)); // Tono rojizo
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.addActionListener(e -> dispose());
        
        panelFooter.add(btnCerrar);
        panelPrincipal.add(panelFooter, BorderLayout.SOUTH);
    }

    public void actualizarTabla(List<Map.Entry<Date, Actividad>> listaActividades) {
        modelo.setRowCount(0); // Limpiar tabla
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        
        if (listaActividades == null || listaActividades.isEmpty()) {
            return; 
        }

        for (Map.Entry<Date, Actividad> entry : listaActividades) {
            Actividad actividad = entry.getValue();
            
            //Usar fechaLimite
            String fechaMostrar = "Sin fecha";
            if (actividad.fechaLimite != null) {
                fechaMostrar = sdf.format(actividad.fechaLimite);
            }
            
            modelo.addRow(new Object[]{//anade fila nueva con columnas:
                fechaMostrar,
                actividad.descripcion
            });
        }
    }
}