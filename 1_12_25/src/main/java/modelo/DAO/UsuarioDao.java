package modelo.DAO;

import modelo.entidades.Usuario;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.List;
import java.util.LinkedList;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import javax.swing.JOptionPane;

public class UsuarioDao {
    
    private Gson gson;
    private File archivo;
    
    public UsuarioDao() {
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
            File carpetaBaseDatos = new File(directorioDelPrograma, "Base de Datos/Usuario");

            // 4. Crear directorios si no existen
            if (!carpetaBaseDatos.exists()) {
                if (carpetaBaseDatos.mkdirs()) {
                    System.out.println("Directorios creados en: " + carpetaBaseDatos.getAbsolutePath());
                }
            }

            // 5. Definir el archivo final
            archivo = new File(carpetaBaseDatos, "Usuarios.json");

            // 6. Lógica de creación inicial
            if (!archivo.exists()) {
                System.out.println("Creando archivo de usuarios en: " + archivo.getAbsolutePath());
                archivo.createNewFile();
                guardarUsuarios(new LinkedList<>());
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
    
    public void agregarUsuario(Usuario usuario) {
        List<Usuario> usuarios = obtenerUsuarios();
        usuarios.add(usuario);
        guardarUsuarios(usuarios);
    }
    
    public List<Usuario> obtenerUsuarios() {
        List<Usuario> resultado = new LinkedList<>();

        try (Reader reader = new FileReader(archivo)) {
            Type tipoDeLista = new TypeToken<List<Usuario>>(){}.getType();
            List<Usuario> usuarios = gson.fromJson(reader, tipoDeLista);
            
            if (usuarios != null) {
                resultado.addAll(usuarios);
                // Validación de integridad
                boolean necesitaGuardar = false;
                for (Usuario usuario : usuarios) {
                    if (usuario.getWorkspacesAsignados() == null) {
                        usuario.setWorkspacesAsignados(new LinkedList<>());
                        necesitaGuardar = true;
                    }
                }
                if (necesitaGuardar) {
                    guardarUsuarios(usuarios);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return resultado;
    }
     
     public void guardarUsuarios(List<Usuario> usuarios) {
        try (Writer writer = new FileWriter(archivo)) {
            gson.toJson(usuarios, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
     }
     
    // ... (Resto de métodos igual, eliminarUsuario, asignarWorkspace, etc.) ...
    // Asegúrate de copiar el resto de tus métodos originales aquí si los necesitas
    
    public boolean eliminarUsuario(Usuario usuarioAEliminar) {
        List<Usuario> usuarios = obtenerUsuarios();
        boolean eliminado = usuarios.removeIf(u -> 
            u.getCorreo().equalsIgnoreCase(usuarioAEliminar.getCorreo())
        );
        if (eliminado) {
            guardarUsuarios(usuarios);
            return true;
        }
        return false;
   }
    
    public Usuario buscarUsuarioPorNombre(String usuario) {
    return obtenerUsuarios().stream()
            .filter(u -> u.getUsuario().equals(usuario))
            .findFirst()
            .orElse(null);
    }
}