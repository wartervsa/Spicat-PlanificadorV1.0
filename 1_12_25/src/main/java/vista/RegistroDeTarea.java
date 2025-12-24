package vista;

import modelo.entidades.Usuario; 
import modelo.entidades.Tarea; 

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*; 
import java.awt.event.MouseEvent; 
import java.awt.event.ActionListener; 
import java.util.LinkedList; 

/**
 * Clase: RegistroDeTarea (View)
 * Propósito: Interfaz gráfica rediseñada con tema Evolve Code.
 */
public class RegistroDeTarea extends javax.swing.JFrame {

    // --- Colores del Tema (Coherente con EspacioDeTrabajo y Login) ---
    private final Color COLOR_FONDO = new Color(61, 56, 33);
    private final Color COLOR_PANELES = new Color(84, 63, 63);
    private final Color COLOR_TEXTO = new Color(245, 245, 245);
    private final Color COLOR_BTN_GUARDAR = new Color(46, 139, 87); // Verde SeaGreen
    private final Color COLOR_FONDO_TABLA = Color.WHITE;

    // --- Variables de Instancia ---
    private final Usuario usuario; 
    private DefaultTableModel modelo; 
    private javax.swing.JTable tabla; 
    
    // Componentes Públicos (para el Controlador)
    private javax.swing.JButton jButton1; // Botón Guardar
    private javax.swing.JComboBox<String> jcbFiltroElemento; 
    private javax.swing.JComboBox<String> jcbFiltroEstado; 

    // Constructor
    public RegistroDeTarea(Usuario usuario) {
        this.usuario = usuario; 
        
        // Inicialización manual de la interfaz (Reemplaza initComponents)
        cargarInterfaz();
        
        // Configuraciones adicionales
        configurarTabla(); 
        // Configurador.configurar(this); // Asumiendo que esta llamada se hace en cargarInterfaz o es parte de la configuración global
        
        // Título dinámico
        String rolVis = (usuario != null && usuario.puedeEditar()) ? "Admin/Dueño" : "Miembro";
        setTitle("Registro de Tareas - " + rolVis); 
    }

