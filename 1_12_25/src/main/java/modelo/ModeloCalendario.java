package modelo;

import java.io.File;
import modelo.entidades.Actividad;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.JOptionPane; 

public class ModeloCalendario {

    private final String RUTA_ARCHIVO;
    private Map<Date, List<Actividad>> actividades = new HashMap<>();

    public ModeloCalendario() {
        String rutaBase = System.getProperty("user.dir");
        RUTA_ARCHIVO = rutaBase + "/Base de Datos/Actividades/actividades.txt";
        
        new File(rutaBase, "Base de Datos/Actividades").mkdirs(); 
        cargarActividades();
    }

    public static Date normalizar(Date fecha) {
        if (fecha == null) return null;
        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    private void cargarActividades() {
        File archivo = new File(RUTA_ARCHIVO);
        if (!archivo.exists()) return;
        
        try (Scanner sc = new Scanner(archivo)) {
            while (sc.hasNextLine()) {
                String linea = sc.nextLine();
                if (linea == null || linea.trim().isEmpty()) continue;
                String[] partes = linea.split("\\|");
                if (partes.length < 3) continue;
                try {
                    Date fecha = normalizar(new SimpleDateFormat("dd/MM/yyyy").parse(partes[0]));
                    String desc = partes[1];
                    Date limite = normalizar(new SimpleDateFormat("dd/MM/yyyy").parse(partes[2]));
                    
                    Actividad act = new Actividad(desc, limite);
                    actividades.computeIfAbsent(fecha, k -> new ArrayList<>()).add(act);
                } catch (Exception parseEx) {
                    System.err.println("Error línea: " + linea);
                }
            }
        } catch (FileNotFoundException e) {
            // Archivo nuevo, no pasa nada
        }
    }

    private void guardarEnArchivo() {
        try (PrintWriter pw = new PrintWriter(RUTA_ARCHIVO)) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            for (Map.Entry<Date, List<Actividad>> e : actividades.entrySet()) {
                Date fecha = e.getKey();
                for (Actividad a : e.getValue()) {
                    pw.println(sdf.format(fecha) + "|" + a.descripcion + "|" + sdf.format(a.fechaLimite));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void agregarActividad(String descripcion, Date fechaLimite) {
        if (descripcion.isEmpty() || fechaLimite == null) return;
        Date hoyNorm = normalizar(new Date()); // Se registra con fecha de hoy como clave
        Date limiteNorm = normalizar(fechaLimite);
        
        Actividad nueva = new Actividad(descripcion, limiteNorm);
        actividades.computeIfAbsent(hoyNorm, k -> new ArrayList<>()).add(nueva);
        guardarEnArchivo();
    }

    public boolean eliminarActividad(Date fechaClave, Actividad actividad) {
        Date fechaNorm = normalizar(fechaClave);
        List<Actividad> lista = actividades.get(fechaNorm);
        if (lista != null) {
            boolean removed = lista.remove(actividad);
            if (lista.isEmpty()) actividades.remove(fechaNorm);
            if (removed) guardarEnArchivo();
            return removed;
        }
        return false;
    }

    public List<Map.Entry<Date, Actividad>> getActividadesOrdenadas() {
        List<Map.Entry<Date, Actividad>> lista = new ArrayList<>();
        List<Date> fechas = new ArrayList<>(actividades.keySet());
        Collections.sort(fechas, Collections.reverseOrder()); // Más recientes primero
        
        for (Date f : fechas) {
            for (Actividad a : actividades.get(f)) {
                lista.add(new AbstractMap.SimpleEntry<>(f, a));
            }
        }
        return lista;
    }
    
    public List<Map.Entry<Date, Actividad>> getActividadesPorFecha(Date fechaFiltro) {
        List<Map.Entry<Date, Actividad>> lista = new ArrayList<>();
        Date fNorm = normalizar(fechaFiltro);
        List<Actividad> acts = actividades.get(fNorm);
        if (acts != null) {
            for (Actividad a : acts) lista.add(new AbstractMap.SimpleEntry<>(fNorm, a));
        }
        return lista;
    }
}