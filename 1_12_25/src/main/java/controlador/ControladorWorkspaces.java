package controlador;

import modelo.DAO.TareaDao;
import modelo.entidades.Tarea;
import vista.EspacioDeTrabajo;
import vista.AsignacionDeTarea;
import modelo.DAO.UsuarioDao;
import modelo.entidades.Usuario;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.border.EmptyBorder;

public class ControladorWorkspaces {

    private final EspacioDeTrabajo vista;
    private final UsuarioDao usuarioDAO;
    private final Usuario usuarioLogueado;
    private final String ROOT = "Base de Datos/Mis_Espacios_De_Trabajo";
    private List<Usuario> usuariosSistema;
    private final TareaDao tareaDAO; // ⬅ NUEVO CAMPO

    // CONSTRUCTOR CON USUARIO LOGUEADO
    public ControladorWorkspaces(EspacioDeTrabajo vista, Usuario usuarioLogueado) {
        this.vista = vista;
        this.usuarioLogueado = usuarioLogueado;
        this.usuarioDAO = new UsuarioDao();
        this.tareaDAO = new TareaDao(); // ⬅ INICIALIZACIÓN
        cargarUsuariosSistema();
        vista.setControlador(this);
    }

    public void iniciar() {
        cargarWorkspaces();
    }

    public void cargarWorkspaces() {
        File dir = new File(ROOT);
        if (!dir.exists()) dir.mkdirs();
        File[] dirs = dir.listFiles(File::isDirectory);
        vista.actualizarWorkspaces(dirs);
    }

    public void crearNuevoWorkspace() {
        String nombre = JOptionPane.showInputDialog(vista, "Nombre del nuevo espacio de trabajo:");
        if (nombre != null && !nombre.trim().isEmpty()) {
            File nuevo = new File(ROOT, nombre.trim());
            if (nuevo.mkdirs()) {
                cargarWorkspaces();
                vista.mostrarMensaje("Espacio de trabajo creado.");
            } else {
                vista.mostrarError("No se pudo crear el workspace.");
            }
        }
    }

    public void seleccionarWorkspace(File dir) {
        vista.setWorkspaceSeleccionado(dir);
        cargarElementos(dir);
    }

    private void cargarElementos(File ws) {
        File[] elementos = ws.listFiles(File::isDirectory);
        vista.actualizarElementos(elementos);
    }

    public void crearNuevoElemento() {
        File ws = vista.getWorkspaceSeleccionado();
        if (ws == null) {
            vista.mostrarAdvertencia("Seleccione un workspace primero.");
            return;
        }
        String nombre = JOptionPane.showInputDialog(vista, "Nombre del nuevo elemento:");
        if (nombre != null && !nombre.trim().isEmpty()) {
            File nuevo = new File(ws, nombre.trim());
            if (nuevo.mkdirs()) {
                cargarElementos(ws);
                vista.mostrarMensaje("Elemento creado.");
            } else {
                vista.mostrarError("No se pudo crear el elemento.");
            }
        }
    }

    // ABRIR ELEMENTO CON FILTRO DE USUARIOS + ENVÍO DE DATOS
    public void abrirElemento(File dir) {
        String elementoName = dir.getName();
        String workspaceName = dir.getParentFile().getName();

        List<String> correosEnWorkspace = cargarUsuariosDeWorkspace(workspaceName);
        List<Usuario> usuariosFiltrados = new ArrayList<>();
        for (Usuario u : usuariosSistema) {
            if (correosEnWorkspace.contains(u.getCorreo())) {
                usuariosFiltrados.add(u);
            }
        }

        AsignacionDeTarea asignarTarea = new AsignacionDeTarea();
        new ControladorAsignadorDeTarea(
            asignarTarea,
            this.usuarioLogueado,
            usuariosFiltrados,
            workspaceName,
            elementoName
        );
        asignarTarea.setVisible(true);
    }

    // ELIMINAR ELEMENTO (clic derecho)
    public void eliminarElemento(String workspace, String elemento) {
        int confirmacion = vista.mostrarConfirmacion("¿Está seguro de eliminar el Elemento '" + elemento + "'? Esto no se puede deshacer.");

        if (confirmacion == JOptionPane.YES_OPTION) {
            
            // CRÍTICO: Asegurarse de que elementoDir apunte a la carpeta correcta
            // Usamos Path.of para construir una ruta segura.
            File elementoDir = Path.of(ROOT, workspace, elemento).toFile();
            
            // 1. ELIMINAR TAREAS (Lógica ya corregida y funcionando)
            eliminarTareasPorContexto(workspace, elemento); 

            // 2. ELIMINAR CARPETA Y SU CONTENIDO
            if (eliminarRecursivo(elementoDir)) {
                vista.mostrarMensaje("Elemento '" + elemento + "' eliminado correctamente.");
                
                // Recarga los elementos del Workspace que estamos viendo.
                File ws = Path.of(ROOT, workspace).toFile();
                cargarElementos(ws); 
            } else {
                // Si retorna false, la carpeta no se borró.
                vista.mostrarError("Error al intentar eliminar el Elemento. La carpeta podría estar vacía o no existir.");
            }
        }
    }

