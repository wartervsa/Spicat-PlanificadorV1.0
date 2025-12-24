package modelo.DAO;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Stack;
import modelo.entidades.Notificacion;
import modelo.entidades.Tarea;

/**
 *
 * @author d23ylan
 */
public class NotificacionDao {
    
    private File ARCHIVO;
    private Gson gson;
    
    public NotificacionDao() {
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
            File carpetaBaseDatos = new File(directorioDelPrograma, "Base de Datos/Notificaciones");

            // 4. Crear directorios si no existen
            if (!carpetaBaseDatos.exists()) {
                if (carpetaBaseDatos.mkdirs()) {
                    System.out.println("Directorios creados en: " + carpetaBaseDatos.getAbsolutePath());
                }
            }

            // 5. Definir el archivo final
            ARCHIVO = new File(carpetaBaseDatos, "Notificaciones.json");

            // 6. Lógica de creación inicial
            if (!ARCHIVO.exists()) {
                System.out.println("Creando archivo de usuarios en: " + ARCHIVO.getAbsolutePath());
                ARCHIVO.createNewFile();
                guardarNotificaciones(new LinkedList<>());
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
    
    public List<Notificacion> cargarNotificaciones() {
        List<Notificacion> resultado = new ArrayList<>();
        try (Reader reader = new FileReader(ARCHIVO)) {
            Type tipo = new TypeToken<List<Notificacion>>(){}.getType();
            List<Notificacion> lista = gson.fromJson(reader, tipo);
            if (lista != null) {
                resultado.addAll(lista);
            }
        } catch (Exception e) {
            // ...
        }
        return resultado;
    } 
    
    public void guardarNotificacion(Notificacion noti) {
        List<Notificacion> notis = cargarNotificaciones();
        notis.add(noti);
        try (Writer escritura = new FileWriter(ARCHIVO)) {
            gson.toJson(notis, escritura);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void guardarNotificaciones(List<Notificacion> notis) {
        List<Notificacion> notisDao = cargarNotificaciones();
        notisDao.addAll(notis);
        try (Writer escribir = new FileWriter(ARCHIVO)) {
            gson.toJson(notisDao, escribir);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void eliminarNotificacionesDesfasadas() {
        List<Notificacion> todas = new ArrayList<>(cargarNotificaciones());
        LocalDate hoy = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        for (int i = todas.size() - 1; i >= 0; i--) {
            String fecha = todas.get(i).getFecha(); // o getFechaFormato() si es String
            
            LocalDate fechaNotif = LocalDate.parse(fecha.trim());
                
            if (fechaNotif != null && fechaNotif.isBefore(hoy)) {
                System.out.println("Eliminada: " + fecha);
                    todas.remove(i);
                }
            }
        try (Writer escribir = new FileWriter(ARCHIVO)) {
            gson.toJson(todas, escribir);
        } catch (IOException e) {
            e.printStackTrace();
        }
        }
    }
