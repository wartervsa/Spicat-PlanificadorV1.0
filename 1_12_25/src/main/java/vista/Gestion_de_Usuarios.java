package vista;

import controlador.ControladorEncargado;
import java.awt.Component;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.ListCellRenderer;
import modelo.DAO.UsuarioDao;
import modelo.entidades.Usuario;
import java.util.ArrayList;

public class Gestion_de_Usuarios extends javax.swing.JFrame {
    
 private DefaultListModel<Usuario> modeloLista;
    private List<Usuario> listaUsuarios;
    private UsuarioDao usuarioDAO;
    
   //llamo al controlador princñl 
    private ControladorEncargado controlador;
    
    
    public Gestion_de_Usuarios(ControladorEncargado controlador) {
        initComponents();
        Configurador.configurar(this);
        this.controlador = controlador;
        
  
           
           
        usuarioDAO = new UsuarioDao();
        modeloLista = new DefaultListModel<>();
        jListUsuarios.setModel(modeloLista); // asignamos el modelo

        // Renderer para mostrar cada usuario en multilinea
        jListUsuarios.setCellRenderer(new ListCellRenderer<Usuario>() {
            @Override
            public Component getListCellRendererComponent(JList<? extends Usuario> list, Usuario value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JTextArea area = new JTextArea(
               "NOMBRE       : " + value.getNombre() + "\n" +
               "APELLIDO     : " + value.getApellido() + "\n" +
               "ROL          : " + value.getRol() + "\n" +
               "AREA         : " + value.getArea() + "\n" +
               "ESPECIALIDAD : " + ((value.getEspecialidad() == null || value.getEspecialidad().isEmpty()) ? "Ninguna" : value.getEspecialidad()) + "\n" +
               "CORREO       : " + value.getCorreo() + "\n" +
               "CONTRASEÑA      : " + value.getContrasena() + "\n" +


              // "ESPECIALIDAD : " + (value.getEspecialidad() == null ? "Ninguna" : value.getEspecialidad()) + "\n" +
                "------------------------------------------------------------------------------"
               );
                area.setLineWrap(true);
                area.setWrapStyleWord(true);
                area.setOpaque(true);

                if (isSelected) {
                    area.setBackground(list.getSelectionBackground());
                    area.setForeground(list.getSelectionForeground());
                } else {
                    area.setBackground(list.getBackground());
                    area.setForeground(list.getForeground());
                }
                return area;
            }
        });

      cargarUsuarios(); 
    }
        // -------------------- MÉTODOS PÚBLICOS PARA CONTROLADOR --------------------

    public JButton getBotonEliminar() {
        return BtnEliminar;
    }

    public Usuario getUsuarioSeleccionado() {
        int index = jListUsuarios.getSelectedIndex();
        if (index == -1) return null;
        return listaUsuarios.get(index);
    }

   public void cargarUsuarios() {    
    modeloLista.clear();
    listaUsuarios = new ArrayList<>(); // lista filtrada

    List<Usuario> todos = usuarioDAO.obtenerUsuarios();
    for (Usuario usuario : todos) {
        if (usuario.getRol().equalsIgnoreCase("miembro") || usuario.getRol().equalsIgnoreCase("secret")) {  
            listaUsuarios.add(usuario);     // <-- guardo solo los filtrados
            modeloLista.addElement(usuario); // <-- agrego al JList
            }
        }
   } 


    public void mostrarMensaje(String mensaje, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensaje, titulo, tipo);
    }

    public UsuarioDao getUsuarioDAO() {
        return usuarioDAO;
    }
    

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        BtnEliminar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jListUsuarios = new javax.swing.JList<>();
        jLabel1 = new javax.swing.JLabel();
        jButtonREFRESCAR = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(51, 51, 0));

        jButton1.setBackground(new java.awt.Color(0, 102, 51));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Volver");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(0, 102, 51));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("AGREGAR USUARIO");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        BtnEliminar.setBackground(new java.awt.Color(255, 102, 102));
        BtnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        BtnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        BtnEliminar.setText("ELIMINAR USUARIO");

        jScrollPane1.setViewportView(jListUsuarios);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("GESTOR DE USUARIOS");

        jButtonREFRESCAR.setBackground(new java.awt.Color(0, 102, 51));
        jButtonREFRESCAR.setForeground(new java.awt.Color(255, 255, 255));
        jButtonREFRESCAR.setText("Refrescar");
        jButtonREFRESCAR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonREFRESCARActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jButtonREFRESCAR)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton1)
                .addGap(24, 24, 24))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(196, 196, 196)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(176, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(BtnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(143, 143, 143))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 364, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButtonREFRESCAR))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 21, Short.MAX_VALUE)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BtnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(53, 53, 53))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        controlador.cargarAgregarUsuario(); 
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButtonREFRESCARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonREFRESCARActionPerformed
        cargarUsuarios();// TODO add your handling code here:
    }//GEN-LAST:event_jButtonREFRESCARActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
         this.dispose(); // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

   

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnEliminar;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButtonREFRESCAR;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JList<Usuario> jListUsuarios;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
