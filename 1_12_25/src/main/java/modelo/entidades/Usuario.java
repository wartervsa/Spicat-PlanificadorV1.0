/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.entidades;

import modelo.DAO.TareaDao;
import java.util.LinkedList;
import java.util.List;
import modelo.entidades.Tarea;
import modelo.DAO.UsuarioDao;
import java.util.Stack;
/**
 *
 * @author d23ylan
 */
public class Usuario {
   
    private final String correo;
    private final String contrasena;
    private LinkedList<Tarea> tareas;
    private String nombre;
    private String apellido;
    private String rol;
    private String area;
    private String especialidad;
    private LinkedList<String> workspacesAsignados;
    private Stack<Notificacion> notificaciones;
    
    // Constructor por defecto necesario para GSON
    public Usuario() {
        this.correo = "";
        this.contrasena = "";
        this.workspacesAsignados = new LinkedList<>();
        this.nombre = "";
        this.apellido = "";
        this.area = "";
        this.especialidad = "";
        notificaciones = new Stack();
        tareas = new LinkedList();
    }
    
    
    
    public Usuario(String correo, String contrasena,String nombre,String apellido,String area,String rol,String especialidad) {
        this.correo = correo;
        this.contrasena = contrasena;
        this.nombre = nombre;
        this.apellido = apellido;
        this.area = area;
        this.rol = rol;
        this.especialidad = especialidad;     
        this.tareas = new LinkedList();
        this.workspacesAsignados = new LinkedList<>(); // INICIALIZAR SIEMPRE
    }
    

    public List<Tarea> cargarTareas() {
        LinkedList<Tarea> resultado = new LinkedList();
        TareaDao ListaTodasLasTareas = new TareaDao();
        List<Tarea> tareasTodas = ListaTodasLasTareas.obtenerTareas();
        if (tareasTodas != null && !tareasTodas.isEmpty()) {
            if ("Dueño".equals(rol) || "secret".equals(rol)) {
                resultado.addAll(tareasTodas);
            } else {
                String nombreCompleto = nombre + " " + apellido;
                for(Tarea t: tareasTodas) {
                    if(t.getNombre() != null && nombre != null && t.getNombre().trim().equals(nombreCompleto.trim())) {
                        resultado.add(t);
                    }
                }
            }
        }
        tareas = resultado;
        return resultado;
    }
   
    public boolean puedeEditar() { 
        if (this.rol == null) { 
            return false; 
        } 
        return rol.equalsIgnoreCase("Dueño") || rol.equalsIgnoreCase("secretaria") || rol.equalsIgnoreCase("secret"); 
    } 
    
    public String getCorreo() {
        return correo;
    }
    
    public String getContrasena() {
        return contrasena;
    }
    
    public String getNombre() {
        return nombre;
    }
    public String getApellido() {
        return apellido;
    }
    public String getArea() {
        return area;
    }
    public LinkedList<Tarea> getTareas() {
        return tareas;
    }
    
    public List<Notificacion> getNotificaciones() {
        return notificaciones;
    }
    
    public String getRol() {
        return rol;
    }
    public String getEspecialidad() {
        return especialidad;
    }
    public Usuario getUsuario(){
        return this;
    }
    
    public void setTareas(LinkedList<Tarea> tareas) {
        this.tareas = tareas;
    }
    
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }
    
    
    // nuevos metodos para workspaces (son del Adrian que no se lo toque por ahora,att.jhoel)
    public LinkedList<String> getWorkspacesAsignados() {
        // Asegurarse de que nunca sea null
        if (workspacesAsignados == null) {
            workspacesAsignados = new LinkedList<>();
}
        return workspacesAsignados;
    }
    
    public void setWorkspacesAsignados(LinkedList<String> workspacesAsignados) {
        this.workspacesAsignados = workspacesAsignados;
    }
    
    public void agregarWorkspace(String workspace) {
        // Asegurarse de que la lista esté inicializada
        if (workspacesAsignados == null) {
            workspacesAsignados = new LinkedList<>();
        }
        if (!workspacesAsignados.contains(workspace)) {
            workspacesAsignados.add(workspace);
        }
    }
    
    /*public void eliminarWorkspace(String workspace) {
        if (workspacesAsignados != null) {
            workspacesAsignados.remove(workspace);
        }
    }*/
    public boolean eliminarWorkspace(String workspace) { // ⬅️ CAMBIAR VOID A BOOLEAN
    if (workspacesAsignados != null) {
        // List.remove(Object) devuelve true si el objeto estaba presente y fue eliminado
        return workspacesAsignados.remove(workspace); 
    }
    return false; // Devuelve false si la lista es nula
}
    
    public boolean tieneWorkspace(String workspace) {
        // Asegurarse de que la lista esté inicializada
        if (workspacesAsignados == null) {
            workspacesAsignados = new LinkedList<>();
        }
        return workspacesAsignados.contains(workspace);
    }
}
