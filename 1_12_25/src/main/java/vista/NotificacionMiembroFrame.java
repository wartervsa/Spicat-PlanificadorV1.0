package vista;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class NotificacionMiembroFrame extends JFrame {

    // --- Colores del Tema Evolve Code ---
    private final Color COLOR_FONDO = new Color(61, 56, 33);
    private final Color COLOR_TEXTO_TITULO = new Color(240, 240, 240);
    private final Color COLOR_AREA_TEXTO = new Color(250, 250, 250); 
    private final Color COLOR_BORDE_URGENTE = new Color(200, 60, 60); // Rojo para alertas
    private final Color COLOR_BORDE_ASIGNADAS = new Color(60, 100, 160); // Azul para asignaciones

    private JTextPane txtPorVencer;
    private JTextPane txtAsignadas;

    public NotificacionMiembroFrame() {
        // 1. Construimos la interfaz manualmente para evitar errores de NetBeans
        initUI();
        
        // 2. Configuraciones finales (centrado, cierre)
        Configurador.configurar(this);
    }

    private void initUI() {
        setTitle("Centro de Notificaciones - Miembro");
        setSize(950, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        // Panel Principal
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(COLOR_FONDO);
        mainPanel.setBorder(new EmptyBorder(20, 30, 30, 30)); // Márgenes externos
        setContentPane(mainPanel);

        // 1. HEADER
        JLabel lblTitulo = new JLabel("Buzón de Notificaciones");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(COLOR_TEXTO_TITULO);
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        // Icono seguro (del sistema) para evitar errores si falta la imagen
        lblTitulo.setIcon(UIManager.getIcon("OptionPane.informationIcon")); 
        mainPanel.add(lblTitulo, BorderLayout.NORTH);

        // 2. CONTENIDO (Grid 1x2: Dos paneles lado a lado)
        JPanel contentGrid = new JPanel(new GridLayout(1, 2, 30, 0)); 
        contentGrid.setBackground(COLOR_FONDO);

        // --- Panel Izquierdo: Por Vencer (Urgente) ---
        JPanel pnlVencer = crearPanelSeccion("⚠ Tareas por Vencer", COLOR_BORDE_URGENTE);
        txtPorVencer = crearAreaTexto();
        pnlVencer.add(new JScrollPane(txtPorVencer), BorderLayout.CENTER);
        
        // --- Panel Derecho: Asignadas (Informativo) ---
        JPanel pnlAsignadas = crearPanelSeccion("📋 Nuevas Asignaciones", COLOR_BORDE_ASIGNADAS);
        txtAsignadas = crearAreaTexto();
        pnlAsignadas.add(new JScrollPane(txtAsignadas), BorderLayout.CENTER);

        contentGrid.add(pnlVencer);
        contentGrid.add(pnlAsignadas);

        mainPanel.add(contentGrid, BorderLayout.CENTER);

        // 3. FOOTER (Botón Cerrar)
        JButton btnCerrar = new JButton("Cerrar");
        estilarBoton(btnCerrar);
        btnCerrar.addActionListener(e -> dispose());
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(COLOR_FONDO);
        footer.add(btnCerrar);
        mainPanel.add(footer, BorderLayout.SOUTH);
    }

    // --- MÉTODOS DE DISEÑO (Helpers) ---

    private JPanel crearPanelSeccion(String titulo, Color colorBorde) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(COLOR_FONDO);
        
        // Borde con título coloreado
        p.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(colorBorde, 2),
                " " + titulo + " ",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 16),
                colorBorde.brighter() 
        ));
        return p;
    }

    private JTextPane crearAreaTexto() {
        JTextPane textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setBackground(COLOR_AREA_TEXTO);
        textPane.setForeground(Color.DARK_GRAY);
        textPane.setFont(new Font("Consolas", Font.PLAIN, 14)); 
        textPane.setMargin(new Insets(15, 15, 15, 15)); 
        return textPane;
    }

    private void estilarBoton(JButton btn) {
        btn.setBackground(new Color(180, 60, 60)); // Rojo suave
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 25, 10, 25));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // --- MÉTODOS PÚBLICOS (Conectados al Controlador) ---

    public void setTareasPorVencer(StringBuilder tareas) {
        if (tareas != null && tareas.length() > 0) {
            txtPorVencer.setText(tareas.toString());
            txtPorVencer.setCaretPosition(0); 
        } else {
            txtPorVencer.setText("\n  No tienes tareas próximas a vencer. ¡Todo al día!");
            txtPorVencer.setForeground(Color.GRAY);
        }
    }
    
    // Este nombre DEBE coincidir con la llamada en ControladorMiembro
    public void setTareasAsignadas(StringBuilder tareas) {
        if (tareas != null && tareas.length() > 0) {
            txtAsignadas.setText(tareas.toString());
            txtAsignadas.setCaretPosition(0);
        } else {
            txtAsignadas.setText("\n  No tienes nuevas asignaciones pendientes.");
            txtAsignadas.setForeground(Color.GRAY);
        }
    }
    
    // Main para pruebas visuales rápidas
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new NotificacionMiembroFrame().setVisible(true));
    }
}