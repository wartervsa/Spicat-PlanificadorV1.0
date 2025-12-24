/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import modelo.DAO.UsuarioDao;
import modelo.entidades.Usuario;
import modelo.ModeloUsuario;
import vista.*; // Importa todas las vistas

/**
 *
 * @author d23ylan
 */
public class ControladorInicioSesion {
    
    private Usuario usuario;
    private ModeloUsuario modUsuario;
    
    public ControladorInicioSesion(String correo, String contra) {
        modUsuario = new ModeloUsuario(correo, contra);
        usuario = modUsuario.getUsuario();
    }
    
    public ControladorInicioSesion() {
        
    }
    
    public boolean hayUsuarios() {
        boolean hay;
        
        UsuarioDao usuarioDao = new UsuarioDao();
        if (usuarioDao.obtenerUsuarios().isEmpty()) {
            hay = false;
        } else {
            hay = true;
        }
        
        return hay;
    }
    
    public boolean identificarUsuario() {
        boolean usuarioIdentificado = false;
        
        // CORRECCIÓN 1: Se añadieron llaves {} para garantizar que designarVentana()
        // solo se ejecute si el 'usuario' NO es nulo (si el login es exitoso).
        if (usuario != null) {
            usuarioIdentificado = true;
            designarVentana();
        }
        
        return usuarioIdentificado;
    }
    
    private void designarVentana() {
        String rol = usuario.getRol();
        usuario.cargarTareas();
        UsuarioFrame frame;
        
        switch(rol){
            case "Dueño":
                frame = new DuenoFrame(usuario);
                break;
            case "secret":
                frame = new SecretariaFrame(usuario);
                break;
            case "miembro":
                frame = new MiembroFrame(usuario);
                break;
            default:
                // Si el rol no se reconoce, salimos
                return; 
        }
        
        // CORRECCIÓN 2: Llama al método que hace visible la ventana.
        frame.getFrame(); 
    }
}