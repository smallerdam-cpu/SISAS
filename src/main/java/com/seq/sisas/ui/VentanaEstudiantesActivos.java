package com.seq.sisas.ui; // Paquete de ventanas del sistema.

import com.seq.sisas.modelo.Asistencia; // Sesión de asistencia.
import com.seq.sisas.modelo.Estudiante; // Entidad alumno.
import com.seq.sisas.repositorio.AsistenciaDAO; // Sesiones de asistencia.
import com.seq.sisas.servicio.ServicioEstudiante; // Lista de alumnos.
import java.awt.BorderLayout; // Diseño principal.
import java.awt.FlowLayout; // Fila de botones.
import java.awt.Font; // Fuente grande del contador.
import java.sql.SQLException; // Error de base de datos.
import java.time.LocalDate; // Fecha de hoy.
import java.time.format.DateTimeFormatter; // Formato de fecha en español.
import java.util.List; // Lista de alumnos y movimientos.
import java.util.Locale; // Español de México para el mes.
import javax.swing.JButton; // Botón.
import javax.swing.JFrame; // Ventana con botones de control.
import javax.swing.JLabel; // Etiqueta.
import javax.swing.JOptionPane; // Diálogos.
import javax.swing.JPanel; // Contenedor.
import javax.swing.JScrollPane; // Desplazamiento de la tabla.
import javax.swing.JTable; // Tabla de alumnos en curso.
import javax.swing.table.DefaultTableModel; // Modelo de la tabla.

/**
 * VentanaEstudiantesActivos: monitor diario de asistencia.
 * CONEXIONES:
 * - Se abre desde el menú Gestión de VentanaPrincipal.
 * - Lee alumnos con ServicioEstudiante y sesiones con AsistenciaDAO.
 * - Muestra el total de alumnos que registraron entrada hoy y la lista
 *   de los que siguen En Curso (entrada sin salida), con Folio, Nombre,
 *   Nivel, Tipo y Hora de entrada.
 * - Abre en pantalla completa (JFrame con minimizar, maximizar y cerrar).
 */
public class VentanaEstudiantesActivos extends JFrame { // Ventana de monitoreo.

    private ServicioEstudiante servicio; // Lógica de alumnos.
    private AsistenciaDAO asistenciaDAO; // Sesiones de asistencia.
    private DefaultTableModel modelo; // Modelo de la tabla.
    private JLabel lblTotal; // Contador de entradas de hoy.
    private JLabel lblEnCurso; // Contador de alumnos en curso.

