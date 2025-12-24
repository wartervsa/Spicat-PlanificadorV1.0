package controlador;

import modelo.ModeloCalendario;
import modelo.entidades.Actividad;
import vista.AsignarEnCalendario;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class ControladorCalendario {

    private ModeloCalendario modelo;
    private AsignarEnCalendario vista;

    public ControladorCalendario(ModeloCalendario modelo, AsignarEnCalendario vista) {
        this.modelo = modelo;
        this.vista = vista;

        this.vista.getBotonGuardar().addActionListener(e -> guardarActividad());
        this.vista.getBotonEliminar().addActionListener(e -> eliminarActividad());
        this.vista.getBotonFiltrar().addActionListener(e -> filtrarPorFecha());
        this.vista.getBotonQuitarFiltro().addActionListener(e -> actualizarTablaVista());
       
        actualizarTablaVista();
    }
    
    public void guardarActividad() {
        String descripcion = vista.getCampoActividad().getText().trim();
        Date fechaLimite = vista.getFechaLimiteChooser().getDate();

        if (descripcion.isEmpty() || fechaLimite == null) {
            vista.mostrarMensaje("Ingrese una descripción y una fecha límite válida.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        modelo.agregarActividad(descripcion, fechaLimite);
        
        actualizarTablaVista(); 
        vista.limpiarCampos();
    }

    public void eliminarActividad() {
        int filaSeleccionada = vista.getTabla().getSelectedRow();
        if (filaSeleccionada == -1) {
            vista.mostrarMensaje("Por favor, seleccione una actividad de la tabla para eliminar.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            DefaultTableModel modeloTabla = vista.getModeloTabla();
            String fechaStr = (String) modeloTabla.getValueAt(filaSeleccionada, 0);
            String descStr = (String) modeloTabla.getValueAt(filaSeleccionada, 1);
            String limiteStr = (String) modeloTabla.getValueAt(filaSeleccionada, 2);

            Date fechaNorm = ModeloCalendario.normalizar(new SimpleDateFormat("dd/MM/yyyy").parse(fechaStr));
            Date limiteNorm = ModeloCalendario.normalizar(new SimpleDateFormat("dd/MM/yyyy").parse(limiteStr));
            Actividad actividadParaBorrar = new Actividad(descStr, limiteNorm);
            
            boolean removed = modelo.eliminarActividad(fechaNorm, actividadParaBorrar);

            if (removed) {
                actualizarTablaVista(); 
                vista.mostrarMensaje("Actividad eliminada.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                vista.mostrarMensaje("No se pudo encontrar la actividad para eliminar.", "Error", JOptionPane.WARNING_MESSAGE);
            }
            
        } catch (ParseException e) {
            vista.mostrarMensaje("Error al convertir la fecha de la tabla.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            vista.mostrarMensaje("Error general al eliminar la actividad.", "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public void filtrarPorFecha() {
        Date fechaFiltro = vista.getFiltroFecha().getDate();
        if (fechaFiltro == null) {
            vista.mostrarMensaje("Seleccione una fecha para filtrar.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        List<Map.Entry<Date, Actividad>> listaDelDia = modelo.getActividadesPorFecha(fechaFiltro);

        vista.getModeloTabla().setRowCount(0); 
        
        if (listaDelDia != null && !listaDelDia.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            for(Map.Entry<Date, Actividad> entry : listaDelDia) {
                vista.getModeloTabla().addRow(new Object[]{
                    sdf.format(entry.getKey()),
                    entry.getValue().descripcion,
                    sdf.format(entry.getValue().fechaLimite)
                });
            }
        } else {
            vista.mostrarMensaje("No se encontraron actividades para esa fecha.", "Información", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void actualizarTablaVista() {
        vista.getModeloTabla().setRowCount(0); 
        
        List<Map.Entry<Date, Actividad>> listaOrdenada = modelo.getActividadesOrdenadas();
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        for (Map.Entry<Date, Actividad> entry : listaOrdenada) {
            vista.getModeloTabla().addRow(new Object[]{
                sdf.format(entry.getKey()),
                entry.getValue().descripcion,
                entry.getValue().fechaLimite != null ? sdf.format(entry.getValue().fechaLimite) : ""
            });
        }
    }
}