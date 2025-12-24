package modelo.entidades;

import java.util.Date;
import java.util.Objects;

public class Actividad {
    
    public String descripcion;
    public Date fechaLimite;

    public Actividad(String descripcion, Date fechaLimite) {
        this.descripcion = descripcion;
        this.fechaLimite = fechaLimite;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Actividad actividad = (Actividad) o;
        return Objects.equals(descripcion, actividad.descripcion) &&
               Objects.equals(fechaLimite, actividad.fechaLimite);
    }

    @Override
    public int hashCode() {
        return Objects.hash(descripcion, fechaLimite);
    }
}