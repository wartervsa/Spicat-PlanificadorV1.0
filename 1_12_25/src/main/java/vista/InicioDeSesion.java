package vista;

import controlador.ControladorInicioSesion;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class InicioDeSesion extends JFrame {

    // --- PALETA DE COLORES (Tema Evolve Code) ---
    private final Color COLOR_FONDO_1 = new Color(61, 56, 33);    // Marrón oscuro base
    private final Color COLOR_FONDO_2 = new Color(30, 28, 16);    // Marrón más oscuro (para degradado)
    private final Color COLOR_CARD = Color.WHITE;
    private final Color COLOR_TEXTO_TITULO = new Color(61, 56, 33);
    private final Color COLOR_BOTON = new Color(46, 47, 81);      // Azul oscuro corporativo
    private final Color COLOR_BOTON_HOVER = new Color(66, 67, 101);

    // Componentes
    private JTextField txtCorreo;
    private JPasswordField txtContrasena; // ¡Importante! Usar PasswordField
    private JButton btnEntrar;

    public InicioDeSesion() {
        initUI();
        Configurador.configurar(this); // Tu configuración base
    }

    private void initUI() {
        setTitle("Bienvenido a Spicat");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. PANEL DE FONDO (Con Degradado)
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                // Degradado de arriba a la izquierda hacia abajo a la derecha
                GradientPaint gp = new GradientPaint(0, 0, COLOR_FONDO_1, w, h, COLOR_FONDO_2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        backgroundPanel.setLayout(new GridBagLayout()); // Centra lo que tenga dentro
        setContentPane(backgroundPanel);

        // 2. TARJETA DE LOGIN (Panel Central)
        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(COLOR_CARD);
        // Borde compuesto: Línea gris sutil + Margen interno grande
        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(40, 50, 40, 50)
        ));

        // -- Título --
        JLabel lblTitulo = new JLabel("BIENVENIDO");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitulo.setForeground(COLOR_TEXTO_TITULO);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Inicia sesión para continuar");
        lblSubtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitulo.setForeground(Color.GRAY);
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // -- Campos --
        JLabel lblCorreo = crearEtiqueta("Correo Electrónico:");
        txtCorreo = crearCampoTexto();
        
        JLabel lblPass = crearEtiqueta("Contraseña:");
        txtContrasena = new JPasswordField();
        estilizarCampo(txtContrasena); // Aplicamos el mismo estilo al password field

        // -- Botón --
        btnEntrar = new JButton("ENTRAR");
        estilarBoton(btnEntrar);
        btnEntrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Lógica del botón
        btnEntrar.addActionListener(e -> autenticar());
        
        // Permitir "Enter" en el campo de contraseña para entrar
        txtContrasena.addActionListener(e -> autenticar());

        // -- Armado de la Tarjeta (Agregando espacio vertical) --
        loginCard.add(lblTitulo);
        loginCard.add(Box.createVerticalStrut(5));
        loginCard.add(lblSubtitulo);
        loginCard.add(Box.createVerticalStrut(30)); // Espacio grande
        
        loginCard.add(lblCorreo);
        loginCard.add(txtCorreo);
        loginCard.add(Box.createVerticalStrut(15)); // Espacio entre campos
        
        loginCard.add(lblPass);
        loginCard.add(txtContrasena);
        loginCard.add(Box.createVerticalStrut(30)); // Espacio antes del botón
        
        
        // 1. CREAR LA ETIQUETA (LABEL) TIPO LINK
    // Usamos HTML para dar estilo: color azul claro y subrayado para que parezca clicable
    javax.swing.JLabel lblSetup = new javax.swing.JLabel("<html><div style='text-align: center;'>¿Es tu primera vez? <br><font color='#85C1E9'><u>Configura el sistema aquí</u></font></div></html>");

    // 2. ESTILO VISUAL
    // Cambiamos el cursor para que salga la "manito" al pasar el mouse
    lblSetup.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    // Centramos el texto dentro de su espacio
    lblSetup.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

    // 3. EL EVENTO (LA ACCIÓN AL HACER CLIC)
    lblSetup.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            // --- AQUÍ VA TU LÓGICA DE VALIDACIÓN ---
            java.io.File archivoDb = new java.io.File("data/usuarios.json");

            if (archivoDb.exists()) {
                // Si ya existe el archivo, mostramos advertencia
                javax.swing.JOptionPane.showMessageDialog(null, 
                    "El sistema ya tiene un dueño registrado.\nInicie sesión normalmente.", 
                    "Aviso", 
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            } else {
                // Si NO existe, abrimos la ventana de configuración
                // Asumiendo que tu clase se llama DialogoConfiguracion
                try {
                    // null porque estamos en código puro y a veces 'this' da conflicto si no está bien referenciado
                    InicioDeSesionDueno setup = new InicioDeSesionDueno(null, true); 
                    setup.setLocationRelativeTo(null);
                    setup.setVisible(true);
                } catch (Exception e) {
                    System.err.println("Error al abrir configuración: " + e.getMessage());
                }
            }
        }

        // Opcional: Efecto visual al pasar el mouse por encima (Hover)
        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {
            // Se pone un poco más brillante
            lblSetup.setText("<html><div style='text-align: center;'>¿Es tu primera vez? <br><font color='#AED6F1'><u>Configura el sistema aquí</u></font></div></html>");
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent evt) {
            // Vuelve al color original
            lblSetup.setText("<html><div style='text-align: center;'>¿Es tu primera vez? <br><font color='#85C1E9'><u>Configura el sistema aquí</u></font></div></html>");
        }
    });

    // 4. AGREGAR A LA PANTALLA (POSICIONAMIENTO)
    // IMPORTANTE: Esto depende de cómo estés acomodando tus cosas (Layout).

    // OPCIÓN A: Si usas "null layout" (setBounds - Coordenadas fijas)
    // Tienes que calcular la posición. Si tu botón de ENTRAR está en (x, y, ancho, alto)
    // Pon este label un poco más abajo.
    // Ejemplo: si tu botón está en y=300 y mide 40 de alto...
    lblSetup.setBounds(btnEntrar.getX(), btnEntrar.getY() + 50, btnEntrar.getWidth(), 40);
    loginCard.add(lblSetup); // 'panelBlanco' es el nombre de tu panel central (la tarjeta blanca)

    // OPCIÓN B: Si usas GridBagLayout (Recomendado para centrar)
    // Reusas las constraints (gbc) que usaste para el botón, pero aumentas el gridy
    // gbc.gridy++; 
    // gbc.insets = new java.awt.Insets(10, 0, 0, 0); // Un margen superior de 10px
    // panelBlanco.add(lblSetup, gbc);

        
        loginCard.add(btnEntrar);

        // Agregar la tarjeta al fondo
        backgroundPanel.add(loginCard);
    }

    // ==========================================
    //   MÉTODOS DE ESTILO (UI HELPER METHODS)
    // ==========================================

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(100, 100, 100)); // Gris oscuro
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField crearCampoTexto() {
        JTextField campo = new JTextField();
        estilizarCampo(campo);
        return campo;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35)); // Alto fijo de 35px
        campo.setBackground(Color.WHITE);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Borde inicial: Solo línea inferior gris (Estilo Material)
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        // Efecto al hacer click (Focus): La línea se vuelve azul/color tema
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_FONDO_1), // Color activo
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
            }
            @Override
            public void focusLost(FocusEvent e) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 200, 200)), // Color inactivo
                    BorderFactory.createEmptyBorder(5, 5, 5, 5)
                ));
            }
        });
    }

    private void estilarBoton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_BOTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Tamaño del botón
        btn.setMaximumSize(new Dimension(200, 45));
        btn.setPreferredSize(new Dimension(200, 45));

        // Efecto Hover (Cambio de color al pasar el mouse)
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                btn.setBackground(COLOR_BOTON_HOVER);
            }
            public void mouseExited(MouseEvent evt) {
                btn.setBackground(COLOR_BOTON);
            }
        });
    }

    // ==========================================
    //   LÓGICA DE CONTROL
    // ==========================================

    private void autenticar() {
        // Obtener la contraseña de forma segura
        String pass = new String(txtContrasena.getPassword());
        String correo = txtCorreo.getText().trim();

        if (correo.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor ingrese correo y contraseña.", "Campos Vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ControladorInicioSesion controlador = new ControladorInicioSesion(correo, pass);
        
        if (controlador.identificarUsuario()) {
            this.dispose(); // Cierra login si es exitoso
        } else {
            JOptionPane.showMessageDialog(this, 
                "El usuario no se identificó correctamente.\nRevise su correo y contraseña.", 
                "Error de Acceso", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // Método main para probar la vista independientemente
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new InicioDeSesion().setVisible(true));
    }
}