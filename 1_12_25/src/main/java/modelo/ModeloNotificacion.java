/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.util.*;
import modelo.entidades.Notificacion;
import modelo.DAO.NotificacionDao;
import modelo.entidades.Usuario;
import modelo.entidades.Tarea;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import modelo.DAO.TareaDao;
/**
 *
 * @author d23ylan
 */
public class ModeloNotificacion {
    private Stack<Notificacion> notificaciones;
    private NotificacionDao notiDao;
    private Usuario usuario;
    private int contActual;
    private int contNuevas;
    
    public ModeloNotificacion(Usuario usuario) {
        notiDao = new NotificacionDao();
        this.usuario = usuario;
        notificaciones = new Stack();
        contActual = 0;
        contNuevas = 0;
    }
    
    public void mandarNotificacion() {
        contNuevas ++;
    }
    
    public StringBuilder cargarTareasPorVencer() {
        StringBuilder porVencer = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        usuario.cargarTareas();
        for (Tarea tarea : usuario.getTareas()) {
            String fechaStr = tarea.getFecha();
            if (fechaStr == null || fechaStr.trim().isEmpty()) {
                continue;
            }
            String fechaLimpia = fechaStr.trim();

                LocalDate fechaVencimiento = LocalDate.parse(fechaLimpia, formatter);
                LocalDate hoy = LocalDate.now();

                long diasFaltantes = ChronoUnit.DAYS.between(hoy, fechaVencimiento);

                if (diasFaltantes >= 0 && diasFaltantes <= 3) {
                    porVencer.append("¡Tarea por vencer!\n")
                             .append("Título: ").append(tarea.getTarea()).append("\n")
                             .append("Vence: ").append(tarea.getFecha())
                             .append(diasFaltantes == 0 ? " (hoy)" : 
                                    diasFaltantes == 1 ? " (mañana) " : " (en ").append(diasFaltantes).append(" día/s")
                             .append("\n")
                             .append("Asignada a: ").append(tarea.getNombre() + "\n")
                             .append("El area corresponde a: " + tarea.getResponsable() + "\n")
                             .append("\n------------------------------------------------------------------\n");
                }
        }
        return porVencer;
    } 
    
    public StringBuilder cargarTareasAsignadas() {
        StringBuilder noti = new StringBuilder();
        for (Notificacion n: notificaciones) {
            noti.append("Tarea asignada\n")
            .append("Mensaje: ").append(n.getMensaje()).append("\n")
            .append("Fecha: ").append(n.getFecha().substring(0, 10).replace("T", " ")).append("\n")
            .append("------------------------------------------------------------------\n");
        }
        return noti;
    }
    
    public void filtrarNotificaciones() {
        List<Notificacion> todas = notiDao.cargarNotificaciones();
        notificaciones = new Stack();
        for (Notificacion noti: todas) {
            String nombreCompleto = usuario.getNombre() + " " + usuario.getApellido();
            if (noti.getUsuarioDestino().trim().equals(nombreCompleto.trim())) {
                notificaciones.push(noti);
                contActual += 1;
            }
        }
    }
    
    public StringBuilder cargarTareasCompletadas() {
        StringBuilder tareasCompletadas = new StringBuilder();
        
        usuario.cargarTareas();
        
        for (Tarea tarea : usuario.getTareas()) {
            if (tarea.getEstado().trim().equals("Completado") || tarea.getEstado().trim().equals("Completada")) {
                tareasCompletadas.append("¡Tarea Completadas!\n")
                        .append("Título: ").append(tarea.getTarea()).append("\n")
                        .append("Vence: ").append(tarea.getFecha())
                             .append("\n")
                             .append("Asignada a: ").append(tarea.getNombre() + "\n")
                             .append("El area corresponde a: " + tarea.getResponsable() + "\n")
                             .append("\n------------------------------------------------------------------\n");
            }
        }
        return tareasCompletadas;
    }
    
    public void eliminarNotificacionesDesfasadas() {
        notiDao.eliminarNotificacionesDesfasadas();
    }
    
    public List<Notificacion> getNotificaciones() {
        return notificaciones;
    }
}