    /**
     * Método principal de diseño de la interfaz (GUI)
     */
    private void cargarInterfaz() {
        setSize(950, 650);
        // FIX: Cambiar a DISPOSE_ON_CLOSE para no cerrar toda la aplicación
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // 1. PANEL PRINCIPAL (Fondo)
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(COLOR_FONDO);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(mainPanel);

        // 2. HEADER (Título y Filtros)
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(COLOR_FONDO);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY)); // Línea separadora

        // Título
        JLabel lblTitulo = new JLabel("Registro y Gestión de Tareas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(COLOR_TEXTO);
        headerPanel.add(lblTitulo, BorderLayout.NORTH);

        // Panel de Filtros
        JPanel filtrosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filtrosPanel.setBackground(COLOR_FONDO);

        // Filtro Elemento
        JLabel lblFiltroElem = crearEtiqueta("Filtrar por Elemento:");
        jcbFiltroElemento = crearComboBoxEstilizado();
        
        // Filtro Estado
        JLabel lblFiltroEstado = crearEtiqueta("Filtrar por Estado:");
        jcbFiltroEstado = crearComboBoxEstilizado();

        filtrosPanel.add(lblFiltroElem);
        filtrosPanel.add(jcbFiltroElemento);
        filtrosPanel.add(Box.createHorizontalStrut(20)); // Espacio
        filtrosPanel.add(lblFiltroEstado);
        filtrosPanel.add(jcbFiltroEstado);

        headerPanel.add(filtrosPanel, BorderLayout.CENTER);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // 3. TABLA (Centro)
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.getViewport().setBackground(COLOR_FONDO);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_PANELES));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        this.jScrollPane1 = scrollPane; // Referencia auxiliar para configurarTabla

        // 4. FOOTER (Botón Guardar)
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(COLOR_FONDO);
        
        jButton1 = new JButton("Guardar Cambios");
        estilarBoton(jButton1, COLOR_BTN_GUARDAR);
        jButton1.setEnabled(false); // Deshabilitado por defecto hasta verificar permisos
        
        footerPanel.add(jButton1);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);
    }
    
    private javax.swing.JScrollPane jScrollPane1; 

    // --- Helpers de Diseño ---

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(COLOR_TEXTO);
        return lbl;
    }

    private JComboBox<String> crearComboBoxEstilizado() {
        JComboBox<String> combo = new JComboBox<>();
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE); // Fondo blanco para el combo
        combo.setPreferredSize(new Dimension(180, 30));
        return combo;
    }

    private void estilarBoton(JButton btn, Color color) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 25, 10, 25));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Efecto Hover simple
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });
    }

    // --- Método Lógico: configurarTabla() (Mantenido y adaptado visualmente) ---
    private void configurarTabla() {
        ToolTipManager.sharedInstance().setInitialDelay(100);
        ToolTipManager.sharedInstance().setDismissDelay(15000);

        // Columnas
        String[] columnas;
        if (usuario != null && usuario.puedeEditar()) {
            columnas = new String[]{"ID", "Tarea", "Fecha Vencimiento", "Estado", "Prioridad", "Responsables", "Workspace", "Elemento"};
        } else {
            columnas = new String[]{"ID", "Tarea", "Fecha Vencimiento", "Estado", "Prioridad", "Workspace", "Elemento"};
        }

        // 1. Modelo
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return (column == 3 || column == 4); // Solo Estado y Prioridad editables
            }
        };

        // 2. Creación de la Tabla
        tabla = new JTable(modelo) {
            @Override
            public String getToolTipText(MouseEvent event) {
                Point p = event.getPoint();
                int row = rowAtPoint(p);
                int col = columnAtPoint(p);
                // Si el cursor está sobre la columna 'Tarea' (la que es índice 1 después de ocultar el ID)
                if (row >= 0 && col == 1) { 
                    Object value = modelo.getValueAt(row, 1); 
                    if (value != null) return value.toString(); 
                }
                return super.getToolTipText(event);
            }
            // Renderizado alternado de filas para mejor lectura (Opcional)
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    // Alternar colores de fila para mejor lectura
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
                }
                return c;
            }
        };

        // Asignar al ScrollPane creado en cargarInterfaz
        jScrollPane1.setViewportView(tabla);
        
        // Estilos de la Tabla
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabla.setRowHeight(35); // Filas más altas
        tabla.setGridColor(new Color(220, 220, 220));
        tabla.setSelectionBackground(new Color(200, 220, 240)); // Azul suave selección
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        // Estilo del Header
        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(COLOR_PANELES); // Color rojizo del tema
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40)); // Header más alto

        // 4. Editores (ComboBoxes en la tabla)
        try {
            // Estado
            String[] estados = {"Pendiente", "En Proceso", "Completada"};
            TableColumn columnaEstado = tabla.getColumnModel().getColumn(3); 
            columnaEstado.setCellEditor(new DefaultCellEditor(new JComboBox<>(estados)));

            // Prioridad
            String[] prioridades = {"Baja", "Media", "Alta", "Crítica"}; 
            TableColumn columnaPrioridad = tabla.getColumnModel().getColumn(4);
            columnaPrioridad.setCellEditor(new DefaultCellEditor(new JComboBox<>(prioridades)));

        } catch (ArrayIndexOutOfBoundsException e) {
            System.err.println("Error config CellEditors: Faltan columnas.");
        }
        
        // 5. Ocultar ID (Columna 0 del modelo)
        ocultarColumnaID();
        
        // 6. Anchos (Ajustar si es necesario)
        TableColumnModel cm = tabla.getColumnModel();
        // Nota: Los índices de columna son los visibles después de ocultar ID
        if (cm.getColumnCount() > 0) cm.getColumn(0).setPreferredWidth(200); // Tarea
        if (cm.getColumnCount() > 1) cm.getColumn(1).setPreferredWidth(120); // Fecha
    }
    
    private void ocultarColumnaID() {
        // La columna ID es la primera (índice 0) en el modelo original
        // Aseguramos que no se intente eliminar si ya fue eliminada (count > 0)
        if (tabla.getColumnModel().getColumnCount() > 0) {
            tabla.getColumnModel().removeColumn(tabla.getColumnModel().getColumn(0));
        }
    }
    
    // --- Métodos de Interacción (Controlador) ---

    public void configurarPermisos(boolean puedeEditar) {
        jButton1.setEnabled(puedeEditar);
        if (!puedeEditar) {
            jButton1.setToolTipText("No tienes permisos para guardar cambios.");
            jButton1.setBackground(Color.GRAY);
        } else {
            jButton1.setBackground(COLOR_BTN_GUARDAR);
            jButton1.setToolTipText(null);
        }
    }
    
    public void cargarTareas(LinkedList<Tarea> tareas) {
        if (modelo == null) return; 
        modelo.setRowCount(0);
        
        // Determina si se debe incluir la columna "Responsables" (solo para dueños/secretarias)
        boolean incluyeResponsable = usuario != null && usuario.puedeEditar();
        
        for (Tarea tarea : tareas) {
            int indiceSimulado = modelo.getRowCount() + 1; 
            Object[] row;
            
            // FILA DE DATOS: (ID, Tarea, Fecha, Estado, Prioridad, [Responsables], Workspace, Elemento)
            if (incluyeResponsable) {
                row = new Object[]{indiceSimulado, tarea.getTarea(), tarea.getFecha(),
                                   tarea.getEstado(), tarea.getPrioridad(),
                                   tarea.getResponsable(), tarea.getWorkspace(), tarea.getElemento()}; 
            } else {
                row = new Object[]{indiceSimulado, tarea.getTarea(), tarea.getFecha(),
                                   tarea.getEstado(), tarea.getPrioridad(),
                                   tarea.getWorkspace(), tarea.getElemento()};
            }
            modelo.addRow(row);
        }
        
        // <<<< ELIMINAR ESTA LÍNEA ES EL FIX PRINCIPAL >>>>
        // if (tabla != null) ocultarColumnaID();
        // Al quitarla, solo se oculta la columna en la configuración inicial,
        // y las actualizaciones de datos ya no tocan el modelo de columnas.
    }
    
    public void addGuardarCambiosListener(ActionListener listener) {
        for (ActionListener al : jButton1.getActionListeners()) jButton1.removeActionListener(al);
        jButton1.addActionListener(listener);
    }
    
    public DefaultTableModel getTableModel() {
        if (tabla != null && tabla.isEditing()) tabla.getCellEditor().stopCellEditing();
        return modelo; 
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public void detenerEdicion() {
        if (tabla != null && tabla.isEditing()) tabla.getCellEditor().stopCellEditing();
    }
    
    // --- Métodos de Filtros ---

    public void llenarFiltroElementos(java.util.List<String> nombres) {
        jcbFiltroElemento.removeAllItems();
        jcbFiltroElemento.addItem("Todos");
        for (String nombre : nombres) {
            if (nombre != null && !nombre.trim().equalsIgnoreCase("Todos")) { 
                jcbFiltroElemento.addItem(nombre);
            }
        }
    }

    public String getElementoSeleccionado() {
        Object selected = jcbFiltroElemento.getSelectedItem();
        return selected != null ? selected.toString() : "Todos"; 
    }

    public void addFiltroElementoListener(ActionListener listener) {
        for (ActionListener al : jcbFiltroElemento.getActionListeners()) jcbFiltroElemento.removeActionListener(al);
        jcbFiltroElemento.addActionListener(listener);
    }

    public void llenarFiltroEstados() {
        jcbFiltroEstado.removeAllItems();
        jcbFiltroEstado.addItem("Todos"); 
        jcbFiltroEstado.addItem("Pendiente");
        jcbFiltroEstado.addItem("En Proceso");
        jcbFiltroEstado.addItem("Completado");
    }

    public String getEstadoSeleccionado() {
        Object selected = jcbFiltroEstado.getSelectedItem();
        return selected != null ? selected.toString() : "Todos"; 
    }

    public void addFiltroEstadoListener(ActionListener listener) {
        for (ActionListener al : jcbFiltroEstado.getActionListeners()) jcbFiltroEstado.removeActionListener(al);
        jcbFiltroEstado.addActionListener(listener);
    }
}