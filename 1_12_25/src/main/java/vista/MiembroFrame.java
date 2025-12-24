package vista;

import controlador.ControladorMiembro;
import modelo.entidades.Usuario;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class MiembroFrame extends JFrame implements UsuarioFrame {

    private final Usuario usuario;
    private ControladorMiembro controlador;
    private JButton btnNotificaciones; // Referencia para cambiar icono si es necesario

    // Colores
    private final Color COLOR_FONDO = new Color(61, 56, 33);
    private final Color COLOR_TARJETA = new Color(84, 63, 63);
    private final Color COLOR_TEXTO = new Color(240, 240, 240);
    private final Color COLOR_ALERTA = new Color(255, 69, 0); // Naranja rojizo para alertas

    public MiembroFrame(Usuario usuario) {
        this.usuario = usuario;
        this.controlador = new ControladorMiembro(usuario);
        
        setTitle("Portal del Miembro - Spicat");
        setSize(800, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initUI();
        //iniciarMonitorNotificaciones();
    }

    @Override
    public void getFrame() {
        this.setVisible(true);
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(COLOR_FONDO);
        setContentPane(mainPanel);

        // HEADER SIMPLE
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 40, 20));
        header.setBackground(COLOR_FONDO);
        
        JLabel titulo = new JLabel("Hola, " + usuario.getNombre());
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(COLOR_TEXTO);
        header.add(titulo);
        
        mainPanel.add(header, BorderLayout.NORTH);

        // GRID CENTRAL (3 Botones en vertical o horizontal)
        JPanel grid = new JPanel(new GridLayout(1, 3, 30, 0)); // 1 fila, 3 cols
        grid.setBackground(COLOR_FONDO);
        grid.setBorder(new EmptyBorder(40, 40, 80, 40));

        // Botón Tareas
        grid.add(crearTarjeta("Mis Tareas", "Ver asignaciones", e -> iniciarModuloTareas()));
        
        // Botón Calendario (Solo lectura para miembros)
        grid.add(crearTarjeta("Calendario", "Ver actividades", e -> controlador.cargarCalendario()));
        
        // Botón Notificaciones (Este guardamos referencia para actualizarlo)
        JPanel cardNoti = crearTarjeta("Notificaciones", "Buzón de mensajes", e -> controlador.cargarNotificaciones());
        // Usamos un truco para guardar la referencia al panel si queremos cambiarle el color luego,
        // pero por ahora el timer solo cambia el icono de un botón interno si existiera.
        // Simplemente dejaremos que el usuario entre a verlas.
        grid.add(cardNoti);

        mainPanel.add(grid, BorderLayout.CENTER);
        
        // FOOTER
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(COLOR_FONDO);
        footer.setBorder(new EmptyBorder(0, 0, 10, 20));
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.setBackground(new Color(180, 60, 60));
        btnSalir.setForeground(Color.WHITE);
        btnSalir.addActionListener(e -> {
            dispose();
            new InicioDeSesion().setVisible(true);
        });
        footer.add(btnSalir);
        mainPanel.add(footer, BorderLayout.SOUTH);
    }

    private JPanel crearTarjeta(String titulo, String subtitulo, ActionListener accion) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(COLOR_TARJETA);
        p.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        p.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel l1 = new JLabel(titulo);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 20));
        l1.setForeground(COLOR_TEXTO);
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel l2 = new JLabel(subtitulo);
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l2.setForeground(Color.LIGHT_GRAY);
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(Box.createVerticalGlue());
        p.add(l1);
        p.add(Box.createVerticalStrut(5));
        p.add(l2);
        p.add(Box.createVerticalGlue());

        p.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { accion.actionPerformed(null); }
            public void mouseEntered(MouseEvent e) { p.setBackground(new Color(100, 80, 80)); }
            public void mouseExited(MouseEvent e) { p.setBackground(COLOR_TARJETA); }
        });
        return p;
    }

    private void iniciarModuloTareas() {
        vista.RegistroDeTarea vistaTareas = new vista.RegistroDeTarea(usuario);
        controlador.ControladorRegistroDeTarea controladorTareas = 
            new controlador.ControladorRegistroDeTarea(
                new modelo.ModeloTarea(usuario, new modelo.DAO.TareaDao()), 
                vistaTareas, usuario
            );
        controladorTareas.iniciar();
    }
}