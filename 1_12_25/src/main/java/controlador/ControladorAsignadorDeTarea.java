package controlador;

import modelo.DAO.*;
import modelo.entidades.*;
import vista.AsignacionDeTarea;
import java.util.List;
import java.util.ArrayList; // FIX 1: Importar ArrayList
import java.util.stream.Collectors;
import javax.swing.JOptionPane; 

public class ControladorAsignadorDeTarea {
    
    // --- Referencias a la Vista y el Modelo ---
    private final AsignacionDeTarea vista;
    private final TareaDao tareaDAO;
    private final UsuarioDao usuarioDAO;
    private final Usuario usuarioLogueado; 
    private final List<Usuario> usuariosDelWorkspace; 
    private final String workspaceActual;
    private final String elementoActual;

    // FIX 2: Constructor con 5 argumentos (incluyendo workspace y elemento)
    public ControladorAsignadorDeTarea(AsignacionDeTarea vista, Usuario usuarioLogueado, List<Usuario> usuariosDelWorkspace, String workspaceActual, String elementoActual) {
        this.vista = vista;
        this.usuarioLogueado = usuarioLogueado;
        this.usuariosDelWorkspace = usuariosDelWorkspace; 
        this.tareaDAO = new TareaDao(); 
        this.usuarioDAO = new UsuarioDao(); 
        
        // Asignación de los campos de contexto
        this.workspaceActual = workspaceActual;
        this.elementoActual = elementoActual;
        
        this.vista.setController(this); 
        
        cargarDatosIniciales();
    }
    
    // --- Métodos de Inicialización ---
    public void cargarDatosIniciales() {
        vista.poblarComboboxUsuarios(this.usuariosDelWorkspace); 
        
        // 1. Obtener TODAS las tareas
        List<Tarea> todasLasTareas = tareaDAO.obtenerTareas();
        
        // 2. Filtrar
        List<Tarea> tareasFiltradas = new ArrayList<>();
        for (Tarea t : todasLasTareas) {
            // FIX: Null check para campos nuevos (necesario para tareas antiguas que no los tienen en JSON)
            String ws = t.getWorkspace() != null ? t.getWorkspace() : "";
            String el = t.getElemento() != null ? t.getElemento() : "";
            
            // Criterio de filtrado: Tareas que coincidan con el Workspace Y Elemento
            if (elementoActual.equals(el) && workspaceActual.equals(ws)) {
                tareasFiltradas.add(t);
            }
        }
        
        // 3. Cargar las tareas filtradas en la vista
        vista.cargarTareasEnTabla(tareasFiltradas);
    }
    
    // --- Lógica del Botón 'Agregar Tarea' ---
    
