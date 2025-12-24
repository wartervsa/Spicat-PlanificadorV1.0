package controlador;

import modelo.ModeloCalendario;
import modelo.entidades.Actividad;
import vista.CalendarioGeneral;
import java.util.List;
import java.util.Map;
import java.util.Date;
/**
 * Este es el Controlador para la vista de "Solo Lectura".
 * Es muy simple: solo le pide los datos al Modelo
 * y se los pasa a la Vista una vez.
 */
public class ControladorCalendarioGeneral {

    private ModeloCalendario modelo;
    private CalendarioGeneral vista;

    public ControladorCalendarioGeneral(ModeloCalendario modelo, CalendarioGeneral vista) {
        this.modelo = modelo;
        this.vista = vista;
        
        // Carga los datos iniciales en la vista
        cargarDatosIniciales();
    }
    
    private void cargarDatosIniciales() {
        // 1. Pide la lista de datos al Modelo
        List<Map.Entry<Date, Actividad>> listaOrdenada = modelo.getActividadesOrdenadas();
        
        // 2. Le pasa la lista a la Vista para que la "dibuje"
        vista.actualizarTabla(listaOrdenada);
    }
}