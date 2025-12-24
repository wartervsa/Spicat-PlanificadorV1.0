package controlador;

import modelo.entidades.Usuario;
import modelo.*;
import vista.*;


public class ControladorEncargado {
    
    private Usuario usuario;
    
    public ControladorEncargado(Usuario usuario) {
        this.usuario = usuario;
    }
    
    public void cargarCalendario() {
        // Instanciar Modelo y Vista del Calendario (Edición)
        ModeloCalendario modelo = new ModeloCalendario();
        AsignarEnCalendario vista = new AsignarEnCalendario();
        // Conectar Controlador
        new ControladorCalendario(modelo, vista);
        vista.setVisible(true);
    }
    
    public void cargarTareas() {
        // Opción A: Abrir directamente el Gestor de Espacios de Trabajo
        RegistroDeTarea registro = new RegistroDeTarea(usuario);
        registro.setVisible(true);
    }
    
    public void cargarEspacioDeTrabajo() {
        // 1. Instanciar Vista, pasándole el usuario logueado
        EspacioDeTrabajo vistaWS = new EspacioDeTrabajo(usuario);
        
        // 2. Instanciar Controlador, pasándole la vista y el usuario
        new ControladorWorkspaces(vistaWS, usuario);
        
        // 3. Mostrar la vista
        vistaWS.setVisible(true);
    }
    
    public void cargarGestorUsuarios() {

        Gestion_de_Usuarios vistaUsuarios = new Gestion_de_Usuarios(this);  
        ControladorGestorUsuario controladorGestor = new ControladorGestorUsuario(vistaUsuarios);
        vistaUsuarios.setVisible(true);
   
    }
    
    public void cargarAgregarUsuario() {
        AgregarUsuario frame = new AgregarUsuario();
        if (!frame.isVisible()) {
            frame.setVisible(true);
        }
    }
    
    public void cargarNotificaciones() {
        NotificacionEncargadoFrame noti = new NotificacionEncargadoFrame();
        ModeloNotificacion modelo = new ModeloNotificacion(usuario);
 
        noti.setTareasPorVencer(modelo.cargarTareasPorVencer());
        noti.setTareasCompletadas(modelo.cargarTareasCompletadas());
        if (!noti.isVisible()) {
            noti.setVisible(true);
        }
    }
    
    // Método genérico si se requiere
    public void cargar() {
        // Lógica de carga general si fuera necesaria
    }
}