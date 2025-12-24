package vista;

import controlador.ControladorAsignadorDeTarea;
import java.awt.event.MouseEvent;
import modelo.DAO.TareaDao;
import modelo.entidades.Tarea;
import modelo.entidades.Usuario;
import modelo.DAO.UsuarioDao;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Calendar;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseEvent;
import java.awt.Point;
import javax.swing.JTable;

public class AsignacionDeTarea extends javax.swing.JFrame {
    
    private DefaultTableModel dtm;
    private Object[] tb = new Object[6]; 
    private int filaseleccionada;
    private Usuario usuario;
    private ControladorAsignadorDeTarea controller;
    private DefaultListModel<String> modeloNotificaciones = new DefaultListModel<>();
    private List<Usuario> usuariosDelWorkspace;
 
    SimpleDateFormat dateformat = new SimpleDateFormat("dd/MM/yyyy");
   
    // --- CONSTRUCTOR CORREGIDO ---
    public AsignacionDeTarea() {
        // 1. PRIMERO inicializamos los componentes gráficos
        initComponents(); 
        
        // 2. LUEGO configuramos lo demás (Evita el error NullPointerException)
        Configurador.configurar(this);
        
        // Asegurarse de que tabla1 no sea nula antes de obtener el modelo
        if (tabla1 != null) {
            dtm = (DefaultTableModel) tabla1.getModel();
        }
        
        // Asegurarse de que JList no sea nula
        if (JList != null) {
            JList.setModel(modeloNotificaciones);
        }
        
        // 3. FINALMENTE aplicamos las restricciones de fecha
        configurarRestriccionesFecha();
        // Esto mas lo comente por que no me dejatba editar las tareas
        //configurarToolTipsTabla();
    }
    // --- MÉTODO NUEVO PARA RESTRINGIR FECHAS ---
    private void configurarRestriccionesFecha() {
        // Verificamos que jfecha (el JDateChooser) exista antes de usarlo
        if (jfecha != null) {
            Date hoy = new Date();
            
            // Bloquear fechas pasadas
            jfecha.setMinSelectableDate(hoy);
            
            // Bloquear fechas muy futuras (Ej: 1 año)
            Calendar c = Calendar.getInstance();
            c.setTime(hoy);
            c.add(Calendar.YEAR, 1);
            jfecha.setMaxSelectableDate(c.getTime());
        } else {
            System.err.println("Advertencia: El componente jfecha es nulo. Verifique initComponents.");
        }
    }
    // Lo comente por que no me dejaba editar mis tareas 
    /*private void configurarToolTipsTabla() {
        tabla1 = new JTable(dtm) {
            @Override
            public String getToolTipText(MouseEvent event) {
                Point p = event.getPoint();
                int row = rowAtPoint(p);
                int col = columnAtPoint(p);

                // CORRECCIÓN: Si está en la columna visible 0 (Tarea), lee el dato de la columna 1 (Tarea)
                if (row >= 0 && col == 0) { 
                    Object value = dtm.getValueAt(row, 0); 
                    if (value != null) {
                        return value.toString(); 
                    }
                }
                return super.getToolTipText(event);
            }
        };
}*/
    
//Nuevos metodos de Jhoel integrados:
    public void setController(ControladorAsignadorDeTarea controller){
        this.controller= controller;
    }    
    // ----------------------------------------------------------------------
    // 4. NUEVOS MÉTODOS PÚBLICOS DE COMUNICACIÓN (Llamados por el Controller)
    // ----------------------------------------------------------------------

    // 2. Para poblar la tabla
public void cargarTareasEnTabla(List<Tarea> tareas) {
    dtm.setRowCount(0); 
    
    if (tareas != null) {
        for (Tarea t : tareas) {
            // CORREGIR ESTE ORDEN:
            tb[0] = t.getTarea();       // Col 1: Tarea
            tb[1] = t.getResponsable(); // Col 2: Responsable (Area)
            tb[2] = t.getNombre();    // Col 3: Nombre (Asignado)
            tb[3] = t.getEstado();      // Col 4: Estado (BUG CORREGIDO)
            tb[4] = t.getFecha();       // Col 5: Vencimiento (BUG CORREGIDO)
            tb[5] = t.getPrioridad();   // Col 6: Prioridad (BUG CORREGIDO)
            dtm.addRow(tb);
        }
    }
}

