package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import controlador.ControladorWorkspaces;
import modelo.entidades.Usuario;

public class EspacioDeTrabajo extends JFrame {

    // --- Colores del Tema Evolve Code ---
    private final Color COLOR_FONDO = new Color(61, 56, 33);
    private final Color COLOR_FONDO_CLARO = new Color(70, 65, 40); // Un poco más claro para contraste
    private final Color COLOR_TARJETA = new Color(84, 63, 63);
    private final Color COLOR_TARJETA_HOVER = new Color(100, 80, 80);
    private final Color COLOR_TEXTO = new Color(240, 240, 240);
    private final Color COLOR_BTN_VERDE = new Color(46, 139, 87);
    private final Color COLOR_BTN_ROJO = new Color(180, 60, 60);

    private static final String DIRECTORIO_RAIZ = "Base de Datos/Mis_Espacios_De_Trabajo";
    private CardLayout cardLayout;
    private JPanel panelContenedor;
    
    // Paneles Principales
    private JPanel panelWorkspaces;
    private JPanel panelWorkspacesContenido; // Donde van los botones
    
    private JPanel panelElementos;
    private JPanel panelElementosContenido;  // Donde van los botones
    
    private JLabel labelTituloElementos;
    private File workspaceSeleccionado;

    private ControladorWorkspaces controlador;
    private final Usuario usuarioLogueado;

    public EspacioDeTrabajo(Usuario usuario) {
        this.usuarioLogueado = usuario;
        // Asegurar que exista el directorio
        new File(DIRECTORIO_RAIZ).mkdirs();
        
        initUI();
        Configurador.configurar(this); // <-- Esta línea depende de una clase externa (Configurador)
    }
    
    /**
     * Muestra un diálogo de confirmación (Sí/No) al usuario.
     * @param msg El mensaje a mostrar.
     * @return El entero que indica la opción seleccionada (JOptionPane.YES_OPTION o JOptionPane.NO_OPTION).
     */
    public int mostrarConfirmacion(String msg) {
        return JOptionPane.showConfirmDialog(
            this, 
            msg, 
            "Confirmación de Eliminación", 
            JOptionPane.YES_NO_OPTION, 
            JOptionPane.WARNING_MESSAGE
        );
    }

    /**
     * Refresca la vista al volver de la eliminación de un elemento o al recargar.
     * Muestra la vista de Elementos si estamos dentro de un workspace, o la de Workspaces si no.
     */
    public void abrirWorkspace(String workspace) {
        // Llama al controlador para que recargue la lista de elementos (si es la vista actual)
        // o la de workspaces.
        
        // Si el workspace actualmente seleccionado no es nulo, significa que estamos
        // en la vista de Elementos, así que recargamos los elementos.
        if (workspaceSeleccionado != null) {
            controlador.seleccionarWorkspace(workspaceSeleccionado);
        } else {
            // Si no hay workspace seleccionado, volvemos a la vista principal
            controlador.cargarWorkspaces();
            cardLayout.show(panelContenedor, "WORKSPACES");
        }
    }
    
    public void setControlador(ControladorWorkspaces controlador) {
        this.controlador = controlador;
        controlador.iniciar();
    }

