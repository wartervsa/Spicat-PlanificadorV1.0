package vista;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class NotificacionEncargadoFrame extends JFrame {

    private final Color COLOR_FONDO = new Color(61, 56, 33);
    private final Color COLOR_TEXTO_TITULO = new Color(240, 240, 240);
    private final Color COLOR_AREA_TEXTO = new Color(250, 250, 250);
    private final Color COLOR_BORDE_URGENTE = new Color(200, 60, 60); // Rojo
    private final Color COLOR_BORDE_COMPLETADO = new Color(46, 139, 87); // Verde 

    private JTextPane txtPorVencer;
    private JTextPane txtCompletadas; 

    public NotificacionEncargadoFrame() {
        initUI();
        Configurador.configurar(this);
    }

    private void initUI() {
        setTitle("Notificaciones del Encargado");
        setSize(900, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(COLOR_FONDO);
        mainPanel.setBorder(new EmptyBorder(20, 30, 30, 30));
        setContentPane(mainPanel);

        // HEADER
        JLabel lblTitulo = new JLabel("Panel de Alertas y Reportes");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(COLOR_TEXTO_TITULO);
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(lblTitulo, BorderLayout.NORTH);

        // CONTENIDO 
        JPanel contentGrid = new JPanel(new GridLayout(1, 2, 30, 0)); 
        contentGrid.setBackground(COLOR_FONDO);

        // Por Vencer (Urgente)
        JPanel pnlVencer = crearPanelSeccion("⚠ Tareas por Vencer", COLOR_BORDE_URGENTE);
        txtPorVencer = crearAreaTexto();
        pnlVencer.add(new JScrollPane(txtPorVencer), BorderLayout.CENTER);
        
        //Completadas (Éxito) 
        
        JPanel pnlCompletadas = crearPanelSeccion("✅ Tareas Completadas", COLOR_BORDE_COMPLETADO);
        txtCompletadas = crearAreaTexto();
        pnlCompletadas.add(new JScrollPane(txtCompletadas), BorderLayout.CENTER);

        contentGrid.add(pnlVencer);
        contentGrid.add(pnlCompletadas);

        mainPanel.add(contentGrid, BorderLayout.CENTER);

        // FOOTER
        JButton btnCerrar = new JButton("Cerrar");
        estilarBoton(btnCerrar);
        btnCerrar.addActionListener(e -> dispose());
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(COLOR_FONDO);
        footer.add(btnCerrar);
        mainPanel.add(footer, BorderLayout.SOUTH);
    }

    // +Diseño

    private JPanel crearPanelSeccion(String titulo, Color colorBorde) {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(COLOR_FONDO);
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
        btn.setBackground(new Color(180, 60, 60));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 25, 10, 25));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public void setTareasPorVencer(StringBuilder tareas) {
        if (tareas != null && tareas.length() > 0) {
            txtPorVencer.setText(tareas.toString());
            txtPorVencer.setCaretPosition(0);
        } else {
            txtPorVencer.setText("\n  No hay tareas próximas a vencer. ¡Todo bajo control!");
            txtPorVencer.setForeground(Color.GRAY);
        }
    }
    
    public void setTareasCompletadas(StringBuilder tareas) {
        if (tareas != null && tareas.length() > 0) {
            txtCompletadas.setText(tareas.toString());
            txtCompletadas.setCaretPosition(0);
        } else {
            txtCompletadas.setText("\n  Aún no hay tareas completadas para mostrar.");
            txtCompletadas.setForeground(Color.GRAY);
        }
    }
    
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new NotificacionEncargadoFrame().setVisible(true));
    }
}