    // Constructor: arma la ventana maximizada y carga los datos de hoy.
    public VentanaEstudiantesActivos() { // Sin parámetros.
        this.servicio = new ServicioEstudiante(); // Inicializa alumnos.
        this.asistenciaDAO = new AsistenciaDAO(); // Inicializa sesiones.

        setTitle("SISAS - Estudiantes activos el día de hoy"); // Título de la ventana.
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Pantalla completa.
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Cierra solo esta ventana.
        setLocationRelativeTo(null); // Centra en pantalla.

        String fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("es", "MX"))); // Fecha en español.
        lblTotal = new JLabel(); // Contador de entradas.
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Letra grande.
        lblEnCurso = new JLabel(); // Contador en curso.
        lblEnCurso.setFont(new Font("Segoe UI", Font.BOLD, 18)); // Letra grande.
        JLabel lblFecha = new JLabel("Hoy, " + fechaHoy); // Fecha del día.
        lblFecha.setFont(new Font("Segoe UI", Font.PLAIN, 16)); // Letra normal.
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10)); // Fila de contadores.
        panelSuperior.add(lblFecha); // Agrega la fecha.
        panelSuperior.add(lblTotal); // Agrega el total de entradas.
        panelSuperior.add(lblEnCurso); // Agrega los en curso.
        add(panelSuperior, BorderLayout.NORTH); // Contadores arriba.

        // Modelo de tabla con celdas no editables.
        modelo = new DefaultTableModel() { // Subclase anónima del modelo.
            @Override
            public boolean isCellEditable(int row, int column) { // Sobrescribe edición.
                return false; // Solo lectura visual.
            } // Fin de isCellEditable.
        }; // Fin del modelo anónimo.
        modelo.setColumnIdentifiers(
                new String[] { "Folio", "Nombre", "Nivel", "Tipo", "Hora de entrada" }); // Encabezados.
        JTable tabla = new JTable(modelo); // Crea la tabla con el modelo.
        tabla.setRowHeight(28); // Alto de fila fijo para lectura cómoda.
        JScrollPane scroll = new JScrollPane(tabla); // Barra de desplazamiento.
        add(scroll, BorderLayout.CENTER); // La tabla se adapta a la ventana.

        JButton btnActualizar = new JButton("Actualizar"); // Recarga los datos.
        btnActualizar.addActionListener(e -> cargarDatos()); // Clic en Actualizar.
        JButton btnCerrar = new JButton("Cerrar"); // Cierra la ventana.
        btnCerrar.addActionListener(e -> dispose()); // Clic en Cerrar.
        JPanel panelBotones = new JPanel(new FlowLayout()); // Fila centrada que no estira.
        panelBotones.add(btnActualizar); // Agrega actualizar.
        panelBotones.add(btnCerrar); // Agrega cerrar.
        add(panelBotones, BorderLayout.SOUTH); // Botones abajo.

        cargarDatos(); // Carga los datos de hoy al abrir.
    } // Fin del constructor.

    // Carga el contador de entradas de hoy y la lista de alumnos En Curso.
    private void cargarDatos() { // Refresca el monitor.
        try { // Intenta leer la BD.
            String hoy = LocalDate.now().toString(); // Fecha de hoy (aaaa-mm-dd).
            List<Estudiante> alumnos = servicio.listarEstudiantes(); // Todos los alumnos.
            int totalHoy = 0; // Entradas registradas hoy.
            modelo.setRowCount(0); // Limpia filas actuales.
            for (Estudiante e : alumnos) { // Recorre cada alumno.
                List<Asistencia> movimientosHoy = asistenciaDAO.obtenerPorEstudiante(e.getId(), hoy, hoy); // Movimientos de hoy.
                if (movimientosHoy.isEmpty()) { continue; } // Sin entrada hoy: no cuenta.
                totalHoy++; // Registró entrada hoy.
                Asistencia abierta = asistenciaDAO.obtenerAbierta(e.getId()); // Sesión abierta del alumno.
                if (abierta == null) { continue; } // Ya cerró: no va en la lista.
                modelo.addRow(new Object[] { e.getId(), e.getNombreCompleto(), nivelCorto(e.getNivel()),
                        tipoCorto(e.getTipoServicio()), abierta.getHoraEntrada() }); // Fila en curso.
            } // Fin del recorrido.
            lblTotal.setText("Entradas hoy: " + totalHoy); // Contador total.
            lblEnCurso.setText("En curso ahora: " + modelo.getRowCount()); // Contador en curso.
        } catch (SQLException ex) { // Captura error de BD.
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE); // Muestra error.
        } // Fin del catch.
    } // Fin de cargarDatos.

    // Texto corto del tipo de servicio (Servicio / Práctica / Estadía / Estancia).
    private String tipoCorto(String tipo) { // Convierte tipo a etiqueta corta.
        if ("SERVICIO_SOCIAL".equals(tipo)) { return "Servicio"; } // Servicio social.
        if ("PRACTICAS_PROFESIONALES".equals(tipo)) { return "Práctica"; } // Prácticas profesionales.
        if ("ESTADIA_PROFESIONAL".equals(tipo)) { return "Estadía"; } // Estadía profesional.
        if ("ESTANCIA_PROFESIONAL".equals(tipo)) { return "Estancia"; } // Estancia profesional.
        return tipo == null ? "" : tipo; // Sin tipo, vacío o el valor tal cual.
    } // Fin de tipoCorto.

    // Texto corto del nivel (Media Superior / Superior).
    private String nivelCorto(String nivel) { // Convierte nivel a etiqueta corta.
        if ("MEDIA_SUPERIOR".equals(nivel)) { return "Media Superior"; } // Preparatoria.
        if ("SUPERIOR".equals(nivel)) { return "Superior"; } // Universidad.
        return nivel == null ? "" : nivel; // Sin nivel, vacío o el valor tal cual.
    } // Fin de nivelCorto.
} // Fin de la clase VentanaEstudiantesActivos.