    private void initUI() {
        setTitle("Gestor de Espacios de Trabajo");
        setSize(1100, 700);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        // Menú Superior Moderno
        setJMenuBar(crearMenuBar());

        // Layout Principal (CardLayout para cambiar pantallas)
        cardLayout = new CardLayout();
        panelContenedor = new JPanel(cardLayout);
        panelContenedor.setBackground(COLOR_FONDO);

        // Inicializar las dos vistas
        inicializarVistaWorkspaces();
        inicializarVistaElementos();

        panelContenedor.add(panelWorkspaces, "WORKSPACES");
        panelContenedor.add(panelElementos, "ELEMENTOS");
        
        add(panelContenedor);
        
        // Mostrar vista inicial
        cardLayout.show(panelContenedor, "WORKSPACES");
    }

    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(COLOR_FONDO);
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(100, 100, 100)));

        JMenu menuArchivo = new JMenu("Archivo");
        menuArchivo.setForeground(COLOR_TEXTO);
        menuArchivo.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JMenuItem menuRecargar = new JMenuItem("Recargar Espacios");
        menuRecargar.setBackground(COLOR_FONDO);
        menuRecargar.setForeground(COLOR_TEXTO);
        menuRecargar.addActionListener(e -> controlador.cargarWorkspaces());
        
        menuArchivo.add(menuRecargar);
        menuBar.add(menuArchivo);
        return menuBar;
    }

    // =========================================================
    // VISTA 1: LISTA DE WORKSPACES
    // =========================================================
    
    private void inicializarVistaWorkspaces() {
        panelWorkspaces = new JPanel(new BorderLayout());
        panelWorkspaces.setBackground(COLOR_FONDO);

        // -- Header --
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_FONDO);
        header.setBorder(new EmptyBorder(20, 40, 10, 40));
        
        JLabel lblTitulo = new JLabel("Mis Espacios de Trabajo");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(COLOR_TEXTO);
        header.add(lblTitulo, BorderLayout.WEST);
        
        // -- Botón Crear --
        JButton btnCrear = crearBotonAccion("+ Nuevo Workspace", COLOR_BTN_VERDE);
        btnCrear.addActionListener(e -> controlador.crearNuevoWorkspace());
        header.add(btnCrear, BorderLayout.EAST);

        panelWorkspaces.add(header, BorderLayout.NORTH);

        // -- Contenido (Grid de Tarjetas) --
        panelWorkspacesContenido = new JPanel();
        panelWorkspacesContenido.setLayout(new BoxLayout(panelWorkspacesContenido, BoxLayout.Y_AXIS));
        panelWorkspacesContenido.setBackground(COLOR_FONDO);
        panelWorkspacesContenido.setBorder(new EmptyBorder(20, 40, 20, 40));
        
        // Scroll para cuando hay muchos workspaces
        JScrollPane scroll = new JScrollPane(panelWorkspacesContenido);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(COLOR_FONDO);
        
        panelWorkspaces.add(scroll, BorderLayout.CENTER);
    }

    // =========================================================
    // VISTA 2: LISTA DE ELEMENTOS (Dentro de un Workspace)
    // =========================================================

    private void inicializarVistaElementos() {
        panelElementos = new JPanel(new BorderLayout());
        panelElementos.setBackground(COLOR_FONDO);

        // -- Header --
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_FONDO);
        header.setBorder(new EmptyBorder(20, 40, 10, 40));

        // Título dinámico
        labelTituloElementos = new JLabel("Explorando...");
        labelTituloElementos.setFont(new Font("Segoe UI", Font.BOLD, 28));
        labelTituloElementos.setForeground(COLOR_TEXTO);
        
        // Panel de botones (Volver y Crear)
        JPanel panelBotonesHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotonesHeader.setBackground(COLOR_FONDO);
        
        JButton btnVolver = crearBotonAccion("← Volver", COLOR_BTN_ROJO);
        btnVolver.addActionListener(e -> {
            workspaceSeleccionado = null; // Quita la selección al volver a la vista principal
            cardLayout.show(panelContenedor, "WORKSPACES");
        });
        
        JButton btnCrearElemento = crearBotonAccion("+ Nuevo Elemento", COLOR_BTN_VERDE);
        btnCrearElemento.addActionListener(e -> controlador.crearNuevoElemento());

        panelBotonesHeader.add(btnVolver);
        panelBotonesHeader.add(btnCrearElemento);

        header.add(labelTituloElementos, BorderLayout.WEST);
        header.add(panelBotonesHeader, BorderLayout.EAST);

        panelElementos.add(header, BorderLayout.NORTH);

        // -- Contenido --
        panelElementosContenido = new JPanel();
        panelElementosContenido.setLayout(new BoxLayout(panelElementosContenido, BoxLayout.Y_AXIS));
        panelElementosContenido.setBackground(COLOR_FONDO);
        panelElementosContenido.setBorder(new EmptyBorder(20, 40, 20, 40));

        JScrollPane scroll = new JScrollPane(panelElementosContenido);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(COLOR_FONDO);

        panelElementos.add(scroll, BorderLayout.CENTER);
    }

    // =========================================================
    // MÉTODOS DE ACTUALIZACIÓN (Llamados por Controlador)
    // =========================================================

    public void actualizarWorkspaces(File[] dirs) {
        panelWorkspacesContenido.removeAll();
        if (dirs != null) {
            for (File dir : dirs) {
                JPanel tarjeta = crearTarjetaDirectorio(dir, true);
                panelWorkspacesContenido.add(tarjeta);
                panelWorkspacesContenido.add(Box.createVerticalStrut(15)); // ← ESPACIO ENTRE TARJETAS
            }
        }
        panelWorkspacesContenido.revalidate();
        panelWorkspacesContenido.repaint();
    }

    public void actualizarElementos(File[] dirs) {
        panelElementosContenido.removeAll();
        if (dirs != null) {
            for (File dir : dirs) {
                JPanel tarjeta = crearTarjetaDirectorio(dir, false);
                panelElementosContenido.add(tarjeta);
                panelElementosContenido.add(Box.createVerticalStrut(15)); // ← ESPACIO ENTRE ELEMENTOS
            }
        }
        panelElementosContenido.revalidate();
        panelElementosContenido.repaint();
    }

    public void setWorkspaceSeleccionado(File ws) {
        this.workspaceSeleccionado = ws;
        labelTituloElementos.setText(ws.getName()); // Título grande = Nombre del folder
        cardLayout.show(panelContenedor, "ELEMENTOS");
    }

    public File getWorkspaceSeleccionado() {
        return workspaceSeleccionado;
    }

    // =========================================================
    // HELPERS DE DISEÑO
    // =========================================================

    /**
     * Crea una "Tarjeta" visual que representa una carpeta.
     * @param esWorkspace true si es un workspace principal (clic izquierdo navega), 
     * false si es un elemento (clic izquierdo abre tarea).
     */
    private JPanel crearTarjetaDirectorio(File dir, boolean esWorkspace) {
        JPanel tarjeta = new JPanel();
        tarjeta.setPreferredSize(new Dimension(800, 100));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        tarjeta.setAlignmentX(Component.CENTER_ALIGNMENT);
        tarjeta.setLayout(new BorderLayout());
        tarjeta.setBackground(COLOR_TARJETA);
        tarjeta.setBorder(BorderFactory.createLineBorder(new Color(100, 80, 80), 1));
        tarjeta.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Icono (Texto grande o imagen)
        JLabel icono = new JLabel(esWorkspace ? "📂" : "📝");
        icono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        icono.setHorizontalAlignment(SwingConstants.CENTER);
        icono.setForeground(new Color(220, 200, 150));

        // Nombre
        JLabel nombre = new JLabel(dir.getName());
        nombre.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nombre.setForeground(COLOR_TEXTO);
        nombre.setHorizontalAlignment(SwingConstants.CENTER);
        nombre.setBorder(new EmptyBorder(0, 5, 10, 5));

        tarjeta.add(icono, BorderLayout.CENTER);
        tarjeta.add(nombre, BorderLayout.SOUTH);

        // Eventos
        tarjeta.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                tarjeta.setBackground(COLOR_TARJETA_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tarjeta.setBackground(COLOR_TARJETA);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    // Clic Derecho: Menú contextual
                    if (esWorkspace) {
                        controlador.mostrarMenuContextual(dir, tarjeta, e.getX(), e.getY());
                    } else {
                        // Menú simple para elementos
                        JPopupMenu menu = new JPopupMenu();
                        JMenuItem eliminar = new JMenuItem("Eliminar Elemento");

                        // BLOQUE para extraer y pasar los dos String al controlador
                        eliminar.addActionListener(ev -> {
                            // Obtenemos el nombre del Elemento (la carpeta actual)
                            String elemento = dir.getName();
                            // Obtenemos el nombre del Workspace (la carpeta padre)
                            String workspace = dir.getParentFile().getName(); 
                            
                            // Llamamos al controlador con los argumentos correctos
                            controlador.eliminarElemento(workspace, elemento); 
                        });
                        // ------------------------------------------------------------------

                        menu.add(eliminar);
                        menu.show(tarjeta, e.getX(), e.getY());
                    }
                } else {
                    // Clic Izquierdo: Navegar o Abrir
                    if (esWorkspace) {
                        controlador.seleccionarWorkspace(dir);
                    } else {
                        controlador.abrirElemento(dir);
                    }
                }
            }
        });

        return tarjeta;
    }

    private JButton crearBotonAccion(String texto, Color colorFondo) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(colorFondo);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover simple
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(colorFondo.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(colorFondo);
            }
        });
        
        return btn;
    }

    public void mostrarMensaje(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarAdvertencia(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Advertencia", JOptionPane.WARNING_MESSAGE);
    }
}