 /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;

import vista.RegistroDeTarea;
import modelo.ModeloTarea;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;
import modelo.entidades.Usuario;
import modelo.entidades.Tarea;

public class ControladorRegistroDeTarea {

    // Variables de instancia para las partes del MVC y la entidad Usuario
    private final ModeloTarea model;
    private final RegistroDeTarea view;
    private final Usuario usuario;

    // Constructor: Conecta el Modelo y la Vista y asigna los Listeners.
    public ControladorRegistroDeTarea(ModeloTarea model, RegistroDeTarea view, Usuario usuario) {
        this.model = model;
        this.view = view;
        this.usuario = usuario;

        // 1. Conectar el botón "Guardar Cambios" con su Listener
        this.view.addGuardarCambiosListener(new GuardarCambiosListener());
        
        // 2. Conectar el JComboBox de Filtro con su Listener
        this.view.addFiltroElementoListener(new FiltroElementoListener());
        
        // 3. NUEVO: Conectar el JComboBox de Estado con el mismo Listener ULTIMA 
        this.view.addFiltroEstadoListener(new FiltroElementoListener()); 
    }

    /**
     * Método: iniciar()
     * Propósito: Carga datos iniciales, configura permisos y muestra la vista.
     */
    public void iniciar() {
        // 1. Cargar las opciones únicas de Elemento en el JComboBox de filtro.
        java.util.List<String> opcionesFiltro = model.getNombresElementosUnicos();
        view.llenarFiltroElementos(opcionesFiltro);
        
        // 1.5. NUEVO: Cargar las opciones de Estado ULTIMA MOD
        view.llenarFiltroEstados();
        
        // 2. Cargar datos iniciales en la tabla (aplica el filtro "Todos" por defecto).
        aplicarFiltroYActualizarTabla();

        // 3. Lógica de permisos para habilitar el botón Guardar
        String rol = usuario.getRol();
        // Permiso de edición/guardado para Dueño, secret, y miembro.
        boolean puedeEditar = rol.equals("Dueño") || rol.equals("secret") || rol.equals("miembro");

        // El Controlador le dice a la Vista si el botón de guardar debe estar habilitado o no.
        view.configurarPermisos(puedeEditar);

        // 4. Mostrar la vista.
        view.setVisible(true);
    }
    
    // -------------------------------------------------------------------
    
    /**
     * Método: aplicarFiltroYActualizarTabla()
     * Propósito: Obtiene la selección del filtro de la Vista, pide la lista filtrada 
     * al Modelo y recarga la tabla de la Vista.
     */
    private void aplicarFiltroYActualizarTabla() {
        // Obtener la selección de filtro (ej: "Todos", "Reporte Mensual", etc.)
        String elementoSeleccionado = view.getElementoSeleccionado();
        
        // NUEVO: Obtener la selección de Estado ULTIMA MOD
        String estadoSeleccionado = view.getEstadoSeleccionado();
        
        // Pedir al Modelo la lista de tareas filtradas (doble filtro: por elemento y por usuario)
        LinkedList<Tarea> tareasFiltradas = model.getTareasFiltradas(elementoSeleccionado, estadoSeleccionado);// ULTIMA MOD
        
        // Recargar la tabla con la lista filtrada y ordenada
        view.cargarTareas(tareasFiltradas);
    }
    
    // -------------------------------------------------------------------
    
    /**
     * Método: sincronizarVistaAModeloYOrdenar()
     * Propósito: Guarda los cambios de Estado/Prioridad de la tabla en el Modelo 
     * y luego reordena/persiste los datos.
     */
    private void sincronizarVistaAModeloYOrdenar() {
        // Asegura que si una celda está siendo editada, el cambio se refleje en el modelo de tabla.
        view.detenerEdicion(); 
        
        DefaultTableModel viewModelo = view.getTableModel();
        
        int rowCount = viewModelo.getRowCount(); 
        
        // Iterar sobre las filas visibles de la tabla
        for (int i = 0; i < rowCount; i++) {
            // Obtener el estado y prioridad de las columnas 3 y 4 del modelo de datos
            // NOTA: Estos son los índices del modelo DE DATOS, no los visibles.
            String nuevoEstado = viewModelo.getValueAt(i, 3).toString();
            String nuevaPrioridad = viewModelo.getValueAt(i, 4).toString();

            // Actualizar el Modelo: Pasamos el índice de la fila (0 a N-1)
            // El Modelo usará este índice para actualizar la tarea correcta en su lista MOSTRADA.
            model.actualizarTarea(i, nuevoEstado, nuevaPrioridad);
        }

        // Ordenar el Modelo (la lista maestra completa).
        model.ordenarTareas();

        // Persistir el Modelo en el disco.
        model.guardarCambios(); 

        // Actualizar la Vista con el nuevo orden, aplicando el filtro activo.
        aplicarFiltroYActualizarTabla();
    }
    
    // -------------------------------------------------------------------

    /**
     * Clase interna: GuardarCambiosListener
     * Propósito: Maneja la acción del botón "Guardar Cambios".
     */
    class GuardarCambiosListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String rol = usuario.getRol();
            // Verifica los permisos de guardado
            if (!rol.equals("Dueño") && !rol.equals("secret") && !rol.equals("miembro")) {
                view.mostrarMensaje("Acceso Denegado: Solo Dueños, Secretarias y Miembros pueden guardar cambios.");
                return;
            }
            
            sincronizarVistaAModeloYOrdenar();
            view.mostrarMensaje("Cambios guardados y tabla reordenada correctamente.");
        }
    }
    
    /**
     * Clase interna: FiltroElementoListener
     * Propósito: Maneja la selección en el JComboBox de filtro, recargando la tabla.
     */
    class FiltroElementoListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // Cuando cambia el filtro, solo se recarga la tabla.
            aplicarFiltroYActualizarTabla();
        }
    }
}