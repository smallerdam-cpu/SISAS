package com.seq.sisas.ui; // Paquete de interfaz de usuario.

import com.seq.sisas.utilidad.RenderCeldasTabla; // Filas alternadas estilo Excel.

import com.seq.sisas.modelo.Administrador; // Entidad del admin logueado.
import com.seq.sisas.modelo.Estudiante; // Entidad alumno.
import com.seq.sisas.servicio.ServicioEstudiante; // Lógica de negocio.
import com.seq.sisas.repositorio.AsistenciaDAO; // Sesión abierta del alumno.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.Dimension; // Medidas fijas en píxeles.
import java.awt.FlowLayout; // Diseño en fila que no estira componentes.
import java.awt.Font; // Fuente de símbolos del botón de 3 puntos.
import java.awt.event.ActionEvent; // Evento de clic.
import java.awt.event.ActionListener; // Escuchador de clics.
import java.awt.event.WindowAdapter; // Escuchador de cierre de ventana.
import java.awt.event.WindowEvent; // Evento de cierre.
import java.io.File; // Verificación de archivo QR en disco.
import java.sql.SQLException; // Errores de BD.
import java.util.List; // Lista de estudiantes en memoria.
import javax.swing.ImageIcon; // Carga la imagen PNG del QR.
import javax.swing.JButton; // Botón.
import javax.swing.JFrame; // Ventana.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JScrollPane; // Barra de desplazamiento.
import javax.swing.JTable; // Tabla visual.
import javax.swing.JComboBox; // Filtros de consulta.
import javax.swing.JTextField; // Barra de búsqueda.
import javax.swing.event.DocumentEvent; // Evento de escritura.
import javax.swing.event.DocumentListener; // Escuchador de escritura en vivo.
import javax.swing.table.DefaultTableModel; // Modelo de la tabla.
import com.seq.sisas.utilidad.FormatoHoras; // Formato humano de horas acumuladas.
import com.seq.sisas.utilidad.GestorVentanas; // Guardia de una sola tarea abierta.
import com.seq.sisas.utilidad.MenuUtil; // Menú que no se esconde bajo la barra de Windows.
import javax.swing.JMenuItem; // Opción del menú de puntos.
import javax.swing.JPopupMenu; // Menú contextual de 3 puntos.

/**
 * VentanaGestionEstudiantes (V11): búsqueda y botones fijos; tabla adaptable.
 * PASO 76: el menú de 3 puntos se abre con MenuUtil (hacia arriba cuando no
 * cabe abajo, sin esconderse bajo la barra de Windows) y los botones ya no
 * tienen ancho fijo, para que "Cambiar Estado" no se corte con la letra 15.
 * CONEXIONES:
 * - Es abierta por com.seq.sisas.ui.VentanaPrincipal.
 * - Usa ServicioEstudiante para listar, buscar, crear, editar, cambiar estado y
 * eliminar.
 * - Abre com.seq.sisas.ui.DialogoEstudiante para crear/editar.
 */
public class VentanaGestionEstudiantes extends JFrame { // Hereda de JFrame.

    // ====== MEDIDAS EDITABLES (en píxeles) ======
    private static final int ANCHO_BUSCADOR = 350; // Ancho fijo de la barra de búsqueda.
    private static final int ALTO_CAMPO = 26; // Alto fijo de la barra de búsqueda.
    private static final int ALTO_BOTON = 30; // Alto fijo de cada botón de acción.
    private static final int ALTO_FILA_TABLA = 28; // Alto de cada fila de la tabla (legibilidad).
    // ============================================