    // 3. Para poblar los ComboBoxes de Usuarios
   // (El método del bug de "Estado" que ya corregimos)
public void poblarComboboxUsuarios(List<Usuario> usuarios) {
    this.usuariosDelWorkspace = usuarios; // <-- Guardar la lista filtrada
    
    combobox1.removeAllItems();
    comboboxsec1.removeAllItems();
    
    // (Corregir combobox2 - ESTADO)
    combobox2.removeAllItems();
    combobox2.addItem("Pendiente");
    combobox2.addItem("En Proceso");
    combobox2.addItem("Completado");
    
    // Llenar combobox1 (Áreas) DINÁMICAMENTE
    List<String> areas = new ArrayList<>();
    for (Usuario u : usuarios) {
        if (!areas.contains(u.getArea()) && !u.getRol().equalsIgnoreCase("Dueño")) { // Excluir al Dueño 
            areas.add(u.getArea());
        }
    }
    
    for (String area : areas) {
        combobox1.addItem(area);
    }
    
    // (Llamar al método de filtrado la primera vez)
    actualizarNombresPorArea();
}
    // Este método reemplaza tu antiguo "cargarSubOpciones"
private void actualizarNombresPorArea() {
    String areaSeleccionada = (String) combobox1.getSelectedItem();
    comboboxsec1.removeAllItems();
    
    if (areaSeleccionada == null || this.usuariosDelWorkspace == null) {
        return;
    }
    
    for (Usuario u : this.usuariosDelWorkspace) {
        if (u.getArea().equals(areaSeleccionada)) {
            // Si es Docente, mostrar especialidad, si no, nombre completo
            /*if (areaSeleccionada.equalsIgnoreCase("Docente") && u.getEspecialidad() != null) {
                comboboxsec1.addItem(u.getEspecialidad()); // ej: "Biologia"
            } else {
                comboboxsec1.addItem(u.getNombre() + " " + u.getApellido()); // ej: "Camila Morales"
            }*/
            // Ay que eliminar el if de arriba que comente ya que la logica esta mal, solo eso.
             comboboxsec1.addItem(u.getNombre() + " " + u.getApellido()); // ej: "Camila Morales"
        }
    }
}


    

