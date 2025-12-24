/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.util.List;
import java.util.LinkedList;
import modelo.entidades.Tarea;
import modelo.entidades.Usuario;
import modelo.DAO.TareaDao;
import java.util.ArrayList; 
import java.util.Comparator;
import java.util.Set; 
import java.util.TreeSet;

/**
 * Clase: ModeloTarea
 * Propósito: Contiene la lógica de negocio (filtrado, ordenamiento, persistencia)
 * de las tareas.
 */
public class ModeloTarea {
    
    private List<Tarea> tareas; // Lista Maestra de TODAS las tareas
    private final Usuario usuario; 
    private final TareaDao tareaDao;
    
    // *** CORRECCIÓN CRÍTICA ***
    // Variable para almacenar la lista de tareas que coinciden con el filtro actual 
    private LinkedList<Tarea> tareasActualesMostradas = new LinkedList<>(); 
    
    // Constructor: Conecta el Modelo con el Usuario y el DAO, y carga los datos.
    public ModeloTarea(Usuario usuario, TareaDao tareaDao) {
        this.usuario = usuario;
        this.tareaDao = tareaDao;
        tareas = new LinkedList<>();
        cargarTareasDesdeDao();
    }
    
    // MÉTODO: cargarTareasDesdeDao()
    // Propósito: Carga los datos iniciales desde el DAO.
    public void cargarTareasDesdeDao() {
       this.tareas = new LinkedList<>(tareaDao.obtenerTareas()); 
    }
    
    // --- Lógica de Prioridad ---

    // MÉTODO: getEstadoPriorityValue()
    private int getEstadoPriorityValue(String estado) {
        switch (estado) {
            case "Pendiente": return 1;
            case "En Proceso": return 2;
            case "Completada": return 3;
            default: return 4;
        }
    }

    // MÉTODO: getPrioridadValue()
    private int getPrioridadValue(String prioridad) {
        switch (prioridad) {
            case "Alta": return 1;
            case "Media": return 2;
            case "Baja": return 3;
            default: return 4;
        }
    }

    // --- Lógica de Manipulación de Datos y Ordenamiento ---

    /**
     * Método: ordenarTareas()
     * Propósito: Reordena la lista MAESTRA de tareas basada en Estado -> Prioridad.
     */
    public void ordenarTareas() {
        Comparator<Tarea> priorityComparator = (t1, t2) -> {
            int estadoP1 = getEstadoPriorityValue(t1.getEstado());
            int estadoP2 = getEstadoPriorityValue(t2.getEstado());

            int comparacionEstado = Integer.compare(estadoP1, estadoP2);

            if (comparacionEstado != 0) {
                return comparacionEstado;
            } else {
                int prioV1 = getPrioridadValue(t1.getPrioridad());
                int prioV2 = getPrioridadValue(t2.getPrioridad());
                return Integer.compare(prioV1, prioV2);
            }
        };
    
        List<Tarea> listaTemporal = new ArrayList<>(this.tareas);
        listaTemporal.sort(priorityComparator);
        this.tareas = new LinkedList<>(listaTemporal);
    }
    
    /**
     * Método: guardarCambios()
     * Propósito: Llama al DAO para guardar toda la lista MAESTRA de tareas.
     */
    public void guardarCambios() {
        tareaDao.guardarTareas(this.tareas);
    }
    
    /**
     * Método CORREGIDO: actualizarTarea()
     * Propósito: Actualiza el estado y prioridad de una Tarea específica. Usa el índice 
     * de la lista MOSTRADA para obtener la Tarea correcta.
     */
    public void actualizarTarea(int index, String nuevoEstado, String nuevaPrioridad) {
        // 1. Obtener la Tarea de la lista MOSTRADA (usando el índice de la JTable)
        if (index < 0 || index >= tareasActualesMostradas.size()) {
            return;
        }
        Tarea tareaEditada = tareasActualesMostradas.get(index);
        
        // 2. Aplicar los cambios (los cambios se reflejan automáticamente en la lista maestra
        // 'this.tareas' porque son referencias al mismo objeto Tarea).
        tareaEditada.setEstado(nuevoEstado);
        tareaEditada.setPrioridad(nuevaPrioridad);
    }

    // Getter público para obtener la lista actual de tareas (Usado principalmente para debug).
    public LinkedList<Tarea> getTareas() {
        return (LinkedList<Tarea>)tareas;
    }
    
    // -------------------------------------------------------------------
    // --- LÓGICA DE FILTRADO ---
    // -------------------------------------------------------------------
    