    private ServicioEstudiante servicio; // Lógica de negocio.
    private Administrador adminLogueado; // Admin responsable de las acciones.
    private DefaultTableModel modelo; // Modelo de datos de la tabla.
    private JTable tabla; // Tabla visual.
    private JTextField txtBuscar; // Barra de búsqueda por nombre/apellidos/CURP.
    private JComboBox<String> cmbFiltroNivel; // Filtro de nivel (PASO 135).
    private JComboBox<String> cmbFiltroTipo; // Filtro de tipo de servicio (PASO 135).
    private JComboBox<String> cmbFiltroEstado; // Filtro de estado (PASO 135).
    private JLabel lblConteo; // Cuántos alumnos cumplen los criterios.
    private List<Estudiante> listaActual; // Lista en memoria sincronizada con la tabla.
    private AsistenciaDAO asistenciaDAO; // Sesiones de asistencia (para la columna Asistencia).

    // Constructor: recibe al administrador logueado.
    public VentanaGestionEstudiantes(Administrador admin) { // Recibe al admin.
        this.adminLogueado = admin; // Guarda al admin.
        this.servicio = new ServicioEstudiante(); // Inicializa el servicio.
        this.asistenciaDAO = new AsistenciaDAO(); // Inicializa las sesiones.

        setTitle("SISAS - Gestión de Estudiantes"); // Título de la ventana.
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Pantalla completa.

        // --- Barra de búsqueda superior con medida fija ---
        txtBuscar = new JTextField(); // Campo de búsqueda sin columnas.
        txtBuscar.setPreferredSize(new Dimension(ANCHO_BUSCADOR, ALTO_CAMPO)); // Medida fija independiente de la
                                                                               // ventana.
        // Criterios de búsqueda estilo Consulta Integral SIOSAD (PASO 135).
        cmbFiltroNivel = new JComboBox<>(new String[] { "Todos", "Media Superior", "Superior" }); // Niveles.
        cmbFiltroTipo = new JComboBox<>(
                new String[] { "Todos", "Servicio", "Práctica", "Estadía", "Estancia" }); // Tipos.
        cmbFiltroEstado = new JComboBox<>(new String[] { "Todos", "Activo", "Finalizado" }); // Estados.
        lblConteo = new JLabel("Alumnos: 0"); // Conteo inicial.
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT)); // Fila de criterios.
        panelBusqueda.setBorder(javax.swing.BorderFactory.createTitledBorder("Criterios de búsqueda")); // Marco SIOSAD.
        panelBusqueda.add(new JLabel("Buscar (nombre, apellidos o CURP):")); // Etiqueta descriptiva.
        panelBusqueda.add(txtBuscar); // Agrega el campo de búsqueda.
        panelBusqueda.add(new JLabel("Nivel:")); // Etiqueta nivel.
        panelBusqueda.add(cmbFiltroNivel); // Filtro nivel.
        panelBusqueda.add(new JLabel("Tipo:")); // Etiqueta tipo.
        panelBusqueda.add(cmbFiltroTipo); // Filtro tipo.
        panelBusqueda.add(new JLabel("Estado:")); // Etiqueta estado.
        panelBusqueda.add(cmbFiltroEstado); // Filtro estado.
        panelBusqueda.add(lblConteo); // Conteo de resultados.
        add(panelBusqueda, BorderLayout.NORTH); // Criterios arriba.
        java.awt.event.ActionListener alFiltrar = e -> cargarDatos(); // Recarga al cambiar filtro.
        cmbFiltroNivel.addActionListener(alFiltrar); // Escucha nivel.
        cmbFiltroTipo.addActionListener(alFiltrar); // Escucha tipo.
        cmbFiltroEstado.addActionListener(alFiltrar); // Escucha estado.

        // Modelo de tabla con celdas no editables.
        modelo = new DefaultTableModel() { // Subclase anónima del modelo.
            @Override
            public boolean isCellEditable(int row, int column) { // Sobrescribe edición.
                return false; // Solo lectura visual.
            } // Fin de isCellEditable.
        }; // Fin del modelo anónimo.
        modelo.setColumnIdentifiers(
                new String[] { "Folio", "Nombre", "Escuela", "Tipo", "Nivel", "Código QR", "Horas", "Estado", "Asistencia" }); // Encabezados
                                                                                                        // con Folio
                                                                                                        // oficial.

        tabla = new JTable(modelo); // Crea la tabla con el modelo.
        tabla.setDefaultRenderer(Object.class, new RenderCeldasTabla()); // Filas blanco/azul estilo Excel.
        tabla.setRowHeight(ALTO_FILA_TABLA); // Alto de fila fijo para lectura cómoda.
        JScrollPane scroll = new JScrollPane(tabla); // Barra de desplazamiento.
        add(scroll, BorderLayout.CENTER); // La tabla SÍ se adapta a la ventana (es la zona de datos).

        // --- Botones de acción sin ancho fijo: toman su tamaño del texto (letra 15),
        // así "Cambiar Estado" ya no se corta como "Cambiar Est..." ---
        JButton btnNuevo = new JButton("Nuevo"); // Crea estudiante.
        JButton btnEditar = new JButton("Editar"); // Modifica seleccionado.
        JButton btnEstado = new JButton("Cambiar Estado"); // Activa/inactiva.
        JButton btnVerQR = new JButton("Ver QR"); // Muestra la imagen.
        JButton btnEliminar = new JButton("Eliminar"); // Borra todo el rastro.
        JButton btnMenu = new JButton("⋮"); // Botón de tres puntos con opciones adicionales.
        btnMenu.setFont(new Font("Segoe UI Symbol", Font.BOLD, 15)); // Segoe UI no tiene el glifo ⋮ (sale un cuadro); Segoe UI Symbol sí lo tiene.
        btnMenu.setPreferredSize(new Dimension(50, ALTO_BOTON)); // Medida fija pequeña.
        JPopupMenu menuPuntos = new JPopupMenu(); // Menú contextual desplegable.
        JMenuItem itemAjuste = new JMenuItem("Ajustar horas (agregar/quitar)"); // Opción de ajuste manual.
        menuPuntos.add(itemAjuste); // Agrega la opción al menú de puntos.
        JMenuItem itemManual = new JMenuItem("Registrar asistencia manual"); // Opción de carga de hoja firmada.
        menuPuntos.add(itemManual); // Agrega la opción al menú de puntos.
        JMenuItem itemOficio = new JMenuItem("Oficio de aceptación"); // Opción del oficio.
        menuPuntos.add(itemOficio); // Agrega la opción al menú de puntos.
        JMenuItem itemOficioLiberacion = new JMenuItem("Oficio de liberación"); // Opción del oficio de liberación.
        menuPuntos.add(itemOficioLiberacion); // Agrega la opción al menú de puntos.
        JMenuItem itemEliminar = new JMenuItem("Eliminar asistencia"); // Opción de borrar un día cargado mal.
        menuPuntos.add(itemEliminar); // Agrega la opción al menú de puntos.
        JMenuItem itemCredencial = new JMenuItem("Credencial"); // Opción de imprimir credencial.
        menuPuntos.add(itemCredencial); // Agrega la opción al menú de puntos.

        JPanel panelBotones = new JPanel(new FlowLayout()); // Fila centrada que no estira.
        panelBotones.add(btnNuevo); // Agrega nuevo.
        panelBotones.add(btnEditar); // Agrega editar.
        panelBotones.add(btnEstado); // Agrega estado.
        panelBotones.add(btnVerQR); // Agrega ver QR.
        panelBotones.add(btnEliminar); // Agrega eliminar.
        panelBotones.add(btnMenu); // Agrega el botón de 3 puntos al final.
        add(panelBotones, BorderLayout.SOUTH); // Botones abajo.

        // La búsqueda filtra la tabla en vivo con cada tecla escrita.
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() { // Listener de escritura.
            @Override
            public void insertUpdate(DocumentEvent e) {
                cargarDatos();
            } // Al escribir.

            @Override
            public void removeUpdate(DocumentEvent e) {
                cargarDatos();
            } // Al borrar.

            @Override
            public void changedUpdate(DocumentEvent e) {
                cargarDatos();
            } // Al cambiar.
        }); // Fin del DocumentListener.

        btnNuevo.addActionListener(new ActionListener() { // Clic en Nuevo.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                if (!GestorVentanas.intentarAbrir("Registro de estudiante")) { // Ya hay una tarea abierta.
                    return; // No abre la segunda ventana.
                } // Fin de guardia.
                DialogoEstudiante dialogo = new DialogoEstudiante(VentanaGestionEstudiantes.this, servicio,
                        adminLogueado.getId(), null); // Formulario de creación.
                dialogo.addWindowListener(new WindowAdapter() { // Al cerrar la ventana...
                    @Override
                    public void windowClosed(WindowEvent ev) {
                        GestorVentanas.cerrar(); // Libera la tarea.
                        cargarDatos(); // Refresca la tabla respetando el filtro.
                    } // Fin de windowClosed.
                }); // Fin del listener de cierre.
                dialogo.setVisible(true); // Abre el formulario (ya no bloquea).
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnEditar.addActionListener(new ActionListener() { // Clic en Editar.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                Estudiante sel = obtenerSeleccionado(); // Obtiene la fila seleccionada.
                if (sel != null) { // Si hay selección válida...
                    if (!GestorVentanas.intentarAbrir("Editar estudiante")) { // Ya hay una tarea abierta.
                        return; // No abre la segunda ventana.
                    } // Fin de guardia.
                    DialogoEstudiante dialogo = new DialogoEstudiante(VentanaGestionEstudiantes.this, servicio,
                            adminLogueado.getId(), sel); // Formulario de edición.
                    dialogo.addWindowListener(new WindowAdapter() { // Al cerrar la ventana...
                        @Override
                        public void windowClosed(WindowEvent ev) {
                            GestorVentanas.cerrar(); // Libera la tarea.
                            cargarDatos(); // Refresca la tabla.
                        } // Fin de windowClosed.
                    }); // Fin del listener de cierre.
                    dialogo.setVisible(true); // Abre el formulario (ya no bloquea).
                } // Fin de validación.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        btnEstado.addActionListener(new ActionListener() { // Clic en Cambiar Estado.
            @Override
            public void actionPerformed(ActionEvent e) {
                cambiarEstado();
            } // Ejecuta lógica de estado.
        }); // Fin del listener.

        btnVerQR.addActionListener(new ActionListener() { // Clic en Ver QR.
            @Override
            public void actionPerformed(ActionEvent e) {
                verQR();
            } // Muestra la imagen del QR.
        }); // Fin del listener.

        btnEliminar.addActionListener(new ActionListener() { // Clic en Eliminar.
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarSeleccionado();
            } // Ejecuta borrado seguro.
        }); // Fin del listener.

        btnMenu.addActionListener(new ActionListener() { // Escucha clic en los 3 puntos.
            @Override
            public void actionPerformed(ActionEvent e) {
                MenuUtil.mostrar(menuPuntos, btnMenu); // Abre el menú donde quepa: abajo, o arriba si no cabe (nunca bajo la barra de Windows).
            } // Despliega el menú ajustado.
        }); // Fin del listener.

        itemAjuste.addActionListener(new ActionListener() { // Escucha clic en ajustar horas.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                Estudiante sel = obtenerSeleccionado(); // Obtiene la fila seleccionada.
                if (sel != null) { // Si hay selección válida...
                    if (!GestorVentanas.intentarAbrir("Ajuste de horas")) { // Ya hay una tarea abierta.
                        return; // No abre la segunda ventana.
                    } // Fin de guardia.
                    DialogoAjusteHoras dialogo = new DialogoAjusteHoras(VentanaGestionEstudiantes.this, sel, adminLogueado, servicio); // Diálogo con contraseña.
                    dialogo.addWindowListener(new WindowAdapter() { // Al cerrar el diálogo...
                        @Override
                        public void windowClosed(WindowEvent ev) {
                            GestorVentanas.cerrar(); // Libera la tarea.
                            cargarDatos(); // Refresca la tabla tras el ajuste.
                        } // Fin de windowClosed.
                    }); // Fin del listener de cierre.
                    dialogo.setVisible(true); // Abre el diálogo (ya no bloquea).
                } // Fin de validación.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        itemOficio.addActionListener(new ActionListener() { // Escucha clic en oficio.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                Estudiante sel = obtenerSeleccionado(); // Obtiene la fila seleccionada.
                if (sel != null) { // Si hay selección válida...
                    if (!GestorVentanas.intentarAbrir("Oficio de aceptación")) { // Ya hay una tarea abierta.
                        return; // No abre la segunda ventana.
                    } // Fin de guardia.
                    DialogoOficio oficio = new DialogoOficio(VentanaGestionEstudiantes.this, sel, adminLogueado.getId()); // Formulario del oficio.
                    oficio.addWindowListener(new WindowAdapter() { // Al cerrar el oficio...
                        @Override
                        public void windowClosed(WindowEvent ev) {
                            GestorVentanas.cerrar(); // Libera la tarea.
                        } // Fin de windowClosed.
                    }); // Fin del listener de cierre.
                    oficio.setVisible(true); // Abre el formulario del oficio.
                } // Fin de validación.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        itemOficioLiberacion.addActionListener(new ActionListener() { // Escucha clic en oficio de liberación.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                Estudiante sel = obtenerSeleccionado(); // Obtiene la fila seleccionada.
                if (sel != null) { // Si hay selección válida...
                    if (!"FINALIZADO".equals(sel.getEstado())) { // Todavía no terminó sus horas.
                        JOptionPane.showMessageDialog(VentanaGestionEstudiantes.this,
                                "El oficio de liberación solo se genera cuando el estudiante finaliza sus horas.\n"
                                + sel.getNombreCompleto() + " lleva " + FormatoHoras.horasMinutos(sel.getHorasAcumuladas())
                                + " de " + (int) sel.getHorasRequeridas() + "h requeridas.",
                                "Aviso", JOptionPane.WARNING_MESSAGE); // Avisa por qué no se abre.
                        return; // No abre el formulario.
                    } // Fin de la validación.
                    if (!GestorVentanas.intentarAbrir("Oficio de liberación")) { // Ya hay una tarea abierta.
                        return; // No abre la segunda ventana.
                    } // Fin de guardia.
                    DialogoOficioLiberacion oficio = new DialogoOficioLiberacion(VentanaGestionEstudiantes.this, sel, adminLogueado.getId()); // Formulario de liberación.
                    oficio.addWindowListener(new WindowAdapter() { // Al cerrar el oficio...
                        @Override
                        public void windowClosed(WindowEvent ev) {
                            GestorVentanas.cerrar(); // Libera la tarea.
                        } // Fin de windowClosed.
                    }); // Fin del listener de cierre.
                    oficio.setVisible(true); // Abre el formulario de liberación.
                } // Fin de validación.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        itemManual.addActionListener(new ActionListener() { // Escucha clic en asistencia manual.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                Estudiante sel = obtenerSeleccionado(); // Obtiene la fila seleccionada.
                if (sel != null) { // Si hay selección válida...
                    if (!GestorVentanas.intentarAbrir("Registrar asistencia manual")) { // Ya hay una tarea abierta.
                        return; // No abre la segunda ventana.
                    } // Fin de guardia.
                    DialogoAsistenciaManual dialogo = new DialogoAsistenciaManual(VentanaGestionEstudiantes.this, sel, adminLogueado.getId()); // Carga de días.
                    dialogo.addWindowListener(new WindowAdapter() { // Al cerrar el diálogo...
                        @Override
                        public void windowClosed(WindowEvent ev) {
                            GestorVentanas.cerrar(); // Libera la tarea.
                            cargarDatos(); // Refresca la tabla tras la carga.
                        } // Fin de windowClosed.
                    }); // Fin del listener de cierre.
                    dialogo.setVisible(true); // Abre la carga de días (ya no bloquea).
                } // Fin de validación.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        itemEliminar.addActionListener(new ActionListener() { // Escucha clic en eliminar asistencia.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                Estudiante sel = obtenerSeleccionado(); // Obtiene la fila seleccionada.
                if (sel != null) { // Si hay selección válida...
                    if (!GestorVentanas.intentarAbrir("Eliminar asistencia")) { // Ya hay una tarea abierta.
                        return; // No abre la segunda ventana.
                    } // Fin de guardia.
                    DialogoEliminarAsistencia dialogo = new DialogoEliminarAsistencia(VentanaGestionEstudiantes.this, sel, adminLogueado); // Borra días cargados mal.
                    dialogo.addWindowListener(new WindowAdapter() { // Al cerrar el diálogo...
                        @Override
                        public void windowClosed(WindowEvent ev) {
                            GestorVentanas.cerrar(); // Libera la tarea.
                            cargarDatos(); // Refresca la tabla tras el borrado.
                        } // Fin de windowClosed.
                    }); // Fin del listener de cierre.
                    dialogo.setVisible(true); // Abre el borrado de días (ya no bloquea).
                } // Fin de validación.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        itemCredencial.addActionListener(new ActionListener() { // Escucha clic en credencial.
            @Override
            public void actionPerformed(ActionEvent e) { // Al hacer clic...
                Estudiante sel = obtenerSeleccionado(); // Obtiene la fila seleccionada.
                if (sel != null) { // Si hay selección válida...
                    if (!GestorVentanas.intentarAbrir("Credencial")) { // Ya hay una tarea abierta.
                        return; // No abre la segunda ventana.
                    } // Fin de guardia.
                    DialogoVistaPreviaCredencial visor = new DialogoVistaPreviaCredencial(VentanaGestionEstudiantes.this, sel); // Visor de credencial.
                    visor.addWindowListener(new WindowAdapter() { // Al cerrar el visor...
                        @Override
                        public void windowClosed(WindowEvent ev) {
                            GestorVentanas.cerrar(); // Libera la tarea.
                        } // Fin de windowClosed.
                    }); // Fin del listener de cierre.
                    visor.setVisible(true); // Abre la credencial (ya no bloquea).
                } // Fin de validación.
            } // Fin de actionPerformed.
        }); // Fin del listener.

        cargarDatos(); // Carga inicial sin filtro al abrir.
    } // Fin del constructor.

    // Consulta la BD (con filtro si existe) y rellena la tabla visual.
    private void cargarDatos() { // Refresca la tabla.
        try { // Intenta leer la BD.
            String filtro = txtBuscar.getText().trim(); // Lee el criterio de búsqueda.
            if (filtro.isEmpty()) { // Si no hay texto...
                listaActual = servicio.listarEstudiantes(); // ...carga todos.
            } else { // Si hay texto...
                listaActual = servicio.buscarEstudiantes(filtro); // ...carga coincidencias.
            } // Fin de evaluación de filtro.
            listaActual.removeIf(e -> !cumpleCriterios(e)); // Filtros de consulta (PASO 135).
            lblConteo.setText("Alumnos: " + listaActual.size()); // Conteo de resultados.
            modelo.setRowCount(0); // Limpia filas actuales.
            for (Estudiante e : listaActual) { // Recorre cada estudiante.
                modelo.addRow(new Object[] { e.getId(), e.getNombreCompleto(), e.getEscuela(), tipoCorto(e.getTipoServicio()),
                        nivelCorto(e.getNivel()), e.getCodigoUnico(),
                        FormatoHoras.horasMinutos(e.getHorasAcumuladas()) + " / " + e.getHorasRequeridas() + "h",
                        e.getEstado(), asistenciaTexto(e.getId()) }); // Horas en formato humano cerrado.
            } // Fin del recorrido.
        } catch (SQLException ex) { // Captura error de BD.
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE); // Muestra error.
        } // Fin del catch.
    } // Fin de cargarDatos.

    // Dice si el alumno cumple los filtros de nivel, tipo y estado (PASO 135).
    private boolean cumpleCriterios(Estudiante e) { // Filtros de consulta.
        String nivel = (String) cmbFiltroNivel.getSelectedItem(); // Nivel elegido.
        if (!"Todos".equals(nivel) && !nivel.equals(nivelCorto(e.getNivel()))) { return false; } // Nivel distinto.
        String tipo = (String) cmbFiltroTipo.getSelectedItem(); // Tipo elegido.
        if (!"Todos".equals(tipo) && !tipo.equals(tipoCorto(e.getTipoServicio()))) { return false; } // Tipo distinto.
        String estado = (String) cmbFiltroEstado.getSelectedItem(); // Estado elegido.
        if ("Activo".equals(estado) && !"ACTIVO".equals(e.getEstado())) { return false; } // No activo.
        if ("Finalizado".equals(estado) && !"FINALIZADO".equals(e.getEstado())) { return false; } // No finalizado.
        return true; // Cumple todos los criterios.
    } // Fin de cumpleCriterios.

    // Dice si el alumno tiene una sesión abierta: "En Curso" o "Cerrada".
    private String asistenciaTexto(int estudianteId) { // Estado de la sesión.
        try { // Intenta consultar.
            return asistenciaDAO.obtenerAbierta(estudianteId) != null ? "En Curso" : "Cerrada"; // Sesión abierta o no.
        } catch (SQLException ex) { // Si falla la consulta...
            return "Cerrada"; // ...no marca curso sin evidencia.
        } // Fin del catch.
    } // Fin de asistenciaTexto.

    // Texto corto del tipo de servicio para la tabla (Servicio / Práctica / Estadía / Estancia).
    private String tipoCorto(String tipo) { // Convierte tipo a etiqueta corta.
        if ("SERVICIO_SOCIAL".equals(tipo)) { return "Servicio"; } // Servicio social.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) { return "Práctica"; } // Prácticas profesionales.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) { return "Estadía"; } // Estadía profesional.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) { return "Estancia"; } // Estancia profesional.
        return tipo == null ? "" : tipo; // Sin tipo, vacío o el valor tal cual.
    } // Fin de tipoCorto.

    // Texto corto del nivel para la tabla (Media Superior / Superior).
    private String nivelCorto(String nivel) { // Convierte nivel a etiqueta corta.
        if ("MEDIA_SUPERIOR".equals(nivel)) { return "Media Superior"; } // Preparatoria.
        if ("SUPERIOR".equals(nivel)) { return "Superior"; } // Universidad.
        return nivel == null ? "" : nivel; // Sin nivel, vacío o el valor tal cual.
    } // Fin de nivelCorto.

    // Devuelve el objeto Estudiante de la fila seleccionada, o null si no hay.
    private Estudiante obtenerSeleccionado() { // Obtiene selección.
        int fila = tabla.getSelectedRow(); // Índice de la fila seleccionada.
        if (fila == -1) { // Si no hay selección...
            JOptionPane.showMessageDialog(this, "Seleccione un estudiante de la tabla.", "Aviso",
                    JOptionPane.WARNING_MESSAGE); // ...avisa.
            return null; // Devuelve null.
        } // Fin de validación.
        return listaActual.get(fila); // Devuelve el objeto sincronizado con la fila.
    } // Fin de obtenerSeleccionado.

    // Elimina todo el rastro del alumno seleccionado previa confirmación explícita.
    private void eliminarSeleccionado() { // Borrado seguro con confirmación.
        Estudiante sel = obtenerSeleccionado(); // Obtiene selección.
        if (sel == null) {
            return;
        } // Corta si no hay selección.
        int confirmacion = JOptionPane.showConfirmDialog(this, // Pregunta al administrador.
                "Se eliminara PERMANENTEMENTE a:\n" + sel.getNombreCompleto() + " (Folio " + sel.getId() + ")" + // Identifica
                                                                                                                 // al
                                                                                                                 // alumno.
                        "\nIncluye: asistencias, QR y fotografia." + // Lista lo que se borra.
                        "\nEl folio " + sel.getId() + " NO volvera a utilizarse." + // Aclara el retiro del folio.
                        "\nLa accion quedara firmada en auditoria." + // Aclara la responsabilidad.
                        "\n¿Desea continuar?", // Pregunta final.
                "Eliminar registro", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE); // Título y tipo de
                                                                                              // diálogo.
        if (confirmacion == JOptionPane.YES_OPTION) { // Solo si confirmó explícitamente...
            try { // Intenta el borrado completo.
                servicio.eliminarEstudiante(sel.getId(), adminLogueado.getId()); // Borra rastro y firma auditoría.
                cargarDatos(); // Refresca la tabla.
            } catch (Exception ex) { // Captura cualquier error.
                JOptionPane.showMessageDialog(this, "Error al eliminar: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE); // Muestra error.
            } // Fin del catch.
        } // Fin de validación de confirmación.
    } // Fin de eliminarSeleccionado.

    // Alterna el estado ACTIVO/INACTIVO del estudiante seleccionado.
    private void cambiarEstado() { // Lógica de estado.
        Estudiante sel = obtenerSeleccionado(); // Obtiene selección.
        if (sel == null) {
            return;
        } // Corta si no hay selección.
        if (sel.getEstado().equals("FINALIZADO")) { // Si ya finalizó...
            JOptionPane.showMessageDialog(this, "Un estudiante FINALIZADO no puede cambiar de estado.", "Aviso",
                    JOptionPane.WARNING_MESSAGE); // ...bloquea.
            return; // Corta ejecución.
        } // Fin de validación.
        String nuevoEstado = sel.getEstado().equals("ACTIVO") ? "INACTIVO" : "ACTIVO"; // Alterna estado.
        try { // Intenta actualizar en BD.
            servicio.cambiarEstadoEstudiante(sel.getId(), nuevoEstado, adminLogueado.getId()); // Guarda con auditoría.
            cargarDatos(); // Refresca la tabla.
        } catch (SQLException ex) { // Captura error de BD.
            JOptionPane.showMessageDialog(this, "Error al cambiar estado: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE); // Muestra error.
        } // Fin del catch.
    } // Fin de cambiarEstado.

    // Muestra la imagen PNG del QR del estudiante seleccionado.
    private void verQR() { // Visor de QR.
        Estudiante sel = obtenerSeleccionado(); // Obtiene selección.
        if (sel == null) {
            return;
        } // Corta si no hay selección.
        File archivo = new File("datos/qr/" + sel.getCodigoUnico() + ".png"); // Ruta del PNG.
        if (!archivo.exists()) { // Si no existe...
            JOptionPane.showMessageDialog(this, "No se encontró el archivo QR en disco.", "Error",
                    JOptionPane.ERROR_MESSAGE); // ...avisa.
            return; // Corta ejecución.
        } // Fin de validación.
        ImageIcon icono = new ImageIcon(archivo.getAbsolutePath()); // Carga la imagen.
        JLabel lblQR = new JLabel(icono); // Etiqueta con la imagen.
        JOptionPane.showMessageDialog(this, lblQR, "QR de " + sel.getNombreCompleto(), JOptionPane.PLAIN_MESSAGE); // Muestra
                                                                                                                   // el
                                                                                                                   // QR.
    } // Fin de verQR.
} // Fin de la clase VentanaGestionEstudiantes.