    public void agregarNuevaTarea(String tareaDesc, String areaResponsable, String nombreResponsable, String fecha, String prioridad, String estado){
        if (tareaDesc.isEmpty() || areaResponsable.isEmpty() || nombreResponsable.isEmpty() || fecha.isEmpty() || prioridad.isEmpty() || estado.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "Todos los campos son obligatorios (Tarea, Responsable, Fecha y Prioridad).", "Error de Validación", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // FIX: Llamada al constructor de Tarea con 8 argumentos
            Tarea nuevaTarea = new Tarea(
                tareaDesc, areaResponsable, nombreResponsable, fecha, prioridad, estado,
                workspaceActual, elementoActual // <-- CAMPOS AÑADIDOS
            );
            
            // Agrego la tarea a notificaciones 
            NotificacionDao noti = new NotificacionDao();
            Notificacion notificacion = new Notificacion(tareaDesc, nombreResponsable);
            noti.guardarNotificacion(notificacion);
            
            // Agregar tarea a la base de datos
            tareaDAO.agregarTarea(nuevaTarea);
            
            vista.limpiarCamposAsignacion();
            cargarDatosIniciales();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error al guardar la tarea. Verifique el formato de fecha.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    // --- Lógica del Botón 'Eliminar Todas las Tareas' ---
    
    public void eliminarTodasLasTareas() {
        int confirmacion = JOptionPane.showConfirmDialog(vista, 
            "¿Estás seguro de que deseas ELIMINAR TODAS las tareas?\nEsta acción no se puede deshacer.", 
            "Confirmar Eliminación Masiva", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion == JOptionPane.YES_OPTION) {
            tareaDAO.eliminarTodasLasTareas(); 
            JOptionPane.showMessageDialog(vista, "Todas las tareas han sido eliminadas correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarDatosIniciales();
        }
    }
    
    // --- Lógica del Botón 'Editar' ---
    public void editarTareaSeleccionada(int filaSeleccionada) {
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(vista, "Por favor, seleccione una tarea para editar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            String tarea = vista.obtenerDescripcionDeTareaSeleccionada(filaSeleccionada);
            String responsable = vista.obtenerResponsableDeTareaSeleccionada(filaSeleccionada);
            String nombre = vista.obtenerNombreDeTareaSeleccionada(filaSeleccionada);
            String estado = vista.obtenerEstadoDeTareaSeleccionada(filaSeleccionada);
            String fecha = vista.obtenerFechaDeTareaSeleccionada(filaSeleccionada);
            String prioridad = vista.obtenerPrioridadDeTareaSeleccionada(filaSeleccionada);
            
            vista.cargarDatosParaEdicion(tarea, responsable, nombre, estado, fecha, prioridad);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Error al cargar los datos para edición. Revise los índices de columna.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public void actualizarTareaCompleta(
        String oldTarea, String oldResponsable, String oldFecha, String oldNombre, // 4 campos OLD
        String newTarea, String newResponsable, String newNombre, 
        String newEstado, String newFecha, String newPrioridad, 
        int filaSeleccionada) 
    {
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(vista, "Por favor, seleccione una tarea para actualizar.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (newTarea.isEmpty() || newResponsable == null || newFecha == null || newPrioridad == null || newEstado == null) {
            JOptionPane.showMessageDialog(vista, "Por favor, complete todos los campos de la tarea.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // 1. Crear el objeto Tarea con los nuevos datos (8 argumentos)
            Tarea tareaActualizada = new Tarea(
                newTarea, 
                newResponsable, 
                newNombre, 
                newFecha, 
                newPrioridad,
                newEstado,
                // Pasar los campos de contexto
                workspaceActual, 
                elementoActual
            );
            
            // Re-utilizando la búsqueda original para obtener el estado 'fueVista'
            Tarea tareaOriginalEstado = tareaDAO.buscarTareaPorDatos(oldTarea, oldResponsable, oldNombre, oldFecha);
            if (tareaOriginalEstado != null) {
                 tareaActualizada.setFueVista(tareaOriginalEstado.getFueVista());
            }

            // 2. Persistir el cambio: Usamos los 4 campos OLD para encontrar la fila y la reemplazamos con la NEW
            boolean exito = tareaDAO.actualizarTarea(oldTarea, oldResponsable, oldNombre, oldFecha, tareaActualizada); 
            
            if (exito) {
                JOptionPane.showMessageDialog(vista, "Tarea actualizada correctamente (Estado: " + newEstado + ").", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                vista.limpiarCamposAsignacion();
                cargarDatosIniciales();
            } else {
                JOptionPane.showMessageDialog(vista, "Error al actualizar la tarea en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(vista, "Ocurrió un error inesperado al actualizar la tarea.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // --- Lógica del Botón 'Eliminar' ---
    // REEMPLAZAR el contenido de 'eliminarTareaSeleccionada' en ControladorAsignadorDeTarea.java

// Reemplazar el bloque try-catch en 'eliminarTareaSeleccionada' en ControladorAsignadorDeTarea.java

public void eliminarTareaSeleccionada(int filaSeleccionada) {
    // ... (Tu código de confirmación con JOptionPane) ...
    int confirmacion = JOptionPane.showConfirmDialog( 
            vista,
            "¿Está seguro de eliminar la tarea seleccionada?", 
            "Confirmar Eliminación", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
    
    if (confirmacion == JOptionPane.YES_OPTION) {
        try {
            // 1. OBTENER TODOS los 6 datos visibles de la tarea
            String tarea = vista.obtenerDescripcionDeTareaSeleccionada(filaSeleccionada);
            String responsable = vista.obtenerResponsableDeTareaSeleccionada(filaSeleccionada);
            String fecha = vista.obtenerFechaDeTareaSeleccionada(filaSeleccionada);
            String nombre = vista.obtenerNombreDeTareaSeleccionada(filaSeleccionada); // ⬅️ Nuevo Getter
            String prioridad = vista.obtenerPrioridadDeTareaSeleccionada(filaSeleccionada); // ⬅️ Nuevo Getter
            String estado = vista.obtenerEstadoDeTareaSeleccionada(filaSeleccionada); // ⬅️ Nuevo Getter
            
            // 2. CREAR la Tarea COMPLETA (8 campos) con los datos del contexto
            Tarea tareaCompletaAEliminar = new Tarea(
                tarea, responsable, nombre, fecha, prioridad, estado, 
                this.workspaceActual, this.elementoActual // ⬅️ Campos de contexto del Controlador
            );
            
            // 3. Obtener la lista completa del DAO
            List<Tarea> todasLasTareas = tareaDAO.obtenerTareas();
            
            // 4. Usar la lógica estricta de 8 campos (función copiada)
            boolean exito = this.eliminarTareaEspecifica(todasLasTareas, tareaCompletaAEliminar); 
            
            if (exito) {
                // 5. GUARDAR la lista modificada de vuelta al archivo
                tareaDAO.guardarTodasTareas(todasLasTareas); 
                
                vista.mostrarMensaje("Tarea eliminada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarDatosIniciales(); 
            } else {
                vista.mostrarMensaje("Error: No se encontró la tarea exacta a eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            vista.mostrarMensaje("Ocurrió un error inesperado al eliminar la tarea.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
    // Lógica extraída de GestorDeTareasLogica (Eliminación estricta de una sola tarea)
private boolean eliminarTareaEspecifica(List<Tarea> lista, Tarea tareaAEliminar) {
    // Uso de removeIf con un criterio de coincidencia MUCHO MÁS ESTRICTO (los 8 campos)
    return lista.removeIf(t -> 
        t.getTarea().equals(tareaAEliminar.getTarea()) &&
        t.getResponsable().equals(tareaAEliminar.getResponsable()) &&
        t.getNombre().equals(tareaAEliminar.getNombre()) &&
        t.getFecha().equals(tareaAEliminar.getFecha()) &&
        t.getPrioridad().equals(tareaAEliminar.getPrioridad()) &&
        t.getEstado().equals(tareaAEliminar.getEstado()) &&
        t.getWorkspace().equals(tareaAEliminar.getWorkspace()) &&
        t.getElemento().equals(tareaAEliminar.getElemento())
    );
}


// Lógica extraída de GestorDeTareasLogica (Eliminación masiva por contexto)
private List<Tarea> eliminarTareasPorElemento(List<Tarea> lista, String workspace, String elemento) {
    // Filtra y conserva solo las tareas que NO coinciden con el contexto.
    return lista.stream()
                .filter(t -> !(t.getWorkspace().equals(workspace) && t.getElemento().equals(elemento)))
                .collect(Collectors.toList());
}

// Método de Control del Borrado Masivo (Se llama desde el nuevo botón)
public void eliminarTareasDelElementoActual() {
    int confirmacion = JOptionPane.showConfirmDialog(
            vista,
            "¿Está seguro de eliminar TODAS las tareas del elemento '" + elementoActual + "'?",
            "Confirmar Borrado Masivo",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

    if (confirmacion == JOptionPane.YES_OPTION) {
        try {
            List<Tarea> todasLasTareas = tareaDAO.obtenerTareas();

            // Usamos la lógica de borrado masivo (función copiada)
            List<Tarea> tareasRestantes = this.eliminarTareasPorElemento(
                todasLasTareas, this.workspaceActual, this.elementoActual
            );

            // Guardamos el resultado con el DAO (clase compartida)
            tareaDAO.guardarTodasTareas(tareasRestantes); 

            vista.mostrarMensaje("Tareas eliminadas correctamente del elemento " + elementoActual, "Éxito", JOptionPane.INFORMATION_MESSAGE);
            cargarDatosIniciales(); // Refrescar

        } catch (Exception e) {
            vista.mostrarMensaje("Error al realizar el borrado masivo.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}


}