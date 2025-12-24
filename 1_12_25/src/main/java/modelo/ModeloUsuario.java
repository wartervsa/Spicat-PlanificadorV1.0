package modelo;

import modelo.entidades.Usuario;
import java.util.List; // Usamos List en lugar de LinkedList para mayor flexibilidad
import modelo.DAO.UsuarioDao;

public class ModeloUsuario {
    private Usuario usuario;
    private UsuarioDao daoUsuario;
    
    public ModeloUsuario(String correo, String contra) {
        // CORRECCIÓN: Inicializar daoUsuario PRIMERO.
        this.daoUsuario = new UsuarioDao(); 
        
        // Ahora sí, llamar al método que utiliza el DAO.
        this.usuario = verificarUsuario(correo, contra);
    }
    
    public ModeloUsuario() {
        // Constructor sin argumentos
    }
    
    private Usuario verificarUsuario(String correo, String contra) {
        Usuario usuarioConfirmado = null;
        
        // Usamos List<Usuario> ya que obtenerUsuarios() devuelve una lista.
        List<Usuario> todosLosUsuarios = daoUsuario.obtenerUsuarios(); 
        
        for (Usuario usuarioBase: todosLosUsuarios) {
            System.out.println("El correo del usuario es: " + usuarioBase.getCorreo() + "\n contrasena: " + usuarioBase.getContrasena());
            System.out.println("Lo que se comprueba es: " + correo + "\n contrasena: " + contra);
            if (correo.equals(usuarioBase.getCorreo()) && contra.equals(usuarioBase.getContrasena())) 
                usuarioConfirmado = usuarioBase;
        }
        return usuarioConfirmado;
    }
    
    public Usuario getUsuario() {
        return usuario;
    }
}