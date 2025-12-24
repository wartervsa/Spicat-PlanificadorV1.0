/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;


import java.util.LinkedList;
//import java.util.LinkedList;
import java.util.List;
import vista.AgregarUsuario;
import modelo.DAO.UsuarioDao;
import modelo.entidades.Usuario;
import javax.swing.JOptionPane;
import vista.Gestion_de_Usuarios;

/**
 *
 * @author PC
 */
public class ControladorAgreUsu {
    private AgregarUsuario vista;  // Referencia a la vista
    private UsuarioDao modelo;     // Referencia al DAO
    private Gestion_de_Usuarios ventanaPrincipal;
    
       public ControladorAgreUsu(AgregarUsuario vista) {
        this.vista = vista;
        this.modelo = new UsuarioDao();
        inicializar();
    }
       
       

    private void inicializar() {
        // Aquí podemos agregar listeners o configuraciones iniciales
        // Por ejemplo, el botón "Registrar"
        vista.getBotonRegistrar().addActionListener(e -> agregarUsuario());
    }

    private void agregarUsuario() {
        try {
            String nombre = vista.getNombre().trim();
            String apellido = vista.getApellido().trim();
            String area = vista.getArea();
            String especialidad = vista.getEspecialidad().trim();

            if (nombre.isEmpty() || apellido.isEmpty() || area.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "Complete todos los campos requeridos.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Definir rol
            String rol;
            if (vista.getArea().toString()=="Secretaria"){
                rol = "secret";
            } else {
                rol = "miembro";
            }
          

            // Generar correo automático
            String correo = area + "_" + nombre + "@gmail." + rol;

            // Generar contraseña aleatoria (usando método de la vista)
            String contrasena = vista.generarContrasenaAleatoria();

            // Crear usuario
            Usuario nuevoUsuario = new Usuario(correo, contrasena, nombre, apellido, area, rol, especialidad);
            nuevoUsuario.setWorkspacesAsignados(new java.util.LinkedList<>());
          
            
            

            // Guardar en DAO

            List<Usuario> usuarios = new LinkedList<>(modelo.obtenerUsuarios());
            usuarios.add(nuevoUsuario);
            modelo.guardarUsuarios(usuarios);
            
            //modelo.agregarUsuario(nuevoUsuario);

            JOptionPane.showMessageDialog(vista, 
                "Usuario registrado correctamente.\nCorreo: " + correo + "\nContraseña: " + contrasena,
                "Éxito", JOptionPane.INFORMATION_MESSAGE);

            // Limpiar campos
            vista.limpiarCampos();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(vista, "Error al registrar usuario: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
