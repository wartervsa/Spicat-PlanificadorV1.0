package vista;

import controlador.ControladorEncargado;
import modelo.entidades.Usuario;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DuenoFrame extends JFrame implements UsuarioFrame {

    private ControladorEncargado controlador;
    private final Usuario usuario;

    // Paleta de Colores
    private final Color COLOR_FONDO = new Color(61, 56, 33);
    private final Color COLOR_TARJETA = new Color(84, 63, 63);
    private final Color COLOR_TEXTO = new Color(240, 240, 240);
    private final Color COLOR_HOVER = new Color(100, 80, 80);

    public DuenoFrame(Usuario usuario) {
        this.usuario = usuario;
        this.controlador = new ControladorEncargado(usuario); // Inicializamos el controlador
        
        configurarVentana();
        initUI();
    }

    @Override
    public void getFrame() {
        this.setVisible(true);
    }

    private void configurarVentana() {
        // Configuración global de JOptionPane para español
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        
        setTitle("Panel de Control - Dueño");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COLOR_FONDO);
        setContentPane(mainPanel);

        // 1. HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(COLOR_FONDO);
        headerPanel.setBorder(new EmptyBorder(30, 40, 20, 40));

        JLabel lblTitulo = new JLabel("Evolve Code - Spicat");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitulo.setForeground(COLOR_TEXTO);
        
        JLabel lblSubtitulo = new JLabel("Bienvenido, " + usuario.getNombre() + " (Dueño)");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSubtitulo.setForeground(new Color(200, 200, 200));

        headerPanel.add(lblTitulo, BorderLayout.NORTH);
        headerPanel.add(lblSubtitulo, BorderLayout.SOUTH);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 2. GRID DE MENÚ (Centro)
        JPanel gridPanel = new JPanel(new GridLayout(2, 3, 20, 20)); // 2 filas, 3 columnas
        gridPanel.setBackground(COLOR_FONDO);
        gridPanel.setBorder(new EmptyBorder(20, 40, 40, 40));

        // Agregamos los botones como tarjetas
        gridPanel.add(crearBotonMenu("Tareas", "Gestión de tareas asignadas", e -> iniciarModuloTareas()));
        gridPanel.add(crearBotonMenu("Actividades", "Calendario de eventos", e -> controlador.cargarCalendario()));
        gridPanel.add(crearBotonMenu("Espacio de Trabajo", "Archivos y documentos", e -> controlador.cargarEspacioDeTrabajo()));
        gridPanel.add(crearBotonMenu("Gestión de Usuarios", "Administrar cuentas", e -> controlador.cargarGestorUsuarios()));
        gridPanel.add(crearBotonMenu("Notificaciones", "Avisos importantes", e -> controlador.cargarNotificaciones()));
        
        // Panel vacío para completar la cuadrícula si es necesario (opcional)
        // gridPanel.add(new JLabel()); 

        mainPanel.add(gridPanel, BorderLayout.CENTER);
        
        // 3. FOOTER (Botón Salir)
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(COLOR_FONDO);
        footerPanel.setBorder(new EmptyBorder(0, 0, 20, 40));
        
        JButton btnSalir = new JButton("Cerrar Sesión");
        estilarBotonSecundario(btnSalir);
        btnSalir.addActionListener(e -> {
            this.dispose();
            new InicioDeSesion().setVisible(true);
        });
        footerPanel.add(btnSalir);
        
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
    }

    // --- MÉTODOS DE CREACIÓN DE COMPONENTES ---

    private JPanel crearBotonMenu(String titulo, String descripcion, java.awt.event.ActionListener accion) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(COLOR_TARJETA);
        tarjeta.setBorder(BorderFactory.createLineBorder(new Color(120, 100, 100), 1));
        tarjeta.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Etiquetas
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(COLOR_TEXTO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblDesc = new JLabel(descripcion);
        lblDesc.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblDesc.setForeground(new Color(200, 200, 200));
        lblDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Espaciado interno
        tarjeta.add(Box.createVerticalGlue());
        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(lblDesc);
        tarjeta.add(Box.createVerticalGlue());

        // Eventos de Mouse (Click y Hover)
        tarjeta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                accion.actionPerformed(null);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                tarjeta.setBackground(COLOR_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                tarjeta.setBackground(COLOR_TARJETA);
            }
        });

        return tarjeta;
    }
    
    private void estilarBotonSecundario(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(COLOR_TEXTO);
        btn.setBackground(new Color(180, 60, 60)); // Rojo suave
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // Método auxiliar para lanzar el módulo de tareas (igual que en tu código original)
    private void iniciarModuloTareas() {
        vista.RegistroDeTarea vistaTareas = new vista.RegistroDeTarea(usuario);
        controlador.ControladorRegistroDeTarea controladorTareas = 
            new controlador.ControladorRegistroDeTarea(
                new modelo.ModeloTarea(usuario, new modelo.DAO.TareaDao()), 
                vistaTareas, 
                usuario
            );
        controladorTareas.iniciar();
    }
}