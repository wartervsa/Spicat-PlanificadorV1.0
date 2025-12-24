package controlador;

import vista.RegistroDeTarea;
import modelo.entidades.Usuario;
import modelo.ModeloNotificacion;
import modelo.ModeloCalendario;
import vista.NotificacionMiembroFrame;
import vista.CalendarioGeneral;
import vista.AsignacionDeTarea; 
// Importar ControladorCalendarioGeneral
import controlador.ControladorCalendarioGeneral;
import java.util.ArrayList;
import modelo.entidades.Tarea;
import vista.NotificacionEncargadoFrame;

public class ControladorMiembro {
    
    private Usuario usuario;
    private ModeloNotificacion modeloNoti;
    
    public ControladorMiembro(Usuario usuario) {
        this.usuario = usuario;
        modeloNoti = new ModeloNotificacion(usuario);
    } 
    
    public void cargarTareas() {
        // Para un miembro, podrías abrir directamente su asignación de tareas
        // O una vista simplificada. Aquí abrimos la vista de asignación estándar por ahora.
        RegistroDeTarea vista = new RegistroDeTarea(usuario);
        // IMPORTANTE: Aquí deberías pasar el controlador adecuado si quieres funcionalidad completa
        // Por ahora visualizamos la ventana:
        vista.setVisible(true);
    }
    
    public void cargarCalendario() {
        // El miembro ve el calendario de SOLO LECTURA
        ModeloCalendario modelo = new ModeloCalendario();
        CalendarioGeneral vista = new CalendarioGeneral(usuario);
        new ControladorCalendarioGeneral(modelo, vista);
        vista.setVisible(true);
    }
    
    public void cargarNotificaciones() {
        NotificacionMiembroFrame noti = new NotificacionMiembroFrame();
        modeloNoti.eliminarNotificacionesDesfasadas();
        
        modeloNoti.filtrarNotificaciones();
                
        noti.setTareasPorVencer(modeloNoti.cargarTareasPorVencer());
        noti.setTareasAsignadas(modeloNoti.cargarTareasAsignadas());
        if (!noti.isVisible()) {
            noti.setVisible(true);
        }
    }
}