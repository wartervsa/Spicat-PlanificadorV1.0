 package modelo.DAO;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import modelo.entidades.Tarea;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Type;
import java.util.LinkedList;

public class TareaDao {
    
    private Gson gson;
    private File archivo;
    
    public TareaDao() {
        gson = new GsonBuilder().setPrettyPrinting().create();

        try {
            // 1. EL TRUCO MAESTRO: Obtener la ruta real del archivo .jar o .class que se está ejecutando
            // Esto nos da la ruta absoluta física del archivo contenedor
            File pathJar = new File(UsuarioDao.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            
            // 2. Obtener el directorio que contiene al JAR
            // Si usas jpackage, tu jar suele estar en una carpeta 'app' o 'lib' dentro de la instalación.
            File directorioDelPrograma = pathJar.getParentFile();

            // 3. Construir la ruta a tu carpeta de datos DESDE la ubicación del JAR
            // Esto creará: .../TuCarpetaDeInstalacion/Base de Datos/Usuario/Usuarios.json
            File carpetaBaseDatos = new File(directorioDelPrograma, "Base de Datos/Tareas");

            // 4. Crear directorios si no existen
            if (!carpetaBaseDatos.exists()) {
                if (carpetaBaseDatos.mkdirs()) {
                    System.out.println("Directorios creados en: " + carpetaBaseDatos.getAbsolutePath());
                }
            }

            // 5. Definir el archivo final
            archivo = new File(carpetaBaseDatos, "Tareas.json");

            // 6. Lógica de creación inicial
            if (!archivo.exists()) {
                System.out.println("Creando archivo de usuarios en: " + archivo.getAbsolutePath());
                archivo.createNewFile();
                guardarTareas(new LinkedList<>());
            }

        } catch (Exception e) { // Capturamos Exception general por el tema de URISyntaxException
            e.printStackTrace();
            // Es vital mostrar errores en UI si falla la ruta
            javax.swing.JOptionPane.showMessageDialog(null, "Error grave en ruta de archivos: " + e.getMessage());
        } catch (Throwable e) { // Usamos Throwable para atrapar errores de librerías faltantes
            javax.swing.JOptionPane.showMessageDialog(null, 
                "ERROR CRÍTICO:\n" + e.toString() + "\n" + e.getMessage(),
                "Error de Sistema", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    public void agregarTarea(Tarea nuevaTarea) {
        List<Tarea> tareas = obtenerTareas(); 
        tareas.add(nuevaTarea);
        try (Writer writer = new FileWriter(archivo)) {
            gson.toJson(tareas, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public List<Tarea> obtenerTareas() {
        List<Tarea> resultado = new ArrayList<>();
        try (Reader reader = new FileReader(archivo)) {
            Type tipoDeLista = new TypeToken<List<Tarea>>(){}.getType();
            List<Tarea> tareas = gson.fromJson(reader, tipoDeLista);
            if (tareas != null) {
                resultado.addAll(tareas);
            } 
        } catch (IOException e) {
            e.printStackTrace();
        }
        return resultado;
    }
    
    // --- Método utilitario para guardar toda la lista ---
    public void guardarTareas(List<Tarea> tareas) {
        try (Writer writer = new FileWriter(archivo)) {
            gson.toJson(tareas, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- CORRECCIÓN: Método de actualización con 4 campos OLD para la búsqueda ---
    public boolean actualizarTarea(String oldTarea, String oldResponsable, String oldNombre, String oldFecha, Tarea tareaActualizada) {
        List<Tarea> tareas = obtenerTareas();
        boolean actualizada = false;
        
        // Criterio de Coincidencia: Busca el ORIGINAL usando los 4 campos OLD
        for (int i = 0; i < tareas.size(); i++) {
            Tarea t = tareas.get(i);
            if (t.getTarea().equals(oldTarea) && // <-- Usa la descripción OLD
                t.getResponsable().equals(oldResponsable) && // <-- Usa el área OLD
                t.getNombre().equals(oldNombre) && // <-- Usa el nombre OLD
                t.getFecha().equals(oldFecha)) // <-- Usa la fecha OLD
            {
                tareas.set(i, tareaActualizada); // Reemplaza con la Tarea NEW
                actualizada = true;
                break;
            }
        }
        
        if (actualizada) {
            guardarTareas(tareas);
        }
        return actualizada;
    }
    
    // --- El método buscarTareaPorDatos se mantiene igual (usa 4 campos) ---
    public Tarea buscarTareaPorDatos(String descripcion, String responsable, String nombre, String fecha) {
        List<Tarea> tareas = obtenerTareas();
        
        for (Tarea t : tareas) {
            if (t.getTarea().equals(descripcion) &&
                t.getResponsable().equals(responsable) &&
                t.getNombre().equals(nombre) &&
                t.getFecha().equals(fecha)) 
            {
                return t;
            }
        }
        return null; 
    }
    
    // ... (El resto de los métodos se mantienen igual)
    public void eliminarTodasLasTareas() {
        guardarTareas(new ArrayList<>());
    }
    
    public boolean eliminarTarea(Tarea tareaAEliminar) {
        List<Tarea> tareas = obtenerTareas();
        boolean eliminado = false;
        
        // Criterio de Coincidencia: Se elimina si coincide la descripción, responsable y fecha
        eliminado = tareas.removeIf(t -> 
            t.getTarea().equals(tareaAEliminar.getTarea()) &&
            t.getResponsable().equals(tareaAEliminar.getResponsable()) &&
            t.getFecha().equals(tareaAEliminar.getFecha())
        );
        
        if (eliminado) {
            guardarTareas(tareas);
        }
        return eliminado;
    }
    //TRABAJA CON REGISTRO DE TAREAS 
    public void guardarTodasTareas(List<Tarea> tareas) {
        try (Writer writer = new FileWriter(archivo)) {
            // Escribe la lista completa de tareas en el archivo JSON.
            gson.toJson(tareas, writer);
        } catch (IOException e) {
            e.printStackTrace();

        }
   }

}