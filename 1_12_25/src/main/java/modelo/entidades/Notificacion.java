/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo.entidades;

import java.time.LocalDate;
/**
 *
 * @author d23ylan
 */
public class Notificacion {
  
    private String mensaje;
    private String usuarioDestino;  // Nombre del usuario
    private String fecha;

    public Notificacion(String mensaje, String usuarioDestino) {
        this.mensaje = mensaje;
        this.usuarioDestino = usuarioDestino;
        fecha = java.time.LocalDate.now().toString();
    }

    public String getMensaje() { 
        return mensaje; 
    }
    public String getUsuarioDestino() { 
        return usuarioDestino; 
    }
    public LocalDate getFechaFormato() { 
        return LocalDate.parse(fecha); 
    }
    public String getFecha() { 
        return fecha; 
    }
    public void setFecha(String fechaCambiada) {
        this.fecha = fechaCambiada;
    }
    
}