    public void mostrarMenuContextual(File dir, JComponent componente, int x, int y) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem asignar = new JMenuItem("Asignar Usuarios");
        JMenuItem ver = new JMenuItem("Ver Usuarios Asignados");
        JMenuItem eliminarUsuario = new JMenuItem("Eliminar Usuario");
        JMenuItem eliminarWS = new JMenuItem("Eliminar Workspace");

        asignar.addActionListener(e -> asignarUsuariosWorkspace(dir));
        ver.addActionListener(e -> mostrarUsuariosAsignados(dir.getName()));
        eliminarUsuario.addActionListener(e -> eliminarUsuarioEspecifico(dir));
        // Se corrigió el error de pasar File en lugar de String al método eliminarWorkspace
        eliminarWS.addActionListener(e -> eliminarWorkspace(dir.getName()));

        menu.add(asignar);
        menu.add(ver);
        menu.add(eliminarUsuario);
        menu.addSeparator();
        menu.add(eliminarWS);
        menu.show(componente, x, y);
    }

    private void asignarUsuariosWorkspace(File ws) {
        JDialog dialog = new JDialog(vista, "Asignar Usuarios a: " + ws.getName(), true);
        dialog.setSize(400, 500);
        dialog.setLocationRelativeTo(vista);

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> lista = new JList<>(model);
        List<String> asignados = cargarUsuariosDeWorkspace(ws.getName());

        for (Usuario u : usuariosSistema) {
            if (!asignados.contains(u.getCorreo())) {
                model.addElement(u.getCorreo() + " - " + u.getRol());
            }
        }
        if (model.isEmpty()) {
            model.addElement("Todos los usuarios ya están asignados");
            lista.setEnabled(false);
        }

        JButton btnAsignar = new JButton("Asignar Seleccionado");
        btnAsignar.addActionListener(e -> {
            int idx = lista.getSelectedIndex();
            if (idx != -1 && lista.isEnabled()) {
                String info = model.get(idx);
                String correo = info.split(" - ")[0];
                guardarUsuarioEnWorkspace(ws.getName(), correo);
                model.remove(idx);
                vista.mostrarMensaje(correo + " asignado correctamente.");
            }
        });

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(new JLabel("Usuarios disponibles:"), BorderLayout.NORTH);
        panel.add(new JScrollPane(lista), BorderLayout.CENTER);
        panel.add(btnAsignar, BorderLayout.SOUTH);
        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void eliminarUsuarioEspecifico(File ws) {
        List<String> asignados = cargarUsuariosDeWorkspace(ws.getName());
        if (asignados.isEmpty()) {
            vista.mostrarMensaje("No hay usuarios asignados.");
            return;
        }

        String[] opciones = asignados.stream()
                .map(c -> usuariosSistema.stream()
                        .filter(u -> u.getCorreo().equals(c))
                        .findFirst()
                        .map(u -> u.getCorreo() + " - " + u.getRol())
                        .orElse(c))
                .toArray(String[]::new);

        String seleccionado = (String) JOptionPane.showInputDialog(
                vista, "Seleccione usuario a eliminar:", "Eliminar Usuario",
                JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

        if (seleccionado != null) {
            String correo = seleccionado.split(" - ")[0];
            if (JOptionPane.showConfirmDialog(vista, "¿Eliminar " + correo + " del workspace?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                eliminarUsuarioDeWorkspace(ws.getName(), correo);
                vista.mostrarMensaje("Usuario eliminado del workspace.");
            }
        }
    }

    // Método para eliminar un Workspace y limpiar sus tareas asociadas
    public void eliminarWorkspace(String workspace) {
        int confirmacion = vista.mostrarConfirmacion("¿Está seguro de eliminar el Workspace '" + workspace + "'? Se eliminará toda la estructura de carpetas.");

        if (confirmacion == JOptionPane.YES_OPTION) {
            File wsDir = new File(ROOT, workspace);

            // PASO 1: ELIMINAR TAREAS ASOCIADAS (Lógica de limpieza)
            eliminarTareasPorContexto(workspace, null); 

            // PASO 2: ELIMINAR CARPETAS
            if (eliminarRecursivo(wsDir)) {
                // PASO 3: ELIMINAR REFERENCIAS DE USUARIOS
                eliminarReferenciasWorkspaceUsuarios(workspace);
                
                vista.mostrarMensaje("Workspace '" + workspace + "' y sus contenidos eliminados correctamente.");
                cargarWorkspaces(); // Refresca la vista principal
            } else {
                vista.mostrarError("Error al intentar eliminar el Workspace y sus contenidos.");
            }
        }
    }

    public void mostrarUsuariosAsignados(String nombre) {
        List<String> correos = cargarUsuariosDeWorkspace(nombre);
        if (correos.isEmpty()) {
            vista.mostrarMensaje("No hay usuarios asignados a este workspace.");
            return;
        }

        // Creamos una ventana bonita con lista vertical
        JDialog dialog = new JDialog(vista, "Usuarios asignados a: " + nombre, true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(vista);
        dialog.setLayout(new BorderLayout());

        // Lista con scroll
        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> listaUsuarios = new JList<>(model);
        listaUsuarios.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        listaUsuarios.setBackground(new Color(70, 65, 40));
        listaUsuarios.setForeground(Color.WHITE);
        listaUsuarios.setSelectionBackground(new Color(46, 139, 87));
        listaUsuarios.setFixedCellHeight(40);

        // Llenamos la lista con formato lindo
        for (String correo : correos) {
            Usuario u = usuariosSistema.stream()
                    .filter(us -> us.getCorreo().equals(correo))
                    .findFirst()
                    .orElse(null);
            String texto = u != null 
                ? "  " + u.getNombre() + " " + u.getApellido() + " (" + u.getRol() + ")" 
                : "  " + correo + " (Usuario no encontrado)";
            model.addElement(texto);
        }

        JScrollPane scroll = new JScrollPane(listaUsuarios);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Título arriba
        JLabel titulo = new JLabel("Usuarios asignados", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(new Color(240, 240, 240));
        titulo.setBorder(new EmptyBorder(15, 0, 10, 0));

        // Botón cerrar
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCerrar.setBackground(new Color(180, 60, 60));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.addActionListener(e -> dialog.dispose());

        JPanel panelBoton = new JPanel();
        panelBoton.setBackground(new Color(61, 56, 33));
        panelBoton.add(btnCerrar);

        dialog.add(titulo, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(panelBoton, BorderLayout.SOUTH);

        dialog.getContentPane().setBackground(new Color(61, 56, 33));
        dialog.setVisible(true);
    }
    // ================== MÉTODOS AUXILIARES ==================

    private void cargarUsuariosSistema() {
        usuariosSistema = usuarioDAO.obtenerUsuarios();
        if (usuariosSistema == null) usuariosSistema = new ArrayList<>();
    }

    private List<String> cargarUsuariosDeWorkspace(String ws) {
        File f = new File(ROOT + "/" + ws + "/usuarios.txt");
        try {
            return f.exists() ? Files.readAllLines(f.toPath()) : new ArrayList<>();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private void guardarUsuarioEnWorkspace(String ws, String correo) {
        File f = new File(ROOT + "/" + ws + "/usuarios.txt");
        try {
            f.getParentFile().mkdirs();
            List<String> lineas = f.exists() ? Files.readAllLines(f.toPath()) : new ArrayList<>();
            if (!lineas.contains(correo)) {
                lineas.add(correo);
                Files.write(f.toPath(), lineas);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void eliminarUsuarioDeWorkspace(String ws, String correo) {
        File f = new File(ROOT + "/" + ws + "/usuarios.txt");
        try {
            if (f.exists()) {
                List<String> lineas = new ArrayList<>(Files.readAllLines(f.toPath()));
                lineas.remove(correo);
                Files.write(f.toPath(), lineas);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean eliminarRecursivo(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    eliminarRecursivo(f);
                }
            }
        }
        return dir.delete();
    }
    
    //Nuevos metodos añadidos por Jhoel 
    /**
     * Limpia las tareas del archivo JSON basándose en el contexto.
     * Si elemento es null, limpia todo el workspace.
     */
    private void eliminarTareasPorContexto(String workspace, String elemento) {
        try {
            List<Tarea> todasLasTareas = tareaDAO.obtenerTareas();
            
            List<Tarea> tareasRestantes;
            
            if (elemento == null) {
                // Borrar todas las tareas que coincidan con el workspace
                tareasRestantes = todasLasTareas.stream()
                    .filter(t -> !t.getWorkspace().equals(workspace))
                    .collect(Collectors.toList());
            } else {
                // Borrar todas las tareas que coincidan con el workspace Y el elemento
                tareasRestantes = todasLasTareas.stream()
                    .filter(t -> !(t.getWorkspace().equals(workspace) && t.getElemento().equals(elemento)))
                    .collect(Collectors.toList());
            }
            
            // Sobrescribir el archivo JSON con las tareas restantes
            tareaDAO.guardarTodasTareas(tareasRestantes); 
            
        } catch (Exception e) {
            vista.mostrarError("Error al limpiar las tareas asociadas al contexto eliminado.");
            e.printStackTrace();
        }
    }
    
    // Método para limpiar las referencias del workspace a eliminar en todos los usuarios
    private void eliminarReferenciasWorkspaceUsuarios(String workspace) {
        try {
            List<Usuario> todosLosUsuarios = usuarioDAO.obtenerUsuarios();
            boolean cambioRealizado = false;

            for (Usuario u : todosLosUsuarios) {
                // Usar el método 'eliminarWorkspace' de la clase Usuario
                // Se asume que Usuario tiene un método 'eliminarWorkspace(String)'
                if (u.eliminarWorkspace(workspace)) {
                    cambioRealizado = true;
                }
            }
            
            if (cambioRealizado) {
                usuarioDAO.guardarUsuarios(todosLosUsuarios);
            }
        } catch (Exception e) {
            System.err.println("Error al eliminar referencias de usuarios: " + e.getMessage());
        }
    }
}