    /**
     * Método: getNombresElementosUnicos()
     * Propósito: Recopila todos los nombres de Elementos de Trabajo únicos para el JComboBox de filtro.
     */
    public List<String> getNombresElementosUnicos() {
        Set<String> nombresUnicos = new TreeSet<>(); 
        
        for (Tarea tarea : this.tareas) { 
            String elemento = tarea.getElemento();
            if (elemento != null && !elemento.trim().isEmpty()) {
                nombresUnicos.add(elemento);
            }
        }
        
        List<String> listaFiltro = new LinkedList<>();
        // No añadimos "Todos" aquí, la Vista se encarga de agregarlo de forma controlada.
        listaFiltro.addAll(nombresUnicos);
        
        return listaFiltro;
    }

    /**
     * Método: filtrarTareasPorUsuario()
     * Propósito: Aplica el filtro de seguridad según el rol del usuario logueado.
     */
    /**
 * Método CORREGIDO: filtrarTareasPorUsuario()
 * Propósito: Aplica el filtro de seguridad comparando el AREA del usuario logueado 
 * (ej. "Docente") con el campo Responsable de la tarea.
 */
private LinkedList<Tarea> filtrarTareasPorUsuario(List<Tarea> tareasLista) {
    
    String rol = this.usuario.getRol();

    // Roles de Gestión: Ven todas las tareas.
    if (rol.equalsIgnoreCase("Dueño") || rol.equalsIgnoreCase("secret")) {
        return new LinkedList<>(tareasLista); 
    }
    
    // * CLAVE DE LA CORRECCIÓN: Usamos el AREA del usuario logueado *
    String identificadorUsuario = this.usuario.getArea(); 
    
    if (identificadorUsuario == null || identificadorUsuario.trim().isEmpty()) {
        return new LinkedList<>();
    }

    // Normalizar el ÁREA del usuario logueado (ej: "docente")
    final String ID_LOGUEADO_NORMALIZADO = identificadorUsuario.trim().toLowerCase();
    
    LinkedList<Tarea> tareasDelUsuario = new LinkedList<>();

    for (Tarea tarea : tareasLista) {
        // Obtenemos el Responsable de la tarea (ej: "Docente")
        String responsableTarea = tarea.getResponsable(); 
        
        if (responsableTarea != null) {
            // Normalizar el Responsable de la tarea (ej: "docente")
            final String ID_TAREA_NORMALIZADO = responsableTarea.trim().toLowerCase();
            
            // Comparamos el AREA del usuario con el Responsable de la tarea
            if (ID_TAREA_NORMALIZADO.equals(ID_LOGUEADO_NORMALIZADO)) {
                tareasDelUsuario.add(tarea);
            }
        }
    }
    
    return tareasDelUsuario;
}


    /**
     * Método: getTareasFiltradas()
     * Propósito: Devuelve la lista de tareas, FILTRADA DOBLEMENTE (por Elemento y por Usuario).
     * Guarda el resultado en 'tareasActualesMostradas'.
     * mODIFICACADO SE AÑADIO NUEVA FIRMA ULTIMA MOD
     */
    public LinkedList<Tarea> getTareasFiltradas(String elemento, String estado) {// NUEVA FIRMA
        
        // 1. APLICAR FILTRO POR ELEMENTO (Filtro A)
        LinkedList<Tarea> tareasFiltradasPorElemento;

        if (elemento == null || elemento.equals("Todos") || elemento.trim().isEmpty()) {
            tareasFiltradasPorElemento = new LinkedList<>(this.tareas);
        } else {
            tareasFiltradasPorElemento = new LinkedList<>();
            for (Tarea tarea : this.tareas) {
                if (tarea.getElemento() != null && tarea.getElemento().equals(elemento)) {
                    tareasFiltradasPorElemento.add(tarea);
                }
            }
        }
        
        // 1,2. NUEVO: APLICAR FILTRO POR ESTADO (Filtro B) ULTIMO MOD
      
    LinkedList<Tarea> tareasFiltradasPorEstado = new LinkedList<>();
    
    if (estado == null || estado.equals("Todos") || estado.trim().isEmpty()) {
        tareasFiltradasPorEstado = tareasFiltradasPorElemento; 
    } else {
        for (Tarea tarea : tareasFiltradasPorElemento) {
            if (tarea.getEstado() != null && tarea.getEstado().equals(estado)) {
                tareasFiltradasPorEstado.add(tarea);
            }
        }
    }
        //----------------------------------------------------------------------------
        
       // 2. APLICAR FILTRO POR USUARIO (Filtro C)
    // ¡CORRECCIÓN CLAVE! USAR la lista que ya tiene ambos filtros aplicados (Elemento + Estado)
    LinkedList<Tarea> resultadoFinal = filtrarTareasPorUsuario(tareasFiltradasPorEstado); // <--- ¡CAMBIO AQUÍ!
    
    // Guardar la lista filtrada que se está mostrando actualmente.
    this.tareasActualesMostradas = resultadoFinal;
    
    return resultadoFinal;
    }
    }