    private void verificarVencimientos() { //metodopara verificar vencimiento
    
    Date hoy = new Date();    
    for (int i = 0; i < dtm.getRowCount(); i++) {
        try {
            
            Date fecha = dateformat.parse(dtm.getValueAt(i, 4).toString()); //DA EL VALOR DE LA FECHA PUESTA EN LA TABLA
            
            if (fecha.before(hoy)) {            // COMPARA FECHAS
                String tareaVencida = dtm.getValueAt(i, 0).toString();
                String cargo1 = dtm.getValueAt(i, 2).toString();
                
                modeloNotificaciones.addElement("⚠ La tarea '" + tareaVencida +" de "+cargo1+ "' ha vencido."); //AGREGA AL JLIST
                
            }
        } catch (Exception ex) {
            // ignorar errores de parseo
        }
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        txttarea = new javax.swing.JTextField();
        combobox1 = new javax.swing.JComboBox<>();
        combobox2 = new javax.swing.JComboBox<>();
        combobox3 = new javax.swing.JComboBox<>();
        jfecha = new com.toedter.calendar.JDateChooser();
        txtTarea = new javax.swing.JButton();
        txtEditar = new javax.swing.JButton();
        txtModificar = new javax.swing.JButton();
        txtterminar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        comboboxsec1 = new javax.swing.JComboBox<>();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        JList = new javax.swing.JList<>();
        //tabla1 = new javax.swing.JTable();
        // CREACIÓN DE LA TABLA CON TOOLTIP PERSONALIZADO
        tabla1 = new javax.swing.JTable() {
            // Sobrescribimos el método getToolTipText DENTRO de la instancia de la tabla
            public String getToolTipText(java.awt.event.MouseEvent e) {
                java.awt.Point p = e.getPoint();
                int rowIndex = rowAtPoint(p);
                int colIndex = columnAtPoint(p);

                // Índice de la columna Tarea (Descripción) = 0
                int DESCRIPCION_COLUMNA = 0; 

                if (rowIndex != -1 && colIndex == DESCRIPCION_COLUMNA) {
                    Object valor = getValueAt(rowIndex, colIndex);
                    if (valor != null) {
                        // Muestra el texto completo si el mouse está sobre la descripción
                        return valor.toString();
                    }
                }
                return super.getToolTipText(e);
            }
        };
        

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        
        

        // 🎨 ESTILO DEL PANEL PRINCIPAL
        jPanel1.setBackground(new java.awt.Color(61,56,33));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        // 🎨 ESTILO DEL TABBED PANE
        jTabbedPane1.setBackground(new java.awt.Color(61,56,33));
        jTabbedPane1.setForeground(new java.awt.Color(210, 180, 130));

        // 🎨 ESTILO DEL PANEL 2 (REGISTRO)
        jPanel2.setBackground(new java.awt.Color(61,56,33));

        // 🎨 ESTILO DEL CAMPO DE TEXTO
        txttarea.setBackground(new java.awt.Color(84,63,63));
        txttarea.setForeground(new java.awt.Color(240, 240, 240));
        txttarea.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(100, 100, 100)));
        txttarea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttareaActionPerformed(evt);
            }
        });

        // 🎨 ESTILO DE LOS COMBOBOX
        combobox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Docentes ", "Secretaria", "Marketing", "Auxiliar", "Coordinador Academico", "Soporte Tecnico" }));
        combobox1.setBackground(new java.awt.Color(84,63,63));
        combobox1.setForeground(new java.awt.Color(240, 240, 240));
        combobox1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(100, 100, 100)));
        combobox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                combobox1ActionPerformed(evt);
            }
        });

        combobox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pendiente", "En Proceso", "Completada" }));
        combobox2.setBackground(new java.awt.Color(84,63,63));
        combobox2.setForeground(new java.awt.Color(240, 240, 240));
        combobox2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(100, 100, 100)));

        combobox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Alta ", "Media", "Baja", "Critica" }));
        combobox3.setBackground(new java.awt.Color(84,63,63));
        combobox3.setForeground(new java.awt.Color(240, 240, 240));
        combobox3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(100, 100, 100)));

        // 🎨 ESTILO DEL DATE CHOOSER
        jfecha.setBackground(new java.awt.Color(84,63,63));
        jfecha.setForeground(new java.awt.Color(240, 240, 240));
        jfecha.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(100, 100, 100)));
        jfecha.setDateFormatString("dd/MM/yyyy");

        // 🎨 ESTILO DE LOS BOTONES
        txtTarea.setBackground(new java.awt.Color(46,47,81));
        txtTarea.setForeground(new java.awt.Color(240, 240, 240));
        txtTarea.setFont(new java.awt.Font("Segoe UI", 1, 12));
        txtTarea.setText("Agregar Tarea");
        txtTarea.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        txtTarea.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtTarea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTareaActionPerformed(evt);
            }
        });

        txtEditar.setBackground(new java.awt.Color(46,47,81));
        txtEditar.setForeground(new java.awt.Color(240, 240, 240));
        txtEditar.setFont(new java.awt.Font("Segoe UI", 1, 12));
        txtEditar.setText("Editar Tarea");
        txtEditar.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        txtEditar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtEditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEditarActionPerformed(evt);
            }
        });

        txtModificar.setBackground(new java.awt.Color(46,47,81));
        txtModificar.setForeground(new java.awt.Color(240, 240, 240));
        txtModificar.setFont(new java.awt.Font("Segoe UI", 1, 12));
        txtModificar.setText("Actualizar");
        txtModificar.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        txtModificar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        txtModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtModificarActionPerformed(evt);
            }
        });

        txtterminar.setBackground(new java.awt.Color(46,47,81));
        txtterminar.setForeground(new java.awt.Color(240, 240, 240));
        txtterminar.setFont(new java.awt.Font("Segoe UI", 1, 12));
        txtterminar.setText("borrar tarea");
        txtterminar.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        txtterminar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        //Revisar el codigo de aqui abajo hare 2 veces esto , estoy provando:
        txtterminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtterminarActionPerformed(evt);
            }
        });

