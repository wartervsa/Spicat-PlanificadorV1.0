/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;


import modelo.entidades.Usuario;
import javax.swing.JOptionPane;
import vista.Gestion_de_Usuarios;

/**
 *
 * @author PC
 */
public class ControladorGestorUsuario {
    private Gestion_de_Usuarios vista;
    
public void cargarGestorUsuarios() {
    vista.setVisible(true);  // muestra la ventana que ya tienes
    vista.cargarUsuarios();   // recarga la lista de usuarios
}
   
    public ControladorGestorUsuario(Gestion_de_Usuarios vista) {
        this.vista = vista;
        inicializar();
    }

    private void inicializar() {
        vista.getBotonEliminar().addActionListener(e -> eliminarUsuario());
        
    }

    private void eliminarUsuario() {
        Usuario usuario = vista.getUsuarioSeleccionado();
        if (usuario == null) {
            vista.mostrarMensaje("Seleccione un usuario para eliminar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                vista,
                "¿Está seguro que desea eliminar a:\n"
                + usuario.getNombre() + " - " + usuario.getRol() + "?\n\n"
                + "Antes de eliminar, asegúrese de que el usuario no tenga tareas asignadas.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean eliminado = vista.getUsuarioDAO().eliminarUsuario(usuario);

            if (eliminado) {
                vista.cargarUsuarios();
                vista.mostrarMensaje("Usuario eliminado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                vista.mostrarMensaje("Error al eliminar usuario.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    }
 
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

