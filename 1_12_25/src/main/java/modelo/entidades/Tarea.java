package modelo.entidades;

public class Tarea {
    
    private String tarea;
    private String responsable;
    private String nombre;
    private String estado;
    private String fecha;
    private String prioridad;
    private boolean fueVista;
    
    // --- NUEVOS CAMPOS ---
    private String workspace;
    private String elemento;
    // ---------------------
    
    // Constructor (Default para GSON)
    public Tarea() {
    }
    
    // Constructor (6 argumentos - para compatibilidad con código antiguo)
    public Tarea(String tarea, String responsable, String nombre, String fecha, String prioridad, String estado) {
        this.tarea = tarea;
        this.responsable = responsable;
        this.nombre = nombre;
        this.fecha = fecha;
        this.prioridad = prioridad;
        this.estado = estado;
        this.workspace = "";
        this.elemento = "";
        fueVista = false;
    }
    
    // FIX: Nuevo constructor de 8 argumentos
    public Tarea(String tarea, String responsable, String nombre, String fecha, String prioridad, String estado, String workspace, String elemento) {
        this.tarea = tarea;
        this.responsable = responsable;
        this.nombre = nombre;
        this.fecha = fecha;
        this.prioridad = prioridad;
        this.estado = estado;
        this.workspace = workspace;
        this.elemento = elemento;
        fueVista = false;
    }
    
    // --- Getters existentes ---
    public String getTarea() { return tarea; }
    public String getResponsable() { return responsable; }
    public String getNombre() { return nombre; }
    public String getEstado() { return estado; }
    public String getFecha() { return fecha; }
    public String getPrioridad() { return prioridad; }
    public boolean getFueVista() { return fueVista; }
    
    // --- Setters existentes ---
    public void setTarea(String tarea) { this.tarea = tarea; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }
    public void setFueVista(boolean fueVista) { this.fueVista = fueVista; }
    
    // --- FIX: Nuevos getters/setters para Workspace y Elemento ---
    public String getWorkspace() { return workspace; }
    public void setWorkspace(String workspace) { this.workspace = workspace; }
    public String getElemento() { return elemento; }
    public void setElemento(String elemento) { this.elemento = elemento; }
    
    @Override
    public String toString() {
        String mensajeTarea = "Tarea: " + nombre + " vence el " + fecha;
        return mensajeTarea;
    }
}