// Inicialización del nuevo botón
btnBorrarElemento = new javax.swing.JButton();
btnBorrarElemento.setBackground(new java.awt.Color(255,0,0));
btnBorrarElemento.setForeground(new java.awt.Color(240, 240, 240));
btnBorrarElemento.setFont(new java.awt.Font("Segoe UI", 1, 12));
btnBorrarElemento.setText("Borrar todas las tareas");
btnBorrarElemento.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
btnBorrarElemento.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

// Configurar posición (ajusta las coordenadas según tu diseño)
btnBorrarElemento.setBounds(120, 458, 150, 34); // Ejemplo de coordenadas (x, y, ancho, alto)
// Añadir al panel principal 
jPanel2.add(btnBorrarElemento); 
// 3. Añadir el Listener de Eventos (Action Performed)
btnBorrarElemento.addActionListener(new java.awt.event.ActionListener() {
    public void actionPerformed(java.awt.event.ActionEvent evt) {
        btnBorrarElementoActionPerformed(evt);
    }
});
        

        // 🎨 ESTILO DE LA TABLA
        tabla1.setBackground(new java.awt.Color(84,63,63));
        tabla1.setForeground(new java.awt.Color(240, 240, 240));
        tabla1.setFont(new java.awt.Font("Segoe UI", 0, 12));
        tabla1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(100, 100, 100)));
        tabla1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tarea", "Responsable", "Nombre", "Estado", "Vencimiento ", "Prioridad"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        
        // 🎨 ESTILO DEL ENCABEZADO DE LA TABLA
        tabla1.getTableHeader().setBackground(new java.awt.Color(61,56,33));
        tabla1.getTableHeader().setForeground(new java.awt.Color(210, 180, 130));
        tabla1.getTableHeader().setFont(new java.awt.Font("Segoe UI", 1, 12));
        
        jScrollPane1.setViewportView(tabla1);
        jScrollPane1.getViewport().setBackground(new java.awt.Color(84,63,63));

        // 🎨 ESTILO DE LAS ETIQUETAS
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel1.setForeground(new java.awt.Color(240, 240, 240));
        jLabel1.setText("Tarea :");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel2.setForeground(new java.awt.Color(240, 240, 240));
        jLabel2.setText("Responsable :");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel3.setForeground(new java.awt.Color(240, 240, 240));
        jLabel3.setText(" Estado :");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel4.setForeground(new java.awt.Color(240, 240, 240));
        jLabel4.setText("Vencimiento :");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel5.setForeground(new java.awt.Color(240, 240, 240));
        jLabel5.setText("Prioridad:");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel6.setForeground(new java.awt.Color(240, 240, 240));
        jLabel6.setText("Lista de tareas :");

        // 🎨 ESTILO DEL COMBOBOX SECUNDARIO
        comboboxsec1.setBackground(new java.awt.Color(84,63,63));
        comboboxsec1.setForeground(new java.awt.Color(240, 240, 240));
        comboboxsec1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(100, 100, 100)));
        comboboxsec1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboboxsec1ActionPerformed(evt);
            }
        });
        

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap(16, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(txttarea, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(comboboxsec1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(combobox1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(combobox2, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jfecha, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(combobox3, javax.swing.GroupLayout.PREFERRED_SIZE, 123, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addGap(24, 24, 24))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(txtterminar)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(txtTarea, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtEditar, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE))))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 764, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 10, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGap(10, 10, 10)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel2)
                                .addComponent(jLabel5)))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                            .addContainerGap()
                            .addComponent(jLabel1)))
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jfecha, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(combobox2, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(combobox1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txttarea))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(comboboxsec1, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(combobox3, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 21, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTarea)
                    .addComponent(txtEditar)
                    .addComponent(txtModificar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtterminar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(19, 19, 19))
        );

        jTabbedPane1.addTab("Registro", jPanel2);

        // 🎨 ESTILO DEL PANEL 3 (NOTIFICACIONES)
        jPanel3.setBackground(new java.awt.Color(61,56,33));

        // 🎨 ESTILO DE LA LISTA
        JList.setBackground(new java.awt.Color(84,63,63));
        JList.setForeground(new java.awt.Color(240, 240, 240));
        JList.setFont(new java.awt.Font("Segoe UI", 0, 12));
        JList.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { " " };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane2.setViewportView(JList);
        jScrollPane2.getViewport().setBackground(new java.awt.Color(84,63,63));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 768, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 493, Short.MAX_VALUE)
                .addContainerGap())
        );
        //Comentando lo de abajo para que ya no aparezca ese panel de notificaciones linea 543
        //jTabbedPane1.addTab("Notificaciones", jPanel3);

        jPanel1.add(jTabbedPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 780, 540));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 802, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txttareaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttareaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txttareaActionPerformed
    //Tenia que eliminarlo para colocar el modificado 
    /*private void txtterminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtterminarActionPerformed
       if (tabla1.getSelectedRow()== -1){       //compara si no selecciona nada
            
            JOptionPane.showMessageDialog(null,"seleccione el elementoa eliminar","ERROR",JOptionPane.ERROR_MESSAGE);
        }else{
             String tareaEliminada = dtm.getValueAt(tabla1.getSelectedRow(),0).toString(); 
             String cargo2 = dtm.getValueAt(tabla1.getSelectedRow(),2).toString(); 
             dtm.removeRow(tabla1.getSelectedRow());       //REMUEVE LA FILA
             modeloNotificaciones.addElement("Tarea eliminada: " + tareaEliminada + " de " +cargo2 );// MUESTRA EN EL JLIST
            
        }
                                                 
    }*/
//GEN-LAST:event_txtterminarActionPerformed
    //Por este:
    // Si tienes un botón llamado txtBorrar o similar
private void txtterminarActionPerformed(java.awt.event.ActionEvent evt) {
    int fila = getFilaSeleccionada();
    if (controller != null) {
        controller.eliminarTareaSeleccionada(fila);
    } else {
        JOptionPane.showMessageDialog(this, "El controlador no está inicializado.", "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    // En Vista/AsignacionDeTarea.java este es el correcto pero por si acaso comente lo de arriba ya que lo
    //lo repmplaze
private void txtTareaActionPerformed(java.awt.event.ActionEvent evt) {
    // ... (obtener controller)
    if (controller == null) {
        JOptionPane.showMessageDialog(this, "El controlador no está inicializado.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // 1. Recolección de Datos
    String tareaDesc = txttarea.getText();
    
    
    // --- CORRECCIÓN DE DATOS ---
    String areaResponsable = (String) combobox1.getSelectedItem(); // (ej: "Docente")
    String nombreResponsable = (String) comboboxsec1.getSelectedItem(); // (ej: "Biologia" o "Roberto Quispe")
    // ---------------------------
    //Falta que recoja los datos del estado de la tarea, hay que colocar:
    // --- ¡AQUÍ ESTÁ LA CORRECCIÓN! ---
    // Recoger el estado del combobox2
    String estado = (String) combobox2.getSelectedItem();

    String prioridad = (String) combobox3.getSelectedItem();
    String fecha = "";
    if (jfecha.getDate() != null) {
        fecha = dateformat.format(jfecha.getDate());
    }

    // 2. Llamada al Controlador con los datos correctos
    controller.agregarNuevaTarea(tareaDesc, areaResponsable, nombreResponsable, fecha, prioridad, estado);
}

    
//GEN-LAST:event_txtTareaActionPerformed
        
    public void buscarUsuario(String nombre) {
        UsuarioDao usuariosDao = new UsuarioDao();
        List<Usuario> usuarios = usuariosDao.obtenerUsuarios();
        
        for (Usuario usuarioOtro: usuarios) {
            
            if(nombre != null && nombre.equals(usuarioOtro.getNombre())) {
                usuario = usuarioOtro;
            }
        }
    }
    
    private void txtEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEditarActionPerformed
            
        int fila = getFilaSeleccionada();
    if (controller != null) {
        // Lógica movida al Controller
        controller.editarTareaSeleccionada(fila); 
    } else {
        JOptionPane.showMessageDialog(this, "El controlador no está inicializado.", "Error", JOptionPane.ERROR_MESSAGE);
    }
       
    }//GEN-LAST:event_txtEditarActionPerformed

    // En src/main/java/vista/AsignacionDeTarea.java

private void txtModificarActionPerformed(java.awt.event.ActionEvent evt) {
    
    int fila = getFilaSeleccionada();

    // 1. Obtener los 4 datos antiguos (para buscar la tarea de forma única)
    String oldTarea = obtenerDescripcionDeTareaSeleccionada(fila);
    String oldResponsable = obtenerResponsableDeTareaSeleccionada(fila);
    String oldFecha = obtenerFechaDeTareaSeleccionada(fila);
    // ARGUMENTO FALTANTE AÑADIDO: oldNombre
    String oldNombre = obtenerNombreDeTareaSeleccionada(fila); 

    // 2. Obtener los 6 datos nuevos (de los campos de edición)
    String newTarea = getTxtTarea();
    String newResponsable = getResponsableSeleccionado();
    // El 'newNombre' es el mismo que el 'oldNombre', ya que este campo no se edita en la vista.
    String newNombre = obtenerNombreDeTareaSeleccionada(fila); 
    String newEstado = obtenerNuevoEstado(); 
    String newFecha = getFechaSeleccionadaStr();
    String newPrioridad = getPrioridadSeleccionada();

    if (controller != null) {
        // LLAMADA CORREGIDA: Ahora pasa 4 argumentos de búsqueda + 6 de datos nuevos + 1 int = 11 argumentos
        controller.actualizarTareaCompleta(
            // Argumentos de Búsqueda (4 Strings)
            oldTarea, oldResponsable, oldFecha, oldNombre, 
            
            // Argumentos de Datos Nuevos (6 Strings)
            newTarea, newResponsable, newNombre, newEstado, newFecha, newPrioridad, 
            
            // Argumento de la Fila (1 int)
            fila
        );
    } else {
        JOptionPane.showMessageDialog(this, "El controlador no está inicializado.", "Error", JOptionPane.ERROR_MESSAGE);
    }
}//GEN-LAST:event_txtModificarActionPerformed

    /*private void combobox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_combobox1ActionPerformed
    
    String categoriaSeleccionada = (String) combobox1.getSelectedItem();
    cargarSubOpciones(categoriaSeleccionada); 
    }*/
    //GEN-LAST:event_combobox1ActionPerformed
    // Conectar el ActionListener de combobox1
private void combobox1ActionPerformed(java.awt.event.ActionEvent evt) {
    // ESTO REEMPLAZA TU LÓGICA "HARDCODEADA"
    actualizarNombresPorArea();
}

    private void comboboxsec1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboboxsec1ActionPerformed
    }
    // Agregando los metodos exclusivos para la vista de AsignacionDeTarea.Nuevos Métodos de Acceso:

// --- Métodos de la Vista para obtener información del controlador ---
public int getFilaSeleccionada() {
    return tabla1.getSelectedRow();
}

// Métodos para obtener los datos de la tarea seleccionada (DATOS ANTIGUOS)
// Usados por el Controller para identificar la tarea en la base de datos
public String obtenerDescripcionDeTareaSeleccionada(int fila) {
    return dtm.getValueAt(fila, 0).toString(); // Columna 0: Tarea
}

public String obtenerResponsableDeTareaSeleccionada(int fila) {
    return dtm.getValueAt(fila, 1).toString(); // Columna 1: Responsable
}

public String obtenerNombreDeTareaSeleccionada(int fila) {
    return dtm.getValueAt(fila, 2).toString(); // Columna 2: Nombre
}

public String obtenerEstadoDeTareaSeleccionada(int fila) {
    return dtm.getValueAt(fila, 3).toString(); // Columna 3: Estado
}

public String obtenerFechaDeTareaSeleccionada(int fila) {
    return dtm.getValueAt(fila, 4).toString(); // Columna 4: Fecha
}

public String obtenerPrioridadDeTareaSeleccionada(int fila) {
    return dtm.getValueAt(fila, 5).toString(); // Columna 5: Prioridad
}

// Métodos para obtener los nuevos datos de los campos de entrada (DATOS NUEVOS)
public String getTxtTarea() {
    return txttarea.getText().trim();
}

public String getResponsableSeleccionado() {
    return (String) combobox1.getSelectedItem(); // Suponiendo combobox1 es Responsable
}

public String getPrioridadSeleccionada() {
    return (String) combobox3.getSelectedItem(); //
}

public String obtenerNuevoEstado() {
    return (String) combobox2.getSelectedItem(); //
}

public String getFechaSeleccionadaStr() {
    // Necesitas tu SimpleDateFormat para formatear la fecha del JDateChooser
    Date fecha = jfecha.getDate();
    return (fecha != null) ? dateformat.format(fecha) : null;
}




// Método que el Controller llama para cargar los datos en la Vista (botón Editar)
public void cargarDatosParaEdicion(String tarea, String responsable, String nombre, String estado, String fecha, String prioridad) {
    txttarea.setText(tarea);
    // Para el nombre, solo lo pones en un campo si tienes uno dedicado.
    // Si no, solo se usan los campos de Responsable, Prioridad, Estado y Fecha.
    
    // Configurar ComboBoxes
    combobox1.setSelectedItem(responsable); // Responsable
    combobox2.setSelectedItem(prioridad);  // Prioridad
    combobox3.setSelectedItem(estado);     // Estado (el que te interesaba)
    
    // Configurar JDateChooser
    try {
        java.util.Date fechaDate = dateformat.parse(fecha);
        jfecha.setDate(fechaDate);
    } catch (Exception e) {
        // En caso de error de formato de fecha
        jfecha.setDate(null);
    }
}

// Método de utilidad para el Controller (limpia los campos después de una operación)
public void limpiarCamposAsignacion() {
    txttarea.setText("");
    combobox1.setSelectedIndex(-1);
    combobox2.setSelectedIndex(-1);
    combobox3.setSelectedIndex(-1);
    jfecha.setDate(null);
    tabla1.clearSelection();
}
// ... (Otros métodos de la vista)

// MÉTODO AÑADIDO: Permite al Controlador mostrar mensajes al usuario
public void mostrarMensaje(String mensaje, String titulo, int tipo) {
    JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
}

// ... (Resto de la clase)

// El método de la Vista para actualizar la tabla, que simplemente llama al Controller
public void actualizarTablaDespuesDeCambio() {
    if (controller != null) {
        controller.cargarDatosIniciales(); // Asume que este método existe en el Controller para refrescar la tabla
    }
}

// Método de acción para el nuevo botón
private void btnBorrarElementoActionPerformed(java.awt.event.ActionEvent evt) {                                             
    if (controller != null) {
        // Llama al nuevo método del controlador
        controller.eliminarTareasDelElementoActual();
    }
}
    
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {

        
       java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AsignacionDeTarea().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JList<String> JList;
    private javax.swing.JComboBox<String> combobox1;
    private javax.swing.JComboBox<String> combobox2;
    private javax.swing.JComboBox<String> combobox3;
    private javax.swing.JComboBox<String> comboboxsec1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private com.toedter.calendar.JDateChooser jfecha;
    private javax.swing.JTable tabla1;
    private javax.swing.JButton txtEditar;
    private javax.swing.JButton txtModificar;
    private javax.swing.JButton txtTarea;
    private javax.swing.JTextField txttarea;
    private javax.swing.JButton txtterminar;
    // End of variables declaration//GEN-END:variables
    //Añadiendo nuevo Boton
    private javax.swing.JButton btnBorrarElemento